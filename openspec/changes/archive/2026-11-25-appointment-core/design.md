# Design

## Context

Ver `proposal.md` para la motivación y `specs/appointment-scheduling/spec.md` para el contrato observable. Estado verificado en disco:

- C-02 ya está mergeado: existen las entidades de dominio puras en `domain.model`, los puertos en `domain.port`, los adaptadores JPA y `V1__init.sql`.
- `V1__init.sql` ya crea `btree_gist`, los índices `(professional_id, start_at, end_at)` y `(chair_id, start_at, end_at)`, y los `EXCLUDE USING gist` `no_overlap_professional` y `no_overlap_chair` con predicado `status IN ('SCHEDULED','CONFIRMED','IN_PROGRESS')`. El rango `tstzrange(start_at, end_at)` usa límites por defecto `[)`, por lo que el borde abierto RN-AG-03 ya está garantizado en base.
- `AppointmentJpaEntity` ya mapea `version` con `@Version` y `start_at`/`end_at` como `timestamptz`; el dominio usa `Instant`.
- C-03 existe solo como propuesta OpenSpec en la rama de otro integrante: no hay código de autenticación, filtros ni endpoints de `/api/auth` en `main`. Su contrato futuro aporta `RECEPTION` y `DENTIST` (dueño), JWT de 15 min, `GET /api/auth/me → {userId, role, clinicId}`, clínica resuelta desde la identidad y `professionalId` para `DENTIST`.
- Restricciones: Java 17, Spring Boot 3.3.5, Flyway 10 con `ddl-auto=validate`, Testcontainers PostgreSQL real, Strict TDD. Gobernanza CRITICO autorizó la implementación de este change con el mapeo `422` = regla de negocio y `409` = concurrencia/`EXCLUDE`/versión; sin commit, push ni PR sin pedido explícito.

## Goals / Non-Goals

**Goals:**

- Implementar la doble defensa DD-06 sin redefinir lo que C-02 ya resolvió: política pura en dominio + restricciones de exclusión existentes.
- Mantener toda la lógica de negocio y la transacción en `application`, con controllers delgados que solo traducen DTOs y códigos de estado.
- Desacoplar la agenda de la implementación de JWT de C-03 mediante un puerto de identidad, de modo que la integración sea un adapter nuevo y no un cambio en los casos de uso.
- Cubrir la matriz obligatoria de reglas con tests unitarios puros y tests de integración PostgreSQL real.
- Definir contratos HTTP y de error estables (`ProblemDetail`) sin filtrar datos de terceros.

**Non-Goals:**

- No implementar login, JWT, refresh, CORS ni `/api/auth/me`: eso es C-03.
- No crear ni editar migraciones Flyway; no cambiar el esquema de C-02.
- No implementar cancelación, reprogramación, estados avanzados (C-05), reserva pública (C-06), notificaciones (C-09) ni frontend.
- No habilitar sobreturnos (RN-AG-09 sigue pendiente en la KB; el MVP los prohíbe).
- No exponer entidades JPA en controllers ni `@Transactional` fuera de `application`.

## Decisions

1. **Doble defensa reutilizando V1, sin migración nueva.**
   - Decisión: `AgendaPolicy` valida RN-AG-01/02/03/04/05/06 y RN-TU-03 sobre datos ya cargados; los `EXCLUDE USING gist` de V1 siguen siendo la última línea de defensa ante carreras. No se crea `V2__*.sql`.
   - Alternativa: agregar una migración que recree las constraints. Rechazada: violaría la regla de no editar/rehacer migraciones aplicadas y duplicaría invariantes ya verificados por C-02.
   - Verificación: test de integración que confirma el predicado de estados activos y que un segundo insert simultáneo es rechazado por la base, además del test unitario de la política.

2. **`AgendaPolicy` como clase pura, sin Spring ni repositorios.**
   - Decisión: la política recibe el turno propuesto y datos inmutables (prestación, horarios, bloqueos, turnos activos, `Instant.now()` inyectado) y devuelve un resultado con la regla incumplida. Cada regla tiene su propio método/validador para aplicar TRIANGULATE por separado.
   - Alternativa: validar dentro del caso de uso con `if` encadenados. Rechazada: mezcla orquestación con reglas y dificulta los tests de borde abierto y de cada RN.
   - Riesgo: la política no ve la base en el momento exacto del insert; mitigado por la decisión 1.

