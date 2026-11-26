# Spec Delta

## MODIFIED Requirements

### Requirement: Appointment overlap exclusion constraints exist

PostgreSQL SHALL aplicar `no_overlap_professional` y `no_overlap_chair` con `EXCLUDE USING gist` sobre `tstzrange(start_at, end_at)` y `btree_gist` habilitada. Ambas restricciones SHALL incluir `SCHEDULED`, `CONFIRMED`, `IN_PROGRESS` y `NO_SHOW`.

#### Scenario: Exclusion constraints are present
- **WHEN** se aplica la migración
- **THEN** ambas restricciones y la extensión `btree_gist` existen y los predicados coinciden

#### Scenario: Ausencia y cancelación en la exclusión
- **WHEN** se intenta insertar una reserva superpuesta a una ausencia o a una cancelación
- **THEN** PostgreSQL rechaza la superposición con la ausencia y permite el intervalo cancelado si ningún otro turno lo ocupa
