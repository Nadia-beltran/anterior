# Spec Delta

## Purpose

Permitir al personal registrar asistencia y atención, gestionar ausencias y cancelar turnos con trazabilidad.

## ADDED Requirements

### Requirement: Transiciones del turno

El sistema SHALL exponer `PATCH /api/appointments/{id}/status` con `status` y devolver `200` con el turno actualizado. SHALL admitir `SCHEDULED → CONFIRMED → IN_PROGRESS → COMPLETED` y `SCHEDULED | CONFIRMED → NO_SHOW`. La transición a `CANCELLED` SHALL usar el endpoint de cancelación.

#### Scenario: Atención registrada por etapas
- **WHEN** staff confirma un turno programado, inicia un turno confirmado o finaliza uno iniciado
- **THEN** cada transición devuelve `200` con el nuevo estado

#### Scenario: Ausencia registrada
- **WHEN** staff marca como `NO_SHOW` un turno programado o confirmado
- **THEN** el turno se actualiza y el intervalo permanece ocupado

#### Scenario: Transición inválida
- **WHEN** staff salta una etapa, repite el estado, intenta salir de un estado final o pide `CANCELLED` por PATCH
- **THEN** recibe `422` sin mutación ni auditoría de éxito

### Requirement: Cancelación con antelación y motivo

El sistema SHALL exponer `POST /api/appointments/{id}/cancel` con `reason` no vacío de hasta 200 caracteres. SHALL permitir el paso a `CANCELLED` desde `SCHEDULED` o `CONFIRMED` si la antelación alcanza `clinic.cancellationHours` (24 horas por defecto).

#### Scenario: Cancelación en el límite
- **WHEN** staff autorizado cancela un turno elegible con exactamente la antelación configurada y un motivo válido
- **THEN** recibe `200` con el turno cancelado y el intervalo queda libre al confirmar la transacción

#### Scenario: Cancelación tardía o turno en estado incompatible
- **WHEN** la antelación es menor que la configurada o el estado es `IN_PROGRESS`, `COMPLETED`, `CANCELLED` o `NO_SHOW`
- **THEN** recibe `422` y se conserva el estado previo

#### Scenario: Motivo inválido
- **WHEN** el motivo falta, queda vacío después de quitar espacios o supera 200 caracteres
- **THEN** recibe `400`

### Requirement: Alcance y auditoría de mutaciones

El sistema SHALL resolver la clínica y el actor desde la identidad. `RECEPTION` SHALL operar dentro de su clínica y `DENTIST` SHALL operar solo sobre sus propios turnos. El cambio de estado y el evento `CANCEL` o `STATUS_CHANGE` SHALL confirmarse en la misma transacción. El evento SHALL identificar turno, clínica, actor y estados anterior y posterior, además del motivo en cancelación.

#### Scenario: Acceso fuera del alcance
- **WHEN** el turno no existe o queda fuera de la clínica o profesional del solicitante
- **THEN** se devuelve `404` genérico sin revelar si el turno existe

#### Scenario: Sin identidad
- **WHEN** la solicitud carece de identidad autenticada
- **THEN** se devuelve `401` sin modificar el turno

#### Scenario: Conflicto de versión
- **WHEN** dos operaciones compiten por actualizar la misma versión del turno
- **THEN** como máximo una confirma y la otra recibe `409` sin persistir un evento de éxito adicional
