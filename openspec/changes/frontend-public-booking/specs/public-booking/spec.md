# Spec Delta

## Purpose

Permite a un paciente sin cuenta reservar un turno desde el enlace público de un consultorio, entender los errores del canal público y gestionar su turno con el código de gestión, con una interfaz mobile-first.

## ADDED Requirements

### Requirement: Public booking entry is resolved by clinic slug without login

La interfaz SHALL resolver la reserva desde el slug de la clínica presente en la URL, sin login ni token, y SHALL presentar los cinco pasos en orden: prestación → profesional → horario → datos → confirmación. Un slug inexistente SHALL mostrar el error devuelto por C-07 sin revelar otras clínicas.

#### Scenario: Happy path entrance by slug
- **GIVEN** (DADO) que el paciente abre la ruta pública del consultorio ficticio `demo` en un teléfono
- **WHEN** (CUANDO) carga la pantalla
- **THEN** (ENTONCES) se muestran los cinco pasos en orden, sin pedir credenciales ni ofrecer registro de cuenta

#### Scenario: Unknown slug is reported in plain text
- **GIVEN** (DADO) que la clínica con slug `no-existe` no existe y `GET /api/public/clinics/no-existe` responde `404`
- **WHEN** (CUANDO) el paciente abre esa ruta pública
- **THEN** (ENTONCES) se muestra el mensaje del `ProblemDetail` en texto claro y no se listan otras clínicas

### Requirement: Catalog selection consumes only the public endpoints of C-07

La interfaz SHALL tomar el nombre, la zona horaria y la antelación mínima de cancelación de `GET /api/public/clinics/{slug}`, las prestaciones de `GET /api/public/services` y los profesionales de `GET /api/public/professionals`, mostrando solo lo que esos endpoints devuelven.

#### Scenario: Active catalog is displayed
- **GIVEN** (DADO) que la clínica `demo` tiene la prestación ficticia "Limpieza" y la profesional ficticia "Dra. Ana Prueba"
- **WHEN** (CUANDO) el paciente llega al paso de prestación y luego al de profesional
- **THEN** (ENTONCES) se muestran esos registros activos con sus identificadores, sin datos de staff ni credenciales

#### Scenario: Inactive records are never invented by the UI
- **GIVEN** (DADO) que `GET /api/public/services` devuelve solo prestaciones activas
- **WHEN** (CUANDO) se renderiza la lista de prestaciones
- **THEN** (ENTONCES) la interfaz muestra únicamente los registros recibidos y no completa la lista con opciones propias

### Requirement: Slots come exclusively from the canonical availability endpoint

Los horarios SHALL provenir exclusivamente de `GET /api/public/availability?serviceId=&professionalId=&from=&to=` y su respuesta SHALL leerse como `{ timezone, slots[{ startAt, endAt, startLocal, endLocal }] }`. La interfaz SHALL mostrar `startLocal`/`endLocal` (o formatear `startAt`/`endAt` en `timezone`), sin asumir una lista plana de rangos. La interfaz SHALL NO ofrecer sillones ni usar la ruta alternativa `GET /api/public/clinics/{slug}/availability`.

#### Scenario: Free ranges are offered after choosing service and professional
- **GIVEN** (DADO) que la prestación "Limpieza" y la "Dra. Ana Prueba" están seleccionadas
- **WHEN** (CUANDO) el paciente llega al paso de horario
- **THEN** (ENTONCES) se consulta `GET /api/public/availability` con `serviceId`, `professionalId`, `from` y `to`, y se muestran solo los `slots` devueltos, con `startLocal`/`endLocal` (o `startAt`/`endAt` formateados en `timezone`), como `mié 2 dic, 10:30`

#### Scenario: Excessive range is explained without calculating slots
- **GIVEN** (DADO) que el paciente pide un rango mayor a 31 días y la API responde `400`
- **WHEN** (CUANDO) se intenta cargar la grilla de horarios
- **THEN** (ENTONCES) se muestra un mensaje textual con el motivo y no se inventan horarios

#### Scenario: Empty availability has an explicit state
- **GIVEN** (DADO) que la API devuelve `slots: []` para la combinación elegida
- **WHEN** (CUANDO) se renderiza el paso de horario
- **THEN** (ENTONCES) se indica con texto que no hay horarios libres y se ofrece cambiar prestación, profesional o rango

### Requirement: Patient data is validated inline before confirming

La interfaz SHALL validar en línea nombre, DNI y al menos un contacto (teléfono o email) antes de confirmar. Cada error SHALL asociarse a su campo y SHALL explicarse con texto, sin usar el color como único indicador.

