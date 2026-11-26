# staff-agenda Specification

## Purpose
Interfaz de agenda de recepción: vistas diaria y semanal, filtros por profesional y sillón, creación/reprogramación/cancelación de turnos con manejo explícito de conflictos, y responsive mobile/desktop.

## Requirements

### Requirement: Agrupación de turnos por profesional
La agenda SHALL agrupar los turnos por profesional y mostrar hora, duración, paciente, prestación, profesional, sillón y badge de estado.

#### Scenario: Turnos agrupados
- **WHEN** se carga la agenda del día
- **THEN** los turnos se agrupan por profesional y cada uno muestra hora, duración, paciente, prestación, sillón y badge de estado

### Requirement: Cancelados ocultos por defecto
Los turnos cancelados SHALL estar ocultos por defecto y mostrarse solo si el usuario activa el filtro correspondiente.

#### Scenario: Ocultar cancelados
- **WHEN** la agenda se carga sin filtros adicionales
- **THEN** los turnos con estado `CANCELLED` no se muestran

#### Scenario: Mostrar cancelados con filtro
- **WHEN** el usuario activa el filtro "mostrar cancelados"
- **THEN** los turnos cancelados aparecen en la agenda

### Requirement: Navegación de fechas
El sistema SHALL permitir cambiar de día y de semana en la agenda.

#### Scenario: Cambio de semana
- **WHEN** el usuario avanza una semana
- **THEN** la agenda muestra los turnos de la nueva semana

### Requirement: Huecos libres con duración
La agenda SHALL mostrar los huecos libres con su duración real.

#### Scenario: Hueco libre visible
- **WHEN** existe un intervalo sin turno entre dos turnos
- **THEN** se muestra un bloque "Libre" con la duración en minutos

### Requirement: Formulario de creación con duración derivada
El formulario de creación SHALL derivar la duración de la prestación seleccionada y no permitir editarla.

#### Scenario: Duración no editable
- **WHEN** el usuario selecciona una prestación
- **THEN** el campo de duración se completa automáticamente y no es editable

### Requirement: Validación de campos obligatorios
El formulario SHALL validar que paciente, prestación, profesional, sillón y horario estén completos antes de enviar.

#### Scenario: Campo faltante bloquea envío
- **WHEN** el usuario intenta crear un turno sin completar un campo obligatorio
- **THEN** se muestra un mensaje de error en texto y no se envía la solicitud

### Requirement: Conflicto 409 muestra motivo y alternativas
Ante un `409 Conflict`, la UI SHALL mostrar el motivo en texto y las alternativas de horario disponibles.

#### Scenario: Conflicto muestra alternativas
- **WHEN** la creación de un turno responde `409`
- **THEN** se muestra el motivo del conflicto en texto y una lista de horarios alternativos

### Requirement: Reprogramación y cancelación con motivo
La UI SHALL ofrecer diálogos de reprogramación y cancelación que exijan motivo y muestren errores de negocio en texto.

#### Scenario: Cancelación fuera de plazo
- **WHEN** se intenta cancelar un turno dentro de las 24 h previas
- **THEN** se muestra el mensaje "Solo se puede cancelar hasta 24 h antes del turno." y el turno no se cancela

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
" path">
openspec/specs/staff-agenda/spec.md