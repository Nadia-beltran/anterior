# Design

## Context

C-04 ya cuenta con `StaffIdentityProvider`, DTO de turno, `Clock`, persistencia JPA con `@Version` y auditoría con JSONB. El modelo contiene los estados y el campo `cancellationReason`. Las comprobaciones de C-04 y los dos predicados de V1 consideran ocupados `SCHEDULED`, `CONFIRMED` e `IN_PROGRESS`.

## Goals / Non-Goals

- Incorporar cambios de estado y cancelación de staff con control de versión, aislamiento y auditoría atómica.
- Mantener coherentes la disponibilidad, la política de solapamiento y PostgreSQL.
- La reprogramación, el canal público y los avisos siguen sus propias fichas.

## Decisions

1. Centralizar las transiciones en una política de dominio. Los casos de uso transaccionales resuelven el turno para la clínica y el profesional autorizados, aplican la política y registran el evento. La API usa DTOs y reutiliza el formato `ProblemDetail` de C-04.
2. Comparar instantes de cancelación mediante `Clock` y el valor persistido de `clinic.cancellationHours`. Permitir exactamente el umbral. Exigir motivo por la ruta de cancelación y reservar el PATCH para las demás transiciones.
3. Mantener `NO_SHOW` como estado final y como ocupación. Separar el criterio de ocupación de cualquier criterio de estado activo para vistas. Usar los mismos cuatro estados en las consultas de ocupación, `AgendaPolicy` y ambas restricciones GiST.
4. Para accesos por ID, devolver `404` genérico si el turno está fuera de alcance o no existe. Para transiciones inválidas o cancelación tardía, devolver `422`. Un conflicto de versión devuelve `409` mediante el manejo existente de concurrencia.
5. Incluir actor, clínica, ID de turno y estados anterior y posterior en la auditoría. Registrar el motivo de cancelación en los datos posteriores y evitar duplicar datos de contacto o nombres de pacientes en la auditoría. Escribir turno y evento en la misma transacción.

## Risks / Trade-offs

- Incorporar `NO_SHOW` puede descubrir cruces en bases con ausencias históricas. Verificar ambos recursos antes de aplicar la migración. Si hubiera cruces, reportarlos y acordar su resolución antes del despliegue.
- C-03 propone otra migración. Elegir el número de C-05 según el orden de integración en `main`. Usar una migración nueva y transaccional para reconstruir las restricciones. Verificar actualización desde V1 y con las migraciones precedentes que ya estén integradas.
- Las respuestas `200`, el `404` fuera de alcance y `NO_SHOW` como terminal son decisiones propuestas para revisión. La comparación usa la antelación de la clínica para ambos roles. El permiso de configuración del odontólogo sobre la clínica se trata aparte.
