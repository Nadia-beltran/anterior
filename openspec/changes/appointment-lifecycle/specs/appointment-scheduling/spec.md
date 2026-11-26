# Spec Delta

## ADDED Requirements

### Requirement: Ocupación tras cancelación o ausencia

El cálculo de disponibilidad y la validación de solapamientos SHALL excluir `CANCELLED` e incluir `NO_SHOW` como ocupación del profesional y del sillón. SHALL usar el mismo criterio de ocupación que PostgreSQL.

#### Scenario: Cancelación libera el horario
- **WHEN** se confirma una cancelación y el intervalo futuro cumple las demás reglas de agenda
- **THEN** el hueco se ofrece de nuevo y se puede reservar para los recursos liberados

#### Scenario: Ausencia conserva el horario
- **WHEN** un turno pasa a `NO_SHOW`
- **THEN** su intervalo queda excluido de los huecos libres y sigue impidiendo solapamientos por profesional o sillón