3. **`CreateAppointmentService` con una sola transacción en `application`.**
   - Decisión: caso de uso con `@Transactional` que obtiene la identidad, deriva `endAt`, ejecuta la política, guarda el `Appointment` con `status = SCHEDULED` y `origin = RECEPTION`, y persiste el `AuditEvent(CREATE)` con `clinicId`, `entity = "Appointment"`, `entityId` y `actorId`; `createdBy` del turno es `userId`.
   - Alternativa: dos transacciones separadas o auditar desde el controller. Rechazada: rompe atomicidad y la regla de no lógica de negocio en controllers.
   - Alternativa: outbox de eventos. Rechazada: excede el MVP; la auditoría es persistencia directa.

4. **Mapeo de errores: 422 regla de negocio, 409 concurrencia, 400 contrato.**
   - Decisión: excepciones de dominio con código estable → `422`; violación de `EXCLUDE` o `ObjectOptimisticLockingFailureException` → `409`; `MethodArgumentNotValidException`/fechas mal formateadas → `400`; autenticación/autorización → `401`/`403` según C-03. Todas se renderizan como `ProblemDetail` (RFC 7807) con mensajes genéricos.
   - Alternativa: devolver `409` para todo solapamiento, como sugiere el Flujo 1 de la KB. Rechazada para este change: el roadmap de C-04 pide explícitamente `409` solo para conflicto de concurrencia y `422` para regla de negocio; se registra como supuesto (ver «Supuestos registrados»).
   - Riesgo: el frontend de C-07 pueda esperar `409` para solapamiento secuencial; mitigado al publicar el código de error estable en el body.

5. **Puerto de identidad desacoplado de C-03.**
   - Decisión: definir en `application.port` un DTO inmutable `AuthenticatedStaff { userId, role, clinicId, professionalId }` y un puerto `StaffIdentityProvider` que lo entrega. El adapter de `infrastructure.web` lee el principal del `SecurityContextHolder` **si ya existe** y, mientras C-03 no esté mergeado, los tests inyectan una implementación de prueba del puerto (sin base de datos simulada). El caso de uso nunca lee `HttpServletRequest`, JWT ni claims.
   - Dependencia: se agrega solo `org.springframework.security:spring-security-core` para disponer de `SecurityContextHolder`. No se agrega `spring-boot-starter-security`, por lo que no hay filtros ni autoconfiguración de seguridad en C-04; la autenticación real sigue siendo responsabilidad de C-03.
   - Alternativa: esperar a que C-03 esté implementado antes de planificar C-04. Rechazada: C-04 es el change de la entrega y debe poder planificarse y testearse de forma aislada.
   - Alternativa: crear un filtro JWT propio en C-04. Rechazada: duplicaría C-03 y violaría el alcance.
   - Integración pendiente cuando Melanie mergee C-03: reemplazar el adapter de prueba por uno que mapee el principal de C-03 al DTO (`userId`, `role`, `clinicId` de `/api/auth/me`; `professionalId` de `User.getProfessionalId()` para `DENTIST`), confirmar que las rutas quedan bajo la cadena de seguridad de C-03 y ejecutar de nuevo los tests de integración. No se cambia `AgendaPolicy` ni `CreateAppointmentService`.

6. **Consultas de agenda en puertos, con filtros en base y tenant desde la identidad.**
   - Decisión: ampliar `AppointmentRepository` con búsqueda de turnos activos que se solapan con un intervalo y búsqueda por rango con filtros opcionales; el adaptador usa consultas JPA sobre `AppointmentJpaEntity`. `clinicId` se agrega siempre desde `AuthenticatedStaff`, nunca desde parámetros del cliente. Los DTOs de salida se construyen en `infrastructure.web`.
   - Alternativa: traer todos los turnos y filtrar en memoria. Rechazada: crece sin límite y contradice los índices ya creados.
   - Alternativa: aceptar `clinicId` en la query. Rechazada: contradice el contrato de C-03 de resolver la clínica desde la identidad.

