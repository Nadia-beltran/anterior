# Design

## Context

Ver `proposal.md` (motivación y alcance). El repositorio ya tiene el scaffolding de C-01 (Spring Boot 3.3, Gradle, PostgreSQL 15 vía docker-compose, Flyway inicializado con carpeta `db/migration` vacía, health endpoint). La KB define el modelo de datos (`knowledge-base/04_modelo_de_datos.md`), la arquitectura hexagonal (`knowledge-base/08_arquitectura_propuesta.md`) y la doble defensa (DD-06). Este change crea los modelos, la migración V1, los puertos y el seed; no agrega controladores ni autenticación.

## Goals / Non-Goals

**Goals:**
- Entidades de dominio puras (sin Spring/Hibernate) testeables sin base de datos.
- Migración Flyway V1 con todas las tablas, FKs, constraints, índices y `EXCLUDE USING gist`.
- Implementaciones JPA + mappers + puertos en `domain.port`.
- Seed ficticio idempotente solo en perfil `dev`.
- Tests de integración con Testcontainers PostgreSQL 15.

**Non-Goals:**
- No controladores ni endpoints (C-03/C-04).
- No lógica de agenda (`AgendaPolicy`) ni casos de uso (C-04).
- No autenticación/JWT (C-03).
- No frontend.

## Decisions

1. **Dominio puro + adaptadores JPA.**
   - Decisión: `domain.model` contiene clases Java puras (sin anotaciones JPA); `infrastructure.persistence.jpa` contiene las entidades `@Entity` y los repositorios Spring Data; `infrastructure.persistence.mapper` hace la conversión bidireccional.
   - Alternativa: anotar las entidades de dominio con JPA. Rechazada: acopla el dominio a Hibernate, dificulta tests puros y contradice el patrón hexagonal de la KB.
   - Riesgo: mapeo mecánico duplicado; mitigación: mappers directos, sin frameworks de mapping.

2. **Puerto genérico `BaseRepository<T, ID>`.**
   - Decisión: interfaz en `domain.port` con `findById`, `save`, `delete`, `findAll` (y `findAllByClinicId` donde aplique); repositorios específicos extienden. Implementación delega en `JpaRepository`.
   - Alternativa: un solo repositorio por entidad sin base común. Rechazada: C-02 pide `BaseRepository[T]` explícitamente.

3. **IDs UUID generados por la base.**
   - Decisión: PK `uuid` con default `gen_random_uuid()` en la migración; JPA `@GeneratedValue(strategy = GenerationType.UUID)`; el dominio admite `id` nulo hasta persistir.
   - Alternativa: generar UUID en el dominio. Rechazada: simplifica el seed y evita IDs duplicados en tests de persistencia; la base sigue siendo la fuente.

4. **Enums persistidos como `varchar` con `CHECK`.**
   - Decisión: `@Enumerated(EnumType.STRING)` en JPA y `varchar` + `CHECK` en SQL. Java: `Role`, `AppointmentStatus`, `AppointmentOrigin`, `ToothCondition` (no usado aún), `DepositMethod` (no usado aún).
   - Alternativa: tipos `ENUM` de PostgreSQL. Rechazada: alterar enums requiere migraciones más complejas; varchar + CHECK es portable y simple.

5. **Auditoría por `@PrePersist`/`@PreUpdate` en la entidad JPA.**
   - Decisión: la entidad JPA setea `createdAt`/`updatedAt` en callbacks; el mapper copia a la entidad de dominio. No se agrega Spring Data JPA Auditing para mantener dependencias mínimas.
   - Alternativa: `@CreatedDate`/`@LastModifiedDate` con `AuditingEntityListener`. Rechazada: requiere `@EnableJpaAuditing` y acopla a Spring Data.

6. **Seed con `BCryptPasswordEncoder` de `spring-security-crypto`.**
   - Decisión: agregar `org.springframework.security:spring-security-crypto` (solo el módulo crypto, sin Spring Security completo) para hashear las contraseñas dev en el seed; el seed es un `@Component @Profile("dev")` que implementa `ApplicationRunner`, idempotente (chequea por slug/email antes de insertar) y `@Transactional`.
   - Alternativa: hash precomputado hardcodeado. Rechazada: menos transparente y difícil de reproducir; crypto es liviano.
   - Alternativa: Spring Security completo. Rechazada: autenticación es C-03.

7. **`startAt`/`endAt` como `Instant` en dominio, `timestamptz` en DB.**
   - Decisión: dominio usa `java.time.Instant` (UTC); JPA mapea a `OffsetDateTime`/`Instant` con `columnDefinition = "timestamptz"`; `WorkingHours` usa `LocalTime` + `weekday` (smallint). La conversión a zona `clinic.timezone` ocurre en la capa web.
   - Alternativa: `ZonedDateTime` en dominio. Rechazada: mezcla zona en el modelo; `Instant` es inequívoco.

8. **Tests de integración con Testcontainers.**
   - Decisión: clase base `AbstractIntegrationTest` en `src/test/.../integration/` con `@Testcontainers`, `@Container static PostgreSQLContainer`, `@DynamicPropertySource` y `@ActiveProfiles("test")`; perfil `test` con `application-test.yml` (`ddl-auto=validate`, Flyway habilitado, seed desactivado). Cada test extiende la base.
   - Alternativa: reusar perfil `dev`. Rechazada: el seed interferiría con aserciones de conteo.

9. **EXCLUDE constraints incluidos en V1.**
   - Decisión: la migración V1 ya crea `no_overlap_professional` y `no_overlap_chair` con `btree_gist`, aunque la validación de agenda llega en C-04. Así el esquema queda completo y los tests pueden verificar su presencia.
   - Alternativa: diferir a V2. Rechazada: la KB ya fija el SQL y DD-06 exige doble defensa desde el modelo.

## Risks / Trade-offs

- [Mapeo doble dominio↔JPA] → mitigación: mappers simples y tests de integración que validan round-trip.
- [Seed idempotente depende de chequeos por slug/email] → mitigación: transacción única y claves naturales estables.
- [Testcontainers requiere Docker] → mitigación: IN-04 resuelto (Docker instalado); si falta, los tests de integración se marcan y se reporta.
- [JDK 26 con `--release 17`] → mitigación: ya establecido en C-01; no usar APIs nuevas.

## Migration Plan

- Aplicar V1 sobre base vacía en dev (`docker-compose up postgres`) y verificar con tests. Rollback en dev: `DROP DATABASE` + recrear; en producción (futuro) nueva migración versionada (nunca editar V1).

## Open Questions

- Ninguna que bloquee este change.

## UI Mockups

- Design system revision: n/a (no hay design-system aprobado que afecte este change).
- Decision: no (no UI) — C-02 no incluye cambios visuales.
- Mockups: n/a
- Approval: n/a
- Preview: n/a
- Visual verify: n/a
