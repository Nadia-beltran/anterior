# Proposal

## Why

El repositorio tiene el scaffolding del monorepo (C-01) pero ninguna entidad de dominio, migración ni datos de prueba. Sin los modelos base, la autenticación (C-03) y el change de agenda (C-04) no pueden implementarse. Se necesita la base persistente: entidades JPA, migración Flyway V1 con todas las tablas y constraints, y un seed ficticio en perfil `dev`, además de Testcontainers configurado para los tests de integración.

## What Changes

- Nuevas entidades de dominio en `domain.model`: `Clinic`, `User` (con `Role`: `RECEPTION`, `DENTIST` — el odontólogo es el dueño), `Patient`, `Professional`, `Chair`, `Service`, `WorkingHours`, `ScheduleBlock`, `Appointment` (con enums `status` y `origin`), `AuditEvent` y un mixin de auditoría (`createdAt`, `updatedAt`).
- Puertos en `domain.port` (incluido `BaseRepository[T]` y puertos específicos) con implementaciones JPA en `infrastructure.persistence` y mappers DTO↔entidad.
- Migración `V1__init.sql` con todas las tablas del dominio, FKs, constraints (`UNIQUE`, `CHECK`, `role = DENTIST → professionalId IS NOT NULL`), índices compuestos e índices de exclusión (`EXCLUDE USING gist`) para `appointment` por profesional y por sillón (doble defensa DD-06, preparada para C-04).
- Activación de la extensión `btree_gist` en la migración.
- Cambio de `spring.jpa.hibernate.ddl-auto` de `none` a `validate` (Flyway sigue siendo la única fuente de esquema).
- Seed idempotente solo en perfil `dev`: `Clínica Demo` (slug `demo`, `cancellationHours = 24`), `recepcion@demo.test` (RECEPTION), `odontologo@demo.test` (DENTIST, dueño), `Dra. Demo Uno`, `Sillón 1`, servicios `Consulta`/`Limpieza`/`Obturación`, pacientes ficticios (DNI `00000001`, `00000002`) y `WorkingHours` lunes a viernes 09:00–18:00.
- Tests de integración con Testcontainers PostgreSQL 15: migración aplica desde una base vacía, seed idempotente, `clinic.slug` único, unicidad de `patient (clinicId, dni)`, roles válidos y constraint `role = DENTIST → professionalId IS NOT NULL`.
- No se agregan controladores, endpoints ni autenticación: eso corresponde a C-03 y siguientes.

## Capabilities

### New Capabilities

- `core-models`: persistencia de las entidades base del dominio (clínica, usuarios, pacientes, profesionales, sillones, servicios, horarios, bloqueos, turnos, auditoría), constraints de integridad, migración inicial V1 y seed ficticio en perfil `dev`.

### Modified Capabilities

- (ninguna)

## Impact

- Código nuevo en `backend/src/main/java/ar/edu/turnos/domain/model/`, `domain/port/`, `infrastructure/persistence/` (entidades JPA, repositorios, mappers) y `backend/src/main/resources/db/migration/V1__init.sql`.
- Configuración: `application.yml` (`ddl-auto=validate`), perfil `dev` con seed.
- Dependencias ya presentes (Spring Data JPA, Flyway, PostgreSQL, Testcontainers); no se agregan nuevas.
- Sin cambios en frontend, API pública ni contratos existentes (solo `health-check`).
- Depende de C-01 (archivado). Bloquea C-03 (auth-jwt) y C-04 (appointment-core).