7. **`GET /api/agenda` y disponibilidad derivados de los mismos datos.**
   - Decisión: la agenda agrupa por profesional en la zona horaria de la clínica; disponibilidad calcula huecos restando turnos activos y bloqueos de los `WorkingHours`, sin incluir datos de pacientes. El cálculo se encapsula en un caso de uso reutilizable por C-07.
   - Alternativa: consultar disponibilidad desde el frontend restando turnos. Rechazada: duplicaría reglas y exponería más datos de los necesarios.

8. **Estrategia de tests Strict TDD.**
   - Decisión: RED → GREEN → TRIANGULATE → REFACTOR. `AgendaPolicy` se prueba con JUnit puro (sin Spring); las consultas, constraints y la transacción se prueban con `AbstractIntegrationTest` y PostgreSQL 15 de Testcontainers. Datos ficticios (RN-GL-01), sin mocks de base.
   - Alternativa: `@WebMvcTest` con repositorios simulados. Rechazada: no validaría la doble defensa, que es el núcleo del change.

## Supuestos registrados

- **Códigos de solapamiento:** el solapamiento detectado por reglas de negocio responde `422`; el detectado por la base ante concurrencia responde `409`. Es la lectura del roadmap C-04 (`409` concurrencia / `422` regla), documentada como desvío respecto del Flujo 1 de la KB.
- **`origin`:** todas las creaciones por rutas de staff se registran con `origin = RECEPTION` (el enum no tiene valor `DENTIST`); `createdBy` identifica al actor, incluido cuando es odontólogo.
- **`professionalId`:** para `DENTIST` se toma de la identidad y un valor distinto en el cuerpo se rechaza; para `RECEPTION` se toma del cuerpo. La clínica siempre sale de la identidad.
- **Rango por defecto:** si `from`/`to` se omiten en consultas, se usa el día actual hasta 7 días después en `clinic.timezone`.
- **Formato de respuesta:** agenda y disponibilidad devuelven listas simples con `startAt`/`endAt` en ISO-8601 con desplazamiento; sin envoltorio adicional. Se revisará con C-07 si el frontend necesita otro shape.
- **Sin JDK local verificado:** la verificación final se delega al usuario/CI; la planificación no ejecuta build ni tests (gobernanza CRITICO).

## Risks / Trade-offs

- [C-03 aún no mergeado] → el puerto `StaffIdentityProvider` y el DTO desacoplan el caso de uso; la integración es un paso explícito en `tasks.md`.
- [Doble validación duplicada] → es deliberada (DD-06); la política da mensajes claros y la base cubre la carrera.
- [Falsos 409 por excepciones JPA] → mapear solo `DataIntegrityViolationException` originada en `no_overlap_*` y `ObjectOptimisticLockingFailureException`; el resto se deja como error interno y se reporta.
- [Zona horaria] → dominio en `Instant` y conversión solo en la capa web; se prohíben `java.util.Date`/`Calendar` y `timestamp without time zone`.
- [Docker/Testcontainers] → requerimiento ya resuelto en C-02; si no está disponible, se reporta y no se simula la base.
- [Datos reales en fixtures] → prohibido por RN-GL-01; todos los pacientes y profesionales de tests son ficticios.

## Migration Plan

- No hay migración nueva: `V1__init.sql` ya contiene extensión, constraints, índices y columnas necesarias.
- Despliegue: el JAR incluye los nuevos casos de uso y controladores; Flyway no aplica cambios. Rollback: revertir el deploy de la aplicación; no requiere rollback de esquema.
- Si durante la implementación apareciera una necesidad de esquema, se crea `V2__*.sql` versionada; nunca se edita V1.

## Open Questions

- ¿Debe `GET /api/appointments/availability` aceptar el `slug` público en C-07 o solo `professionalId`/`chairId` de staff? No cambia el contrato de C-04; se decidirá en C-07.
- ¿Se mostrará la agenda en vista semanal o diaria en el frontend? Afecta solo a C-07, no a este change.

## UI Mockups

- Design system revision: n/a (no hay design-system aprobado que afecte este change).
- Decision: no (no UI) — C-04 es backend/API; no hay pantallas ni componentes visuales.
- Mockups: n/a
- Approval: n/a
- Preview: n/a
- Visual verify: n/a
