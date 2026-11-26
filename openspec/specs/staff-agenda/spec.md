# staff-agenda Specification

## Purpose
Interfaz de agenda de recepción: vistas diaria y semanal, filtros por profesional y sillón, creación/reprogramación/cancelación de turnos con manejo explícito de conflictos, y responsive mobile/desktop.

## Requirements

### Requirement: Agrupación de turnos por profesional
La agenda SHALL agrupar los turnos por profesional y mostrar hora local (`startLocal`/`endLocal`), duración en minutos informada por el propio turno, paciente, prestación, sillón y badge de estado. La duración SHALL NOT derivarse de `serviceId` ni de un catálogo de prestaciones inexistente.

#### Scenario: Turnos agrupados
- **WHEN** se carga la agenda del día
- **THEN** los turnos se agrupan por `professionalId` y cada uno muestra hora local, duración, paciente, `serviceId`, sillón y badge de estado

#### Scenario: Duración informada por el turno
- **WHEN** un turno va de `09:00` a `09:45` local
- **THEN** se muestra una duración de 45 minutos calculada desde ese turno, aunque no exista un catálogo de prestaciones

### Requirement: Cancelados ocultos por defecto
Los turnos cancelados SHALL estar ocultos por defecto y mostrarse solo si el usuario activa el filtro correspondiente.

#### Scenario: Ocultar cancelados
- **WHEN** la agenda se carga sin filtros adicionales
- **THEN** los turnos con estado `CANCELLED` no se muestran

#### Scenario: Mostrar cancelados con filtro
- **WHEN** el usuario activa el filtro "mostrar cancelados"
- **THEN** los turnos cancelados aparecen en la agenda

### Requirement: Navegación de fechas
El sistema SHALL permitir cambiar de día y de semana recalculando el rango `from`/`to` de `GET /api/agenda` en `America/Argentina/Buenos_Aires`.

#### Scenario: Cambio de semana
- **WHEN** el usuario avanza una semana
- **THEN** la agenda solicita y muestra los turnos del nuevo rango `from`/`to`

#### Scenario: Cambio de día
- **WHEN** el usuario retrocede un día
- **THEN** la agenda solicita y muestra los turnos del día anterior dentro del rango recalculado

### Requirement: Huecos libres con duración
La agenda SHALL mostrar como "Libre" los intervalos sin turno devueltos por `GET /api/appointments/availability`, con horario local y duración en minutos informada por el slot, sin derivarla de una prestación.

#### Scenario: Hueco libre visible
- **WHEN** `availability` devuelve un slot libre de `10:00` a `10:30` local
- **THEN** se muestra un bloque "Libre" con ese horario y la duración de 30 minutos informada por el slot

#### Scenario: Sin huecos disponibles
- **WHEN** `availability` devuelve una lista vacía
- **THEN** no se muestran bloques "Libre" para ese rango

### Requirement: Formulario de creación con duración informada por el turno
El formulario de creación SHALL enviar `patientId`, `serviceId`, `professionalId`, `chairId` e `startAt` al contrato existente y SHALL mostrar la duración informada por el turno o slot, sin derivarla de la prestación ni permitir editarla.

#### Scenario: Duración no editable
- **WHEN** el usuario selecciona una prestación y un horario disponible
- **THEN** la duración mostrada es la del turno o slot seleccionado y el campo no es editable

#### Scenario: Creación válida
- **WHEN** el usuario envía el formulario con todos los campos obligatorios
- **THEN** se realiza `POST /api/appointments` con el cuerpo del contrato existente y la agenda se actualiza con el turno creado

### Requirement: Validación de campos obligatorios
El formulario SHALL validar que paciente, prestación, profesional, sillón y horario estén completos antes de enviar.

#### Scenario: Campo faltante bloquea envío
- **WHEN** el usuario intenta crear un turno sin completar un campo obligatorio
- **THEN** se muestra un mensaje de error en texto y no se envía la solicitud

### Requirement: Conflicto 422/409 muestra motivo y permite reintento
Ante un `422` de regla de negocio o un `409` de concurrencia, la UI SHALL mostrar el `detail` recibido en texto y SHALL permitir ajustar el horario o reintentar manualmente. SHALL NOT mostrarse una lista de alternativas porque el canal staff no las devuelve.

#### Scenario: Conflicto muestra alternativas
- **WHEN** una operación responde `422` o `409` con `detail` en texto
- **THEN** se muestra ese motivo en texto y una acción para ajustar el horario o reintentar, sin renderizar alternativas inexistentes

#### Scenario: Conflicto sin detalle
- **WHEN** la respuesta de conflicto no trae `detail`
- **THEN** se muestra un mensaje genérico de conflicto en texto y se conserva el formulario para reintentar

