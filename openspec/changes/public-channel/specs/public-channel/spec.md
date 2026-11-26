# Spec Delta

## Purpose

Permite a un paciente sin cuenta consultar disponibilidad, reservar un turno y gestionarlo con un código, exponiendo solo datos públicos y sin duplicar las reglas de agenda del canal de staff.

## ADDED Requirements

### Requirement: Public clinic catalog exposes only minimal data
The system SHALL expose `GET /api/public/clinics/{slug}`, `GET /api/public/services` and `GET /api/public/professionals` without authentication, returning only the minimum public data and only active services and professionals.

#### Scenario: Existing clinic is resolved by slug
- **GIVEN** (DADO) que existe una clínica activa con slug `demo`
- **WHEN** (CUANDO) se consulta `GET /api/public/clinics/demo`
- **THEN** (ENTONCES) responde `200` con nombre, zona horaria y antelación mínima de cancelación, sin turnos ni datos de pacientes

#### Scenario: Unknown slug returns not found
- **GIVEN** (DADO) que no existe una clínica con el slug solicitado
- **WHEN** (CUANDO) se consulta `GET /api/public/clinics/no-existe`
- **THEN** (ENTONCES) responde `404` con un `ProblemDetail`, sin revelar qué otras clínicas existen

#### Scenario: Inactive resources are hidden
- **GIVEN** (DADO) que la clínica demo tiene una prestación y un profesional inactivos
- **WHEN** (CUANDO) se consultan los catálogos públicos
- **THEN** (ENTONCES) la respuesta incluye solo los registros activos y nunca credenciales ni datos de staff

### Requirement: Public availability exposes only free time ranges
The system SHALL expose `GET /api/public/availability?serviceId=&professionalId=&from=&to=` with the same response shape as C-04: `timezone` plus `slots` containing `startAt`, `endAt`, `startLocal` and `endLocal`. It SHALL use the same agenda rules as the staff channel and offer only ranges with the requested professional and at least one active free chair, without patient data.

#### Scenario: Free ranges respect duration, working hours and blocks
- **GIVEN** (DADO) un profesional con horario lunes a viernes 09:00–18:00, una prestación de 30 minutos y un bloqueo 12:00–13:00
- **WHEN** (CUANDO) se consulta disponibilidad para ese día
- **THEN** (ENTONCES) se devuelven solo rangos libres de 30 minutos dentro del horario y fuera del bloqueo

#### Scenario: Availability does not disclose patients
- **GIVEN** (DADO) que existen turnos con pacientes en el rango consultado
- **WHEN** (CUANDO) se consulta disponibilidad pública
- **THEN** (ENTONCES) la respuesta contiene únicamente rangos horarios, sin nombres, DNI, contactos ni identificadores de turnos ajenos

#### Scenario: Response matches the C-04 availability contract
- **GIVEN** (DADO) una consulta válida a disponibilidad pública
- **WHEN** (CUANDO) se consulta disponibilidad
- **THEN** (ENTONCES) el cuerpo incluye `timezone` de la clínica y `slots` con `startAt`, `endAt`, `startLocal` y `endLocal` en esa zona, sin campos de pacientes ni de turnos ajenos

#### Scenario: Adjacent appointment boundary is available
- **GIVEN** (DADO) un turno activo de 10:00 a 10:30
- **WHEN** (CUANDO) se consulta disponibilidad para el rango que empieza exactamente a las 10:30
- **THEN** (ENTONCES) ese inicio se ofrece como libre, aplicando el borde abierto de RN-AG-03

#### Scenario: Cancelled and no-show appointments do not consume time
- **GIVEN** (DADO) turnos en estado `CANCELLED` y `NO_SHOW` en el intervalo consultado
- **WHEN** (CUANDO) se consulta disponibilidad
- **THEN** (ENTONCES) sus intervalos se devuelven como libres

#### Scenario: Slot without a free chair is not offered
- **GIVEN** (DADO) un horario dentro de `WorkingHours` sin `ScheduleBlock` pero con todos los sillones activos ocupados
- **WHEN** (CUANDO) se consulta disponibilidad
- **THEN** (ENTONCES) ese horario no se ofrece; solo se devuelven horarios con profesional y algún sillón activo libre

