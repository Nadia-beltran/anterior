# Proposal

## Why

El repositorio ya persistió los modelos base (C-02) y define la identidad del staff (C-03, aún en propuesta), pero todavía no existe ningún caso de uso de agenda: no se puede crear un turno ni evitar que dos solicitudes reserven el mismo horario. El solapamiento es el riesgo principal del proyecto (DD-06) y es la funcionalidad verificable de la entrega OPSX (C-04), por lo que necesita doble defensa —política de dominio y restricción de base— antes de seguir con el resto del MVP.

## What Changes

- Nueva política pura `AgendaPolicy` en `domain.policy`: `RN-AG-01` (solapamiento por profesional), `RN-AG-02` (por sillón), `RN-AG-03` (borde abierto `nuevoStart < existenteEnd && nuevoEnd > existenteStart`), `RN-AG-04` (duración derivada de la prestación), `RN-AG-05` (dentro de `WorkingHours`), `RN-AG-06` (sin `ScheduleBlock`) y `RN-TU-03` (turno en el pasado). Sin dependencias de Spring ni de base de datos.
- Nuevo caso de uso `CreateAppointmentService` en `application.usecase`: calcula `endAt`, valida las reglas, persiste el turno con `status = SCHEDULED` y `origin = RECEPTION`, y registra el `AuditEvent` de `CREATE` en una sola transacción.
- Ampliación de puertos y adaptadores de persistencia para consultar turnos activos por profesional/sillón en un intervalo y turnos por rango de fechas con filtros opcionales; reutilización de los `EXCLUDE USING gist` ya creados en `V1__init.sql` (`no_overlap_professional`, `no_overlap_chair`). **No se edita ni se agrega una migración**: las restricciones y `btree_gist` ya existen y se verifica su comportamiento con tests.
- Nuevos endpoints de staff: `POST /api/appointments` (201 / 409 por conflicto de concurrencia / 422 por regla de negocio), `GET /api/appointments?from=&to=&professionalId=&chairId=`, `GET /api/agenda` y `GET /api/appointments/availability?…` para huecos libres reutilizables por C-07. DTOs de entrada/salida en la capa web; las entidades JPA no se exponen.
- Respuestas de error `ProblemDetail` (RFC 7807) con mensajes que no filtran datos de pacientes ni de terceros.
- Aislamiento por clínica: la clínica se toma siempre de la identidad autenticada, nunca del cuerpo o la query. La identidad se consume mediante un puerto/DTO propio del change, desacoplado de la implementación de JWT de C-03 (todavía no mergeada).
- Tests obligatorios con Testcontainers PostgreSQL real y tests unitarios de dominio: solapamiento por profesional, por sillón, borde abierto aceptado, turno en el pasado, fuera de horario, dentro de bloqueo y dos reservas concurrentes → una sola confirmada.

## Capabilities

### New Capabilities

- `appointment-scheduling`: creación de turnos sin solapamiento por profesional ni sillón, consulta de agenda y cálculo de disponibilidad, con reglas de dominio y manejo de conflictos observables por API.

### Modified Capabilities

- (ninguna) — `core-models` ya declara la existencia de los `EXCLUDE USING gist` y el esquema `timestamptz`; C-04 los usa sin cambiar sus requisitos.

## Impact

- Código nuevo en `backend/src/main/java/ar/edu/turnos/domain/policy/`, `application/usecase/`, `application/port/` (identidad), `infrastructure/web/` (controllers, DTOs y `@ControllerAdvice`) y extensiones en `domain.port` / `infrastructure.persistence` (consultas de agenda).
- Sin cambios en migraciones Flyway: `V1__init.sql` ya contiene `btree_gist`, los dos `EXCLUDE USING gist` con predicado sobre estados activos, índices compuestos y `version` con `@Version` en la entidad JPA.
- Contrato HTTP nuevo bajo `/api/appointments` y `/api/agenda`; todas las rutas son de staff y requieren la identidad de C-03. El cambio no implementa autenticación: la integración queda pendiente hasta que C-03 esté disponible.
- Sin cambios en frontend y sin datos reales en seeds, tests ni documentación (RN-GL-01). Única dependencia Gradle nueva: `org.springframework.security:spring-security-core`, necesaria para leer el principal desde `SecurityContextHolder` en el adapter de identidad; no se agrega `spring-boot-starter-security` ni se habilitan filtros o autoconfiguración de seguridad.
- Depende de C-02 (mergeado) y del contrato de C-03 (en propuesta). Gobernanza CRITICO: esta propuesta es solo planificación.
