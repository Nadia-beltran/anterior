# appointment-scheduling Specification

## Purpose

Permite al personal del consultorio crear turnos sin solapamiento por profesional ni sillón, consultar la agenda y obtener huecos disponibles, con errores de negocio y de concurrencia explícitos.

## Requirements

### Requirement: Creación de turno con duración derivada

El sistema SHALL crear un turno de staff con `endAt = startAt + service.durationMinutes`, `status = SCHEDULED`, `origin = RECEPTION` y el usuario creador de la identidad autenticada. SHALL NOT existir bloques fijos de duración (RN-AG-04, RN-TU-04).

#### Scenario: Turno válido creado
- **WHEN** una solicitud de staff envía `patientId`, `serviceId`, `professionalId`, `chairId` y `startAt` válidos dentro del horario del profesional
- **THEN** el sistema responde `201` con el turno creado, `endAt` igual a `startAt` más la duración de la prestación, `status = SCHEDULED` y `origin = RECEPTION`

#### Scenario: Prestación con duración distinta
- **WHEN** dos solicitudes usan el mismo `startAt` pero prestaciones de duraciones diferentes
- **THEN** cada `endAt` deriva de la duración de su propia prestación

### Requirement: Rechazo por solapamiento de profesional

El sistema SHALL rechazar un turno activo cuyo intervalo se superponga con otro turno activo del mismo profesional en la misma clínica (RN-AG-01), respondiendo `422` con un código de error de regla de negocio.

#### Scenario: Superposición parcial del mismo profesional
- **WHEN** un turno activo del profesional ocupa un intervalo que se superpone parcialmente con el solicitado
- **THEN** el sistema responde `422`, no persiste el turno y el error indica conflicto de agenda del profesional sin revelar datos del paciente

#### Scenario: Profesional distinto en el mismo intervalo
- **WHEN** el intervalo solicitado coincide con un turno activo de otro profesional y los sillones son distintos
- **THEN** el sistema no rechaza la solicitud por la regla de profesional

### Requirement: Rechazo por solapamiento de sillón

El sistema SHALL rechazar un turno activo cuyo intervalo se superponga con otro turno activo del mismo sillón, aunque los profesionales sean distintos (RN-AG-02), respondiendo `422`.

#### Scenario: Superposición en el mismo sillón
- **WHEN** un turno activo ocupa el sillón solicitado durante un intervalo que se superpone con el solicitado
- **THEN** el sistema responde `422` y no persiste el turno

### Requirement: Borde abierto entre turnos

El sistema SHALL aceptar un turno que empieza exactamente cuando termina otro, usando la comparación `nuevoStart < existenteEnd && nuevoEnd > existenteStart` (RN-AG-03).

#### Scenario: Inicio igual al fin de otro turno
- **WHEN** el `startAt` solicitado es exactamente igual al `endAt` de un turno activo del mismo profesional o sillón
- **THEN** el sistema no detecta solapamiento y responde `201` con el turno creado

### Requirement: Turno en el pasado rechazado

El sistema SHALL rechazar un turno con `startAt` anterior al instante de la solicitud (RN-TU-03), respondiendo `422` sin persistirlo.

#### Scenario: Fecha de inicio pasada
- **WHEN** una solicitud de staff envía un `startAt` anterior al momento de la solicitud
- **THEN** el sistema responde `422` y no crea el turno

### Requirement: Turno dentro del horario de trabajo

El sistema SHALL exigir que todo el intervalo del turno caiga dentro de un `WorkingHours` del profesional, interpretado en la zona horaria de la clínica (RN-AG-05, RN-AG-12), y SHALL responder `422` cuando no sea así.

#### Scenario: Intervalo fuera del horario
- **WHEN** el `startAt` o el `endAt` calculado queda fuera de todo `WorkingHours` del profesional en la zona horaria de la clínica
- **THEN** el sistema responde `422` y no crea el turno

#### Scenario: Intervalo que excede el cierre
- **WHEN** el inicio está dentro del horario pero el `endAt` calculado supera el fin del horario
- **THEN** el sistema responde `422` y no crea el turno

### Requirement: Turno fuera de bloqueos

El sistema SHALL rechazar un turno que se superponga con un `ScheduleBlock` vigente que afecte a su profesional o a su sillón (RN-AG-06), respondiendo `422`.

#### Scenario: Superposición con bloqueo del sillón
- **WHEN** el intervalo solicitado se superpone con un bloqueo activo del sillón solicitado
- **THEN** el sistema responde `422`, informa que el horario está bloqueado y no crea el turno

### Requirement: Concurrencia con una sola reserva confirmada

El sistema SHALL garantizar que dos solicitudes concurrentes para el mismo profesional o sillón e intervalo produzcan como máximo una reserva confirmada; la otra SHALL recibir `409` (RN-AG-11, DD-06).

#### Scenario: Dos reservas simultáneas
- **WHEN** dos solicitudes válidas para el mismo profesional, sillón e intervalo se envían simultáneamente
- **THEN** una responde `201` y la otra responde `409`, y la base de datos contiene un solo turno activo para ese intervalo