#### Scenario: Excessive date range is rejected
- **GIVEN** (DADO) un rango `from`/`to` mayor a 31 días
- **WHEN** (CUANDO) se consulta disponibilidad
- **THEN** (ENTONCES) responde `400` con un `ProblemDetail`, sin calcular huecos

### Requirement: Public booking creates a PUBLIC appointment
The system SHALL accept `POST /api/public/appointments` and create an appointment with `origin = PUBLIC` and `createdBy = null` without requiring or using a staff identity, assigning a chair on the server and returning a management code in the response. The same agenda rules as the staff channel SHALL apply.

#### Scenario: Happy path booking
- **GIVEN** (DADO) nombre, DNI, al menos un contacto, prestación, profesional y un horario libre
- **WHEN** (CUANDO) se envía `POST /api/public/appointments` sin `chairId`
- **THEN** (ENTONCES) responde `201` con el turno creado, `origin = PUBLIC`, `createdBy = null`, el sillón asignado por el servidor y un código de gestión; no se envía email en el MVP

#### Scenario: Booking needs no staff identity
- **GIVEN** (DADO) una reserva pública con la clínica resuelta por slug y ninguna credencial de staff
- **WHEN** (CUANDO) se crea el turno
- **THEN** (ENTONCES) se persiste con `origin = PUBLIC`, `createdBy = null` y `AuditEvent` sin actor, aplicando las mismas reglas de agenda que el canal de staff

#### Scenario: Requested slot was taken during the flow
- **GIVEN** (DADO) que otro turno ocupó el horario entre la consulta de disponibilidad y la confirmación
- **WHEN** (CUANDO) se confirma la reserva
- **THEN** (ENTONCES) responde `409` con horarios alternativos y no crea el turno

#### Scenario: Chair was taken during the flow
- **GIVEN** (DADO) que el sillón disponible en la consulta se ocupó antes de la confirmación
- **WHEN** (CUANDO) se confirma la reserva
- **THEN** (ENTONCES) responde `409` con horarios alternativos, nunca `422`, y no crea el turno

#### Scenario: Agenda business rule is violated
- **GIVEN** (DADO) un horario fuera de `WorkingHours` o en el pasado
- **WHEN** (CUANDO) se confirma la reserva
- **THEN** (ENTONCES) responde `422` con un `ProblemDetail` que explica la regla, sin persistir turno ni paciente nuevo

### Requirement: Conflict responses include bounded alternatives
The system SHALL translate a professional/chair overlap signalled by C-04 or a concurrency conflict into a public `409` with up to 3 next free ranges for the same professional and service, each with an active free chair. Other business rules SHALL remain `422` and C-04 internal validation SHALL NOT change.

#### Scenario: Overlap is not exposed as 422 in the public channel
- **GIVEN** (DADO) un solapamiento por profesional o sillón detectado por las reglas de C-04
- **WHEN** (CUANDO) la API pública confirma la reserva
- **THEN** (ENTONCES) responde `409` con alternativas, mientras una regla de negocio distinta responde `422`

#### Scenario: Up to three alternatives are offered
- **GIVEN** (DADO) un conflicto de horario o sillón con al menos 3 horarios libres posteriores del mismo profesional y prestación
- **WHEN** (CUANDO) la API responde `409`
- **THEN** (ENTONCES) el cuerpo incluye exactamente 3 alternativas, cada una con sillón activo libre

#### Scenario: Fewer than three alternatives are available
- **GIVEN** (DADO) solo 2 horarios libres posteriores del mismo profesional y prestación
- **WHEN** (CUANDO) la API responde `409`
- **THEN** (ENTONCES) el cuerpo incluye esos 2 horarios y ninguno inventado

#### Scenario: No alternative is available
- **GIVEN** (DADO) que no hay horarios libres posteriores para ese profesional y prestación
- **WHEN** (CUANDO) la API responde `409`
- **THEN** (ENTONCES) responde `409` con la lista de alternativas vacía

### Requirement: Patient minimum contact is enforced
The system SHALL require full name, DNI and at least one contact channel before creating a public appointment, in accordance with RN-TU-02.

#### Scenario: Booking without contact is rejected
- **GIVEN** (DADO) nombre y DNI válidos, sin teléfono ni email
- **WHEN** (CUANDO) se confirma la reserva
- **THEN** (ENTONCES) responde `422` y no se crea ningún paciente ni turno