#### Scenario: One contact channel is enough
- **GIVEN** (DADO) el paciente ficticio "Ana Ejemplo" con DNI `00000001` y solo el email `ana.ejemplo@example.com`
- **WHEN** (CUANDO) completa el paso de datos
- **THEN** (ENTONCES) la validación pasa y se habilita la confirmación sin exigir teléfono

#### Scenario: Missing contact blocks confirmation
- **GIVEN** (DADO) que nombre y DNI están completos pero teléfono y email están vacíos
- **WHEN** (CUANDO) el paciente intenta continuar
- **THEN** (ENTONCES) se muestra junto al formulario el mensaje "Revisá el campo marcado: falta un dato obligatorio." y la confirmación permanece deshabilitada

#### Scenario: Phone alone is also enough
- **GIVEN** (DADO) el paciente ficticio "Ana Ejemplo" con DNI `00000001` y solo el teléfono `1112345678`
- **WHEN** (CUANDO) completa el paso de datos
- **THEN** (ENTONCES) la validación pasa y se habilita la confirmación sin exigir email

### Requirement: Booking request does not send a chair identifier

La reserva SHALL enviar `POST /api/public/appointments` sin `chairId`, con la prestación, el profesional, el horario elegido y los datos del paciente. La interfaz SHALL NO mostrar selector de sillón: la asignación la hace el servidor según C-07.

#### Scenario: Server assigns the chair on a successful booking
- **GIVEN** (DADO) que los cinco pasos están completos con datos ficticios
- **WHEN** (CUANDO) el paciente confirma y la API responde `201` con `origin = PUBLIC`
- **THEN** (ENTONCES) se avanza a la confirmación y el sillón asignado por el servidor se muestra solo como dato informativo, sin control para cambiarlo

#### Scenario: Confirmation never sends chairId
- **GIVEN** (DADO) que el paciente seleccionó horario, prestación y profesional
- **WHEN** (CUANDO) se envía `POST /api/public/appointments`
- **THEN** (ENTONCES) el cuerpo no contiene `chairId` ni ningún identificador de sillón elegido por el cliente

### Requirement: Confirmation shows the management code once and states that no email is sent

Ante un `201`, la interfaz SHALL mostrar la confirmación con el código de gestión de 10 caracteres, SHALL avisar que se muestra una sola vez y que no se envía email en el MVP, y SHALL ofrecer consultar, cancelar y reprogramar con ese código.

#### Scenario: Successful booking displays the code and the warning
- **GIVEN** (DADO) que la reserva ficticia se creó con el código `K7R2M9Q4XZ`
- **WHEN** (CUANDO) la API responde `201`
- **THEN** (ENTONCES) se muestra el código, el aviso de que se muestra una sola vez, la aclaración de que no se envía email y las acciones consultar, cancelar y reprogramar

#### Scenario: Leaving the confirmation does not recover the code automatically
- **GIVEN** (DADO) que el paciente cerró la pantalla de confirmación sin anotar el código
- **WHEN** (CUANDO) vuelve a la ruta pública
- **THEN** (ENTONCES) no se muestra el código anterior y se ofrece la consulta por código, sin prometer recuperación ni envío por email

### Requirement: Conflict responses offer only API-provided alternatives

Si `POST /api/public/appointments` responde `409`, la interfaz SHALL mostrar el conflicto en texto claro y hasta 3 elementos de `alternatives` devueltos por la API, cada uno con la forma `{ startAt, endAt, startLocal, endLocal }`, mostrando `startLocal`/`endLocal` y sin inventar horarios. Si `alternatives` está vacía, SHALL ofrecer volver a elegir horario.

#### Scenario: Conflict with three alternatives
- **GIVEN** (DADO) que el horario `mié 2 dic, 10:30` se ocupó entre la consulta y la confirmación y la API devuelve `alternatives` con 3 slots `{ startAt, endAt, startLocal, endLocal }`
- **WHEN** (CUANDO) la interfaz recibe el `409`
- **THEN** (ENTONCES) muestra "Ese horario se acaba de ocupar. Elegí otro de los disponibles." y exactamente esas 3 alternativas como opciones, mostrando sus `startLocal`/`endLocal`

#### Scenario: Fewer than three alternatives
- **GIVEN** (DADO) que la API devuelve `alternatives` con solo 2 slots con esa misma forma de slot
- **WHEN** (CUANDO) se renderiza el conflicto
- **THEN** (ENTONCES) se muestran esas 2 alternativas, con sus `startLocal`/`endLocal`, y ninguna otra

