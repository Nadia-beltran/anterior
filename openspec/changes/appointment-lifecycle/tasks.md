# Tasks

## 1. Estados y cancelación

- [x] 1.1 Cubrir con pruebas unitarias la matriz RN-TU-01, incluyendo saltos, repeticiones y estados finales. Implementar la política de transición.
- [x] 1.2 Cubrir con reloj fijo la antelación configurable, el límite exacto, el rechazo tardío y el rechazo por estado. Implementar la política de cancelación.

## 2. Persistencia y ocupación

- [x] 2.1 Probar en PostgreSQL que la cancelación permite reutilizar ambos recursos y que `NO_SHOW` bloquea al profesional y al sillón. Incorporar la migración versionada para las dos restricciones, verificando compatibilidad con V1 y con las migraciones ya integradas.
- [x] 2.2 Alinear las consultas de ocupación y `AgendaPolicy`. Verificar por API que la disponibilidad refleja cada estado y que los turnos contiguos siguen permitidos.

## 3. Operaciones de staff

- [x] 3.1 Implementar los casos de uso transaccionales y su auditoría. Probar el alcance de recepción y odontólogo, el éxito atómico y el rollback cuando falla la persistencia.
- [x] 3.2 Exponer POST de cancelación y PATCH de estado. Verificar contratos válidos, cuerpo inválido, ausencia de identidad, alcance insuficiente y reglas rechazadas.
- [ ] 3.3 Probar dos mutaciones concurrentes del mismo turno y confirmar un solo cambio y evento. Verificar `409` para la escritura perdedora y ejecutar la regresión de C-04.