#### Scenario: Phone or email is sufficient
- **GIVEN** (DADO) nombre y DNI válidos con solo teléfono, o solo email
- **WHEN** (CUANDO) se confirma la reserva en un horario libre
- **THEN** (ENTONCES) la reserva se acepta y el contacto provisto queda registrado en el paciente

### Requirement: Existing patient is reused by DNI
The system SHALL always reuse an existing patient by `(clinicId, dni)` without overwriting their name or contact data, and SHALL NOT fail with `500` when two concurrent bookings use the same new DNI.

#### Scenario: Same DNI reuses the patient
- **GIVEN** (DADO) un paciente existente con DNI `00000001` y contacto previo
- **WHEN** (CUANDO) se reserva un turno con ese mismo DNI
- **THEN** (ENTONCES) el turno referencia al paciente existente y conserva su nombre y contacto originales

#### Scenario: Concurrent booking with a new DNI
- **GIVEN** (DADO) dos solicitudes simultáneas con el mismo DNI aún no registrado
- **WHEN** (CUANDO) ambas se procesan en horarios distintos y libres
- **THEN** (ENTONCES) se crea un solo paciente, ambas reservas válidas se confirman y ninguna responde `500`

#### Scenario: Existing DNI with different submitted data is reused
- **GIVEN** (DADO) un paciente existente con DNI `00000001` cuyo nombre o contacto difiere de los enviados
- **WHEN** (CUANDO) se confirma la reserva con ese DNI
- **THEN** (ENTONCES) el turno referencia al paciente existente, conserva sus datos originales y no responde `422`

### Requirement: Chair is assigned by the server
The system SHALL NOT accept a client-supplied `chairId`; it MUST select an active chair that is free for the requested interval and return the assigned chair in the booking response.

#### Scenario: No free chair at confirmation
- **GIVEN** (DADO) que no hay sillón activo libre para el horario solicitado al confirmar
- **WHEN** (CUANDO) se confirma la reserva pública
- **THEN** (ENTONCES) responde `409` con horarios alternativos, sin crear el turno

### Requirement: Management code is unguessable, hashed and stable
The system SHALL generate a unique 10-character alphanumeric management code from a cryptographically secure source, store only its hash, compare codes in constant time, and keep the code unchanged after rescheduling.

#### Scenario: Code is returned once and stored hashed
- **GIVEN** (DADO) una reserva pública confirmada
- **WHEN** (CUANDO) se consulta la fila persistida del turno
- **THEN** (ENTONCES) no contiene el código en claro, contiene su hash y la respuesta de creación incluyó el código de 10 caracteres alfanuméricos

#### Scenario: Invalid code is not found
- **GIVEN** (DADO) un código que no corresponde a ningún turno
- **WHEN** (CUANDO) se consulta `GET /api/public/appointments/{managementCode}`
- **THEN** (ENTONCES) responde `404` con un `ProblemDetail`, sin revelar si el código existe parcialmente

#### Scenario: Code survives rescheduling
- **GIVEN** (DADO) un turno con código de gestión
- **WHEN** (CUANDO) se reprograma correctamente con ese código
- **THEN** (ENTONCES) el código sigue siendo válido para consultar, cancelar o reprogramar el mismo turno

### Requirement: Management code storage is limited to public appointments
The system SHALL add a nullable, unique management-code hash column via a new Flyway migration without editing V1 or backfilling existing appointments, and only public appointments MUST populate it.

#### Scenario: Migration applies on a V1 database
- **GIVEN** (DADO) una base ya migrada a V1 con turnos existentes
- **WHEN** (CUANDO) arranca el backend con la nueva migración
- **THEN** (ENTONCES) la migración se aplica correctamente y los turnos existentes conservan el valor nulo

#### Scenario: Staff appointments remain null
- **GIVEN** (DADO) un turno creado desde recepción
- **WHEN** (CUANDO) se persiste
- **THEN** (ENTONCES) su columna de código de gestión permanece nula

### Requirement: Self-service lookup returns only the owner's appointment
The system SHALL allow reading a single appointment by management code without authentication, returning only data belonging to that appointment.

#### Scenario: Valid code returns the appointment
- **GIVEN** (DADO) un turno público con código válido
- **WHEN** (CUANDO) se consulta con ese código
- **THEN** (ENTONCES) responde `200` con los datos de ese turno y su prestación, sin agenda completa ni datos de otros pacientes

### Requirement: Self-service cancellation respects the minimum notice
The system SHALL cancel a public appointment by management code only when at least `clinic.cancellationHours` remain, freeing the slot immediately and recording an audit event.

#### Scenario: Cancellation inside the notice window is rejected
- **GIVEN** (DADO) un turno que empieza en menos de `cancellationHours` horas
- **WHEN** (CUANDO) se cancela con el código
- **THEN** (ENTONCES) responde `422` con el mínimo exigido y el horario sigue ocupado

#### Scenario: Boundary at exactly the notice window is accepted
- **GIVEN** (DADO) un turno que empieza exactamente `cancellationHours` horas después
- **WHEN** (CUANDO) se cancela con el código
- **THEN** (ENTONCES) la cancelación se acepta, el estado pasa a `CANCELLED` y el horario queda libre

#### Scenario: Cancellation is audited
- **GIVEN** (DADO) una cancelación pública válida
- **WHEN** (CUANDO) se completa
- **THEN** (ENTONCES) se registra un `AuditEvent` de `CANCEL` con actor nulo y estado anterior y posterior

### Requirement: Self-service reschedule is atomic and keeps the code
The system SHALL reschedule a public appointment by management code in one transaction, releasing the old slot only if the new interval passes all agenda rules, and reusing the same management code.

#### Scenario: Valid reschedule releases the old slot
- **GIVEN** (DADO) un turno público con código válido y un destino libre
- **WHEN** (CUANDO) se reprograma con ese código
- **THEN** (ENTONCES) el horario anterior queda libre, el nuevo queda ocupado en la misma transacción y el código original sigue vigente

#### Scenario: Occupied destination leaves the original intact
- **GIVEN** (DADO) un destino ya ocupado por otro turno activo
- **WHEN** (CUANDO) se intenta reprogramar con el código
- **THEN** (ENTONCES) responde `409` y el turno original conserva su horario y su sillón

#### Scenario: Reschedule is audited
- **GIVEN** (DADO) una reprogramación pública válida
- **WHEN** (CUANDO) se confirma
- **THEN** (ENTONCES) se registra un `AuditEvent` de `RESCHEDULE` con estado anterior y posterior y actor nulo

### Requirement: Public routes are unauthenticated and rate limited
The system SHALL allow unauthenticated access to every `/api/public/**` route and SHALL apply an IP-based rate limit to all of them, including self-service routes, returning `429` with `Retry-After` when exceeded.

#### Scenario: Public routes need no token
- **GIVEN** (DADO) un cliente sin credenciales
- **WHEN** (CUANDO) consulta una ruta pública
- **THEN** (ENTONCES) responde según su resultado funcional, nunca `401` ni `403`

#### Scenario: Self-service routes are rate limited
- **GIVEN** (DADO) una IP que superó el límite de solicitudes
- **WHEN** (CUANDO) consulta `GET /api/public/appointments/{managementCode}`
- **THEN** (ENTONCES) responde `429` con cabecera `Retry-After` y un `ProblemDetail`

#### Scenario: Staff routes remain protected
- **GIVEN** (DADO) un cliente sin token
- **WHEN** (CUANDO) consulta `GET /api/appointments`
- **THEN** (ENTONCES) responde `401`, confirmando que el acceso público se limita a `/api/public/**`

### Requirement: Public errors use ProblemDetail
The system SHALL return `application/problem+json` for public error responses `400`, `404`, `409`, `422` and `429`, with messages that do not expose third-party data. The `409` body SHALL include an `alternatives` list with the same slot shape as C-04 availability.

#### Scenario: Conflict response is structured
- **GIVEN** (DADO) un conflicto de horario en el canal público
- **WHEN** (CUANDO) la API responde `409`
- **THEN** (ENTONCES) el cuerpo usa `application/problem+json` con `code`, explica el conflicto y ofrece `alternatives` con `startAt`, `endAt`, `startLocal` y `endLocal`, sin datos de otros pacientes