### Requirement: Reprogramación y cancelación con motivo
La UI SHALL ofrecer diálogos de reprogramación y cancelación que envíen los cuerpos de `POST /api/appointments/{id}/reschedule` y `POST /api/appointments/{id}/cancel`, exigiendo `reason` en la cancelación y mostrando los errores de negocio en texto.

#### Scenario: Cancelación fuera de plazo
- **WHEN** se intenta cancelar un turno dentro de la antelación mínima configurada
- **THEN** se muestra el `detail` del error en texto, no se envía una segunda solicitud y el turno sigue visible

#### Scenario: Reprogramación válida
- **WHEN** el usuario elige otro horario, profesional y sillón y confirma
- **THEN** se envía `newStartAt`, `professionalId` y `chairId` a `POST /api/appointments/{id}/reschedule` y la agenda se actualiza

#### Scenario: Cancelación sin motivo
- **WHEN** el usuario intenta confirmar una cancelación sin `reason`
- **THEN** no se envía la solicitud y se muestra un error de texto junto al campo

### Requirement: Responsive y tap targets
La agenda SHALL funcionar a 390 px y 1440 px sin scroll horizontal y con tap targets de al menos 44 px.

#### Scenario: Sin scroll horizontal en mobile
- **WHEN** la agenda se renderiza a 390 px de ancho
- **THEN** no hay scroll horizontal

#### Scenario: Tap targets suficientes
- **WHEN** se miden los botones de acción de la agenda
- **THEN** todos tienen al menos 44 px de alto

### Requirement: Sin endpoints de catálogo inventados
La UI SHALL mostrar IDs de profesional/sillón/servicio/paciente cuando no existan endpoints de catálogo, sin inventar llamadas a endpoints inexistentes.

#### Scenario: Mostrar ID como fallback
- **WHEN** no existe un endpoint de catálogo para profesionales
- **THEN** la agenda muestra el ID del profesional en lugar del nombre

### Requirement: Filtros por profesional y sillón
La agenda SHALL permitir filtrar por `professionalId` y `chairId` usando los parámetros ya soportados por `GET /api/agenda`, sin inventar endpoints de catálogo.

#### Scenario: Sin filtros activos
- **WHEN** se consulta la agenda sin seleccionar profesional ni sillón
- **THEN** la request no incluye `professionalId` ni `chairId` y se muestran todos los turnos del rango

#### Scenario: Filtros activos
- **WHEN** el usuario selecciona un profesional y un sillón
- **THEN** la request incluye ambos parámetros y solo se muestran los turnos que coinciden con esa combinación

### Requirement: Vista semanal
La agenda SHALL ofrecer una vista semanal con los siete días de la zona de la clínica, con los turnos agrupados por profesional dentro de cada día.

#### Scenario: Cambio a vista semanal
- **WHEN** el usuario selecciona la vista semanal
- **THEN** se muestran siete columnas o secciones diarias con los turnos agrupados por profesional y ordenados por hora local

#### Scenario: Rango de la semana
- **WHEN** se consulta una semana desde el lunes
- **THEN** `from` y `to` cubren el lunes 00:00 y el domingo 23:59 de `America/Argentina/Buenos_Aires` expresados como instants ISO-8601

### Requirement: Estados de carga, vacío y error
La agenda SHALL mostrar estados diferenciados de carga, sin resultados y error, con texto accesible; ante un error SHALL permitir reintentar conservando los filtros activos.

#### Scenario: Carga en curso
- **WHEN** se inicia una consulta de agenda
- **THEN** se muestra un estado de carga con texto y rol accesible hasta que llegue la respuesta

#### Scenario: Agenda vacía
- **WHEN** la respuesta no contiene grupos de profesionales
- **THEN** se muestra el texto "Sin turnos para el período" y no se renderiza una agenda vacía

#### Scenario: Error de consulta
- **WHEN** la consulta de agenda falla
- **THEN** se muestra un mensaje de error en texto con rol de alerta y una acción para reintentar que repite la misma consulta

### Requirement: Disponibilidad para selección de horarios
El formulario de creación SHALL tomar los horarios ofrecidos de `GET /api/appointments/availability` y SHALL enviar `durationMinutes` como parámetro de esa consulta.

#### Scenario: Horarios disponibles
- **WHEN** se abre el formulario con rango, profesional y sillón definidos
- **THEN** se listan los slots devueltos por `availability` con `startLocal` y `endLocal`, sin proponer horarios inventados

#### Scenario: Duración solicitada
- **WHEN** se consulta disponibilidad con `durationMinutes=45`
- **THEN** los slots ofrecidos duran 45 minutos y esa duración se muestra junto a cada opción

" path">
openspec/specs/staff-agenda/spec.md