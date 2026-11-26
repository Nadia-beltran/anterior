# Proposal

## Why

C-04 permite crear turnos y consultar la agenda. El personal necesita confirmar la asistencia, registrar la atención o la ausencia y cancelar con motivo, con efectos consistentes sobre el horario y la auditoría.

## What Changes

- Agregar `POST /api/appointments/{id}/cancel` y `PATCH /api/appointments/{id}/status` para staff, con las transiciones de RN-TU-01 y el alcance por clínica y profesional de C-04.
- Validar la antelación de cancelación configurada por clínica, con 24 horas por defecto. Una cancelación aceptada libera los recursos al confirmar la transacción.
- Registrar `CANCEL` y `STATUS_CHANGE` junto con el cambio de estado. Resolver escrituras concurrentes con la versión del turno.
- Aplicar la regla de C-05 que conserva la ocupación de `NO_SHOW` al calcular disponibilidad o detectar solapamientos. Hoy C-04 deja ese estado fuera de ambas comprobaciones. Se propone alinear las consultas y las restricciones PostgreSQL mediante una migración aditiva al historial Flyway.

## Capabilities

### New Capabilities

- `appointment-lifecycle` cubre transiciones, cancelación y trazabilidad de los turnos de staff.

### Modified Capabilities

- `appointment-scheduling` incorpora la regla de ocupación de un turno cancelado o con ausencia.
- `core-models` amplía el predicado de exclusión de PostgreSQL para incluir las ausencias.

## Impact

Afecta API de turnos, casos de uso, persistencia, disponibilidad y pruebas de PostgreSQL. Usa el contrato de identidad de C-04. La reprogramación corresponde a C-06, la autogestión pública a C-07 y los avisos a la ficha de notificaciones.