#### Scenario: Conflict with no alternatives returns to slot selection
- **GIVEN** (DADO) que la API devuelve `409` con `alternatives: []`
- **WHEN** (CUANDO) se renderiza el conflicto
- **THEN** (ENTONCES) se explica que no hay horarios alternativos y se ofrece volver a elegir horario, sin mostrar opciones inventadas

### Requirement: Business and rate-limit errors are explained in plain text

Las respuestas `422` y `429` SHALL explicarse con el texto del `ProblemDetail` de C-07 cerca de la acción que falló, sin depender del color. En `429` la interfaz SHALL indicar cuándo reintentar usando `Retry-After`.

#### Scenario: Business rule violation is readable
- **GIVEN** (DADO) que la API responde `422` porque el horario está fuera de la regla de negocio
- **WHEN** (CUANDO) la interfaz procesa la respuesta
- **THEN** (ENTONCES) se muestra el texto del `ProblemDetail`, se mantiene el formulario con los datos ficticios cargados y no se muestra una pantalla de confirmación

#### Scenario: Rate limit shows when to retry
- **GIVEN** (DADO) que la API responde `429` con `Retry-After: 30`
- **WHEN** (CUANDO) la interfaz procesa la respuesta
- **THEN** (ENTONCES) se muestra un mensaje textual que indica esperar 30 segundos antes de reintentar, además del color de estado

#### Scenario: Missing detail still yields a textual message
- **GIVEN** (DADO) que una respuesta de error no incluye `detail` legible
- **WHEN** (CUANDO) la interfaz la procesa
- **THEN** (ENTONCES) se muestra un mensaje genérico de error en texto claro y no una pantalla vacía solo coloreada

### Requirement: Appointment lookup by management code is self-service

La interfaz SHALL permitir consultar un turno con `GET /api/public/appointments/{managementCode}` sin autenticación y SHALL mostrar solo los datos de ese turno. Un `404` SHALL explicarse en texto sin revelar si el código existe parcialmente.

#### Scenario: Valid code returns only the owner's appointment
- **GIVEN** (DADO) el código ficticio `K7R2M9Q4XZ` de un turno público
- **WHEN** (CUANDO) el paciente consulta su turno
- **THEN** (ENTONCES) se muestran la prestación, el profesional, el horario y el estado de ese turno, sin agenda completa ni datos de otros pacientes

#### Scenario: Invalid code is not distinguished
- **GIVEN** (DADO) el código erróneo `ZZZZZZZZZZ`
- **WHEN** (CUANDO) se consulta con ese código y la API responde `404`
- **THEN** (ENTONCES) se muestra el mensaje del `ProblemDetail` en texto claro, sin indicar si el código existe parcialmente

### Requirement: Cancellation by code respects the minimum notice

La interfaz SHALL cancelar con `POST /api/public/appointments/{managementCode}/cancel` y SHALL mostrar el estado cancelado solo después de la confirmación del servidor. Un `422` por antelación insuficiente SHALL explicar el mínimo exigido con el `detail` del `ProblemDetail` o con el valor `cancellationHours` de `GET /api/public/clinics/{slug}`, sin hardcodear horas.

#### Scenario: Cancellation with code succeeds
- **GIVEN** (DADO) un turno público con código `K7R2M9Q4XZ` dentro del plazo de cancelación de la clínica `demo`
- **WHEN** (CUANDO) el paciente confirma la cancelación
- **THEN** (ENTONCES) se envía `POST /api/public/appointments/K7R2M9Q4XZ/cancel` y, tras el éxito del servidor, se muestra "Turno cancelado" en la interfaz

#### Scenario: Cancellation inside the notice window is rejected
- **GIVEN** (DADO) un turno que empieza en menos de las horas mínimas de cancelación de la clínica `demo`
- **WHEN** (CUANDO) el paciente intenta cancelar y la API responde `422`
- **THEN** (ENTONCES) se muestra el `detail` del `ProblemDetail` o, si no viene, "Solo se puede cancelar hasta {N} h antes del turno." con N igual a `cancellationHours` de la clínica, y el turno sigue mostrándose activo

#### Scenario: Boundary at exactly the notice window is accepted
- **GIVEN** (DADO) un turno que empieza exactamente en el mínimo de antelación permitido
- **WHEN** (CUANDO) se cancela con el código y la API responde éxito
- **THEN** (ENTONCES) la interfaz muestra el turno como cancelado sin aplicar su propia regla de horas

### Requirement: Rescheduling by code keeps the code and the original slot on conflict

La interfaz SHALL reprogramar con `POST /api/public/appointments/{managementCode}/reschedule` usando un horario obtenido de `GET /api/public/availability` y sin `chairId`. Ante un `409` SHALL conservar el turno original y mostrar alternativas; ante un `422` SHALL mostrar el texto del `ProblemDetail` y conservar el turno original; el código SHALL seguir siendo válido.