#### Scenario: Reintento tras conflicto
- **WHEN** el cliente reintenta la solicitud rechazada con un intervalo libre actualizado
- **THEN** el sistema responde `201` y persiste el nuevo turno

### Requirement: Auditoría de la creación

El sistema SHALL registrar un evento de auditoría de tipo `CREATE` para cada turno creado, con la misma clínica, el identificador del turno y el usuario actor de la identidad autenticada, en la misma operación que la creación del turno.

#### Scenario: Auditoría persistida con el turno
- **WHEN** una solicitud de staff crea un turno con éxito
- **THEN** existe un evento de auditoría `CREATE` asociado a ese turno y a la clínica de la identidad autenticada

#### Scenario: Creación rechazada sin auditoría
- **WHEN** la creación del turno es rechazada por una regla de negocio o por conflicto
- **THEN** no se persiste ningún evento de auditoría de creación para ese turno

### Requirement: Aislamiento por clínica de la identidad autenticada

El sistema SHALL resolver la clínica de cada operación de agenda desde la identidad autenticada y SHALL exigir un rol de staff válido. Un identificador de clínica aportado por el cliente SHALL NOT ampliar el alcance de la solicitud.

#### Scenario: Solicitud sin identidad de staff
- **WHEN** una solicitud a una ruta de agenda omite o presenta una credencial inválida
- **THEN** el sistema responde `401` sin devolver datos de agenda

#### Scenario: Clínica aportada por el cliente
- **WHEN** una solicitud autenticada incluye un `clinicId` distinto al de su identidad
- **THEN** el sistema ignora ese valor para el alcance y solo opera sobre la clínica de la identidad

#### Scenario: Odontólogo con profesional ajeno
- **WHEN** un usuario con rol `DENTIST` solicita crear o consultar turnos de un profesional distinto del asociado a su identidad
- **THEN** el sistema responde `422` para la creación u omite esos turnos en la consulta

### Requirement: Respuestas de error sin datos de terceros

El sistema SHALL devolver errores de negocio y de conflicto como `ProblemDetail` (RFC 7807), con un código estable y un mensaje que SHALL NOT exponer nombres, DNI ni datos de contacto de pacientes ni de otros profesionales (RN-GL-03, RN-GL-05).

#### Scenario: Error de regla de negocio
- **WHEN** una solicitud incumple una regla de agenda como turno en el pasado, fuera de horario o dentro de un bloqueo
- **THEN** la respuesta es `422` con `Content-Type: application/problem+json`, un `title` y un código de error estable, sin datos de terceros

#### Scenario: Conflicto de concurrencia
- **WHEN** la restricción de base rechaza una inserción por solapamiento simultáneo
- **THEN** la respuesta es `409` con `ProblemDetail` y un mensaje genérico que invita a reintentar con otro horario

#### Scenario: Contrato inválido
- **WHEN** una solicitud omite campos obligatorios o envía fechas con formato inválido
- **THEN** el sistema responde `400` con un `ProblemDetail` que identifica los campos inválidos sin incluir datos de terceros

### Requirement: Consulta de turnos con filtros

El sistema SHALL permitir a staff consultar los turnos de su clínica con `GET /api/appointments`, filtrando opcionalmente por rango `from`/`to`, `professionalId` y `chairId`, y SHALL devolver solo turnos pertenecientes a la clínica de la identidad autenticada.

#### Scenario: Consulta con filtros
- **WHEN** una solicitud autenticada envía `from`, `to`, `professionalId` y `chairId`
- **THEN** la respuesta contiene únicamente los turnos de esa clínica que cumplen todos los filtros

#### Scenario: Consulta sin filtros
- **WHEN** una solicitud autenticada omite los filtros opcionales
- **THEN** la respuesta contiene los turnos de la clínica de la identidad en el rango por defecto acordado

### Requirement: Vista de agenda

El sistema SHALL exponer `GET /api/agenda` con los turnos de la clínica de la identidad en el rango solicitado, organizados por profesional y con los intervalos expresados en la zona horaria de la clínica (RN-AG-12).

#### Scenario: Agenda por profesional
- **WHEN** una solicitud autenticada consulta `GET /api/agenda` para un rango de fechas
- **THEN** la respuesta agrupa los turnos de la clínica por profesional y muestra horarios en la zona horaria de la clínica

### Requirement: Consulta de disponibilidad

El sistema SHALL exponer `GET /api/appointments/availability` con los huecos libres del profesional o del sillón solicitados dentro de su horario de trabajo, descontando turnos activos y bloqueos, sin exponer nombres ni datos de pacientes (RN-GL-05).

#### Scenario: Huecos libres
- **WHEN** una solicitud autenticada consulta disponibilidad para un profesional y un rango de fechas con al menos un turno activo
- **THEN** la respuesta enumera los intervalos libres restantes y omite el intervalo ocupado, sin incluir datos de pacientes

#### Scenario: Disponibilidad con bloqueo
- **WHEN** existe un `ScheduleBlock` vigente que afecta al profesional o al sillón consultado
- **THEN** la respuesta excluye el intervalo bloqueado de los huecos libres
