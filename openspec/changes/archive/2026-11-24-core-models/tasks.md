# Tasks

## 1. Dependencias y configuración

- [x] 1.1 Agregar `org.springframework.security:spring-security-crypto` a `build.gradle` y verificar `./gradlew compileJava` exitoso.
- [x] 1.2 Cambiar `spring.jpa.hibernate.ddl-auto` a `validate` en `application.yml` y crear `application-test.yml` (perfil test: Flyway habilitado, seed desactivado, datasource sobreridable por Testcontainers) y verificar arranque con Postgres dev.

## 2. Migración V1 (RED → GREEN)

- [x] 2.1 Escribir `MigrationIntegrationTest` (Testcontainers Postgres 15) que arranca la app y verifica existencia de todas las tablas del dominio; ejecutar y verificar que falla antes de crear la migración (RED).
- [x] 2.2 Crear `V1__init.sql` con extensión `btree_gist`, tablas, FKs, constraints, índices y exclusion constraints; ejecutar el test de 2.1 y verificar que pasa (GREEN).
- [x] 2.3 Agregar test de idempotencia de Flyway (segundo arranque sin migraciones pendientes) y verificar que pasa.

## 3. Dominio puro

- [x] 3.1 Crear enums `Role`, `AppointmentStatus`, `AppointmentOrigin` en `domain.model` con tests unitarios de valores; verificar compilación y tests.
- [x] 3.2 Crear entidades de dominio puras (`Clinic`, `Professional`, `Chair`, `Service`, `Patient`, `WorkingHours`, `ScheduleBlock`, `Appointment`, `User`, `AuditEvent`) y el mixin `Auditable` (campos `createdAt`/`updatedAt`) con constructores y validaciones mínimas; verificar compilación.
- [x] 3.3 Agregar tests unitarios de invariantes de dominio (`Appointment` startAt<endAt, `WorkingHours` weekday 1–7 y startTime<endTime, `Service` duration 5–480) y verificar que pasan.

## 4. Puertos y persistencia JPA

- [x] 4.1 Definir `BaseRepository<T, ID>` y puertos específicos en `domain.port`; verificar compilación.
- [x] 4.2 Crear entidades JPA en `infrastructure.persistence.jpa` con mapeo, constraints, callbacks de auditoría y enums como varchar; verificar compilación.
- [x] 4.3 Crear repositorios Spring Data JPA y adaptadores que implementan los puertos; verificar compilación.
- [x] 4.4 Crear mappers bidireccionales dominio↔JPA y tests unitarios de round-trip; verificar que pasan.

## 5. Tests de integración de constraints

- [x] 5.1 Test: `clinic.slug` duplicado → violación unique; verificar pasa.
- [x] 5.2 Test: `user` con `role=DENTIST` y `professionalId` nulo → violación check; verificar pasa.
- [x] 5.3 Test: `patient` duplicado `(clinicId, dni)` → violación unique; verificar pasa.
- [x] 5.4 Test: `chair` duplicado `(clinicId, name)` → violación unique; verificar pasa.
- [x] 5.5 Test: `WorkingHours` intervalo inválido y duplicado → violación; verificar pasa.
- [x] 5.6 Test: `ScheduleBlock` sin `professionalId`/`chairId` e intervalo inválido → violación; verificar pasa.
- [x] 5.7 Test: `Appointment` intervalo inválido → violación; defaults `status=SCHEDULED`, `version=0`; verificar pasa.
- [x] 5.8 Test: constraints `no_overlap_professional`, `no_overlap_chair` y extensión `btree_gist` presentes; verificar pasa.
- [x] 5.9 Test: mixin de auditoría popula `createdAt`/`updatedAt` en insert y actualiza `updatedAt` en update; verificar pasa.
- [x] 5.10 Test: entidad tenant-scoped con `clinicId` nulo o desconocido → violación FK/not-null; verificar pasa.

## 6. Seed (perfil dev)

- [x] 6.1 Implementar seed `ApplicationRunner` anotado `@Profile("dev")`, idempotente (chequeo por slug/email), `@Transactional`, usando `BCryptPasswordEncoder`; verificar compilación.
- [x] 6.2 Test de integración: seed en dev crea clínica `demo`, usuarios `recepcion@demo.test` y `odontologo@demo.test`, profesional, sillón, servicios, pacientes y working hours; verificar pasa.
- [x] 6.3 Test de integración: seed idempotente (segundo arranque no duplica filas); verificar pasa.
- [x] 6.4 Test de integración: perfil no-dev no crea datos seed; verificar pasa.

## 7. Verificación final

- [x] 7.1 Ejecutar `./gradlew test` completo y verificar que todos los tests pasan.
- [x] 7.2 Registrar en `CHANGES.md` que C-02 pasa a `[x]` con evidencia (comando y resultado) una vez verificado.

## Workflow follow-up

- Archivar el change tras la revisión del equipo.
- Verificar el resultado archivado.
