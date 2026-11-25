# core-models Specification

## Purpose

Define el modelo de datos base del dominio: entidades, migración inicial, constraints de integridad, mixin de auditoría y seed ficticio en perfil dev, sirviendo como base para autenticación y agenda.

## Requirements

### Requirement: V1 migration applies from an empty database

The system SHALL apply the Flyway migration `V1__init.sql` on startup against an empty PostgreSQL 15 database, creating all domain tables, foreign keys, constraints, indexes and the `btree_gist` extension without errors.

#### Scenario: Fresh database migrates cleanly

- **WHEN** the backend starts with an empty database and Flyway enabled
- **THEN** migration V1 completes successfully and all domain tables exist

#### Scenario: Re-running on migrated database is a no-op

- **WHEN** the backend starts against a database already at V1
- **THEN** Flyway reports no pending migrations and startup succeeds

### Requirement: Clinic slug is unique

The system SHALL enforce uniqueness of `clinic.slug` at the database level.

#### Scenario: Duplicate slug is rejected

- **WHEN** an insert attempts to create a second clinic with an existing slug
- **THEN** the database rejects the insert with a unique-constraint violation

### Requirement: DENTIST role requires a professional

The system SHALL enforce that a `User` with `role = DENTIST` has a non-null `professionalId` at the database level.

#### Scenario: DENTIST without professional is rejected

- **WHEN** an insert attempts to create a user with role DENTIST and null professionalId
- **THEN** the database rejects the insert with a check-constraint violation

#### Scenario: RECEPTION user may have null professionalId

- **WHEN** an insert creates a user with role RECEPTION and null professionalId
- **THEN** the insert succeeds

### Requirement: Patient is unique per clinic by DNI

The system SHALL enforce uniqueness of `(clinicId, dni)` for `Patient`.

#### Scenario: Duplicate DNI in same clinic is rejected

- **WHEN** an insert attempts to create a second patient with the same DNI in the same clinic
- **THEN** the database rejects the insert with a unique-constraint violation

#### Scenario: Same DNI in different clinics is allowed

- **WHEN** two patients share a DNI but belong to different clinics
- **THEN** both inserts succeed

### Requirement: Chair name is unique per clinic

The system SHALL enforce uniqueness of `(clinicId, name)` for `Chair`.

#### Scenario: Duplicate chair name in same clinic is rejected

- **WHEN** an insert attempts to create a second chair with the same name in the same clinic
- **THEN** the database rejects the insert with a unique-constraint violation

### Requirement: WorkingHours validity and uniqueness

The system SHALL enforce `startTime < endTime` and uniqueness of `(professionalId, weekday, startTime)` for `WorkingHours`, with `weekday` between 1 and 7.

#### Scenario: Invalid interval is rejected

- **WHEN** an insert attempts WorkingHours with startTime >= endTime
- **THEN** the database rejects the insert with a check-constraint violation

#### Scenario: Duplicate working hours slot is rejected

- **WHEN** an insert attempts a duplicate `(professionalId, weekday, startTime)`
- **THEN** the database rejects the insert with a unique-constraint violation

### Requirement: ScheduleBlock validity

The system SHALL enforce `startAt < endAt` and that at least one of `professionalId` or `chairId` is non-null for `ScheduleBlock`.

#### Scenario: Block without professional and chair is rejected

- **WHEN** an insert attempts a ScheduleBlock with both professionalId and chairId null
- **THEN** the database rejects the insert with a check-constraint violation

#### Scenario: Invalid interval is rejected

- **WHEN** an insert attempts a ScheduleBlock with startAt >= endAt
- **THEN** the database rejects the insert with a check-constraint violation

### Requirement: Appointment validity and optimistic versioning

The system SHALL enforce `startAt < endAt` for `Appointment`, default `status` to `SCHEDULED`, default `version` to 0, and store `startAt`/`endAt` as `timestamptz`.

#### Scenario: Invalid interval is rejected

- **WHEN** an insert attempts an Appointment with startAt >= endAt
- **THEN** the database rejects the insert with a check-constraint violation

#### Scenario: Defaults are applied

- **WHEN** an Appointment is persisted without explicit status or version
- **THEN** status is SCHEDULED and version is 0

### Requirement: Appointment overlap exclusion constraints exist

The system SHALL define PostgreSQL exclusion constraints `no_overlap_professional` and `no_overlap_chair` on `appointment` using `EXCLUDE USING gist` over `tstzrange(start_at, end_at)` for active statuses, with the `btree_gist` extension enabled.

#### Scenario: Exclusion constraints are present

- **WHEN** the migration has been applied
- **THEN** both exclusion constraints and the btree_gist extension exist in the database

### Requirement: Audit mixin populates timestamps

The system SHALL populate `createdAt` and `updatedAt` on insert and refresh `updatedAt` on update for every entity that includes the audit mixin.

#### Scenario: Timestamps populated on insert

- **WHEN** an auditable entity is persisted
- **THEN** both createdAt and updatedAt are non-null

#### Scenario: updatedAt changes on update

- **WHEN** an auditable entity is updated
- **THEN** updatedAt is greater than or equal to its previous value

### Requirement: Tenant-scoped entities reference a clinic

The system SHALL require every tenant-scoped entity to reference an existing `Clinic` through a non-null `clinicId` foreign key.

#### Scenario: Insert without clinic is rejected

- **WHEN** an insert attempts a tenant-scoped entity with a null or unknown clinicId
- **THEN** the database rejects the insert with a foreign-key or not-null violation

### Requirement: Dev seed is fictitious and idempotent

The system SHALL create fictitious demo data (clinic `demo`, reception and dentist users, professional, chair, services, patients, working hours) only under the `dev` profile, and only if it is not already present.

#### Scenario: Seed runs on empty dev database

- **WHEN** the backend starts under the dev profile against an empty migrated database
- **THEN** the demo clinic, both users, the professional, chair, services, patients and working hours are created

#### Scenario: Seed is idempotent

- **WHEN** the backend starts under the dev profile against a database that already contains the seed
- **THEN** no duplicate rows are created and startup succeeds

### Requirement: No seed outside dev profile

The system SHALL NOT create seed data when running under a profile other than `dev`.

#### Scenario: Non-dev profile has no demo data

- **WHEN** the backend starts under a non-dev profile against an empty migrated database
- **THEN** no clinic, user or patient rows exist after startup