#### Scenario: Reschedule succeeds with the same code
- **GIVEN** (DADO) un turno con código `K7R2M9Q4XZ` y un horario libre `mié 2 dic, 11:00` devuelto por disponibilidad
- **WHEN** (CUANDO) el paciente reprograma y la API responde éxito
- **THEN** (ENTONCES) se muestra el nuevo horario y el mismo código sigue sirviendo para consultar, cancelar y reprogramar

#### Scenario: Occupied destination leaves the original intact
- **GIVEN** (DADO) que el destino elegido fue ocupado y la API responde `409` con `alternatives` con forma `{ startAt, endAt, startLocal, endLocal }`
- **WHEN** (CUANDO) la interfaz procesa la respuesta
- **THEN** (ENTONCES) se muestran las alternativas recibidas desde `startLocal`/`endLocal` y el turno original conserva su horario anterior en pantalla

#### Scenario: Reschedule outside the allowed window is rejected
- **GIVEN** (DADO) un turno con código `K7R2M9Q4XZ` y un nuevo horario elegido desde disponibilidad, pero la reprogramación está fuera de plazo y la API responde `422`
- **WHEN** (CUANDO) el paciente intenta reprogramar
- **THEN** (ENTONCES) se muestra el texto del `ProblemDetail` en claro y el turno original conserva su horario anterior en pantalla

### Requirement: The UI never exposes data of other patients

La interfaz SHALL mostrar únicamente los datos del turno reservado o consultado y SHALL NO renderizar nombres, DNI, contactos ni identificadores de terceros, aun si una respuesta inesperada los incluye.

#### Scenario: Extra patient fields in availability are ignored
- **GIVEN** (DADO) que una respuesta de `GET /api/public/availability` incluye campos inesperados con datos de pacientes ficticios ajenos
- **WHEN** (CUANDO) se renderiza el paso de horario
- **THEN** (ENTONCES) solo se muestran `startLocal`/`endLocal` de `slots` (o `startAt`/`endAt` formateados en `timezone`) y no aparece ningún nombre, DNI ni contacto

#### Scenario: Lookup shows only the requested appointment
- **GIVEN** (DADO) que una respuesta de consulta por código incluye datos de otro turno
- **WHEN** (CUANDO) se renderiza la pantalla de consulta
- **THEN** (ENTONCES) la interfaz muestra solo el turno consultado y descarta el resto sin exponerlo

### Requirement: Booking screens are mobile-first and accessible

Cada pantalla SHALL funcionar a 390 px sin scroll horizontal, con objetivos táctiles de al menos 44×44 px, etiquetas asociadas, `aria-invalid` y mensajes de error textuales, usando únicamente tokens de `design-system/tokens.css`.

#### Scenario: Flow fits a 390 px viewport
- **GIVEN** (DADO) un viewport de 390×844 px
- **WHEN** (CUANDO) se recorren los cinco pasos y la confirmación con datos ficticios
- **THEN** (ENTONCES) `scrollWidth` no supera 390 px, los controles miden al menos 44 px y no hay desbordamiento horizontal

#### Scenario: Errors are perceivable without color
- **GIVEN** (DADO) que un campo obligatorio está vacío
- **WHEN** (CUANDO) se muestra su error
- **THEN** (ENTONCES) el mensaje es texto accesible, el campo tiene `aria-invalid="true"` y el error no depende solo del color

### Requirement: Booking is completable within the mobile time objective

El objetivo de 60 segundos es de tiempo humano y SHALL medirse cronometrando a una persona en un viewport de 390 px con datos ficticios. Un test automático SHALL verificar solo que el flujo tenga los cinco pasos definidos y ninguno adicional.

#### Scenario: Automated flow has exactly five steps
- **GIVEN** (DADO) datos ficticios y respuestas simuladas de C-07
- **WHEN** (CUANDO) se recorre el flujo desde la entrada por slug hasta la pantalla del código
- **THEN** (ENTONCES) se confirman los cinco pasos en orden y no aparece ningún paso extra, como login, elección de sillón o confirmación por email

#### Scenario: Manual timed measurement is recorded
- **GIVEN** (DADO) una persona usando el flujo a 390 px con datos ficticios
- **WHEN** (CUANDO) se cronometra desde la entrada por slug hasta la pantalla con el código de gestión
- **THEN** (ENTONCES) se registra el tiempo obtenido en la evidencia de C-11 y se documenta si cumple el objetivo de ≤ 60 s
