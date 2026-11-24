# Modelo de Datos

## Dominios

| Dominio | Entidades | Responsabilidad |
|---|---|---|
| Identidad | `User`, `Role` | Acceso del staff y permisos |
| Configuración | `Clinic`, `Professional`, `Chair`, `Service`, `WorkingHours`, `ScheduleBlock` | Recursos y reglas del consultorio |
| Pacientes | `Patient` | Datos de contacto e identificación |
| Agenda | `Appointment` | Turnos, estados y sus transiciones |
| Clínica | `ClinicalRecord`, `ToothRecord` | Ficha mínima y odontograma |
| Cobros | `Deposit` | Registro manual de seña |
| Auditoría | `AuditEvent` | Trazabilidad de cambios de turno |

## ERD

```
Clinic 1───N Professional
Clinic 1───N Chair
Clinic 1───N Service
Clinic 1───N User

Professional 1───N WorkingHours
Professional 1───N Appointment
Chair        1───N Appointment
Patient      1───N Appointment
Service      1───N Appointment

Patient 1───1 ClinicalRecord
ClinicalRecord 1───N ToothRecord

Appointment 1───N Deposit
Appointment 1───N AuditEvent
```

## Entidades

### Clinic
- `id` UUID PK
- `name` varchar(120) NOT NULL
- `slug` varchar(60) UNIQUE NOT NULL — usado en la ruta pública
- `timezone` varchar(40) DEFAULT 'America/Argentina/Buenos_Aires'
- `cancellationHours` int DEFAULT 24 — antelación mínima de cancelación
- `createdAt`, `updatedAt`

### User
- `id` UUID PK
- `clinicId` UUID FK → Clinic
- `email` varchar(160) UNIQUE NOT NULL
- `passwordHash` varchar(100) NOT NULL
- `fullName` varchar(120) NOT NULL
- `role` enum(`RECEPTION`, `DENTIST`) NOT NULL — `DENTIST` es el dueño del consultorio
- `professionalId` UUID FK → Professional NULL — obligatorio si `role = DENTIST`
- `active` boolean DEFAULT true
- Constraint: `role = DENTIST` ⇒ `professionalId IS NOT NULL`

### Professional
- `id` UUID PK
- `clinicId` UUID FK → Clinic
- `fullName` varchar(120) NOT NULL
- `licenseNumber` varchar(40) NULL (matrícula)
- `color` varchar(7) — color en la agenda
- `active` boolean DEFAULT true

### Chair (sillón / box)
- `id` UUID PK
- `clinicId` UUID FK → Clinic
- `name` varchar(60) NOT NULL — ej. "Sillón 1"
- `active` boolean DEFAULT true
- Unique (`clinicId`, `name`)

### Service (prestación)
- `id` UUID PK
- `clinicId` UUID FK → Clinic
- `name` varchar(120) NOT NULL
- `durationMinutes` int NOT NULL CHECK (durationMinutes BETWEEN 5 AND 480)
- `price` numeric(12,2) NULL
- `requiresDeposit` boolean DEFAULT false
- `active` boolean DEFAULT true

### Patient
- `id` UUID PK
- `clinicId` UUID FK → Clinic
- `dni` varchar(15) NOT NULL — dato ficticio en seeds y tests
- `fullName` varchar(120) NOT NULL
- `phone` varchar(30) NULL
- `email` varchar(160) NULL
- `birthDate` date NULL
- `notes` text NULL
- Unique (`clinicId`, `dni`)

### WorkingHours
- `id` UUID PK
- `professionalId` UUID FK → Professional
- `weekday` smallint NOT NULL CHECK (weekday BETWEEN 1 AND 7)
- `startTime` time NOT NULL
- `endTime` time NOT NULL
- Constraint: `startTime < endTime`
- Unique (`professionalId`, `weekday`, `startTime`)

### ScheduleBlock
- `id` UUID PK
- `clinicId` UUID FK → Clinic
- `professionalId` UUID FK NULL — si es nulo, bloquea todo el consultorio
- `chairId` UUID FK NULL
- `startAt` timestamptz NOT NULL
- `endAt` timestamptz NOT NULL
- `reason` varchar(160)
- Constraint: `startAt < endAt`; al menos uno de `professionalId` o `chairId` no nulo

### Appointment
- `id` UUID PK
- `clinicId` UUID FK → Clinic
- `patientId` UUID FK → Patient
- `professionalId` UUID FK → Professional
- `chairId` UUID FK → Chair
- `serviceId` UUID FK → Service
- `startAt` timestamptz NOT NULL
- `endAt` timestamptz NOT NULL — derivado de `startAt + durationMinutes`
- `status` enum(`SCHEDULED`, `CONFIRMED`, `IN_PROGRESS`, `COMPLETED`, `CANCELLED`, `NO_SHOW`) NOT NULL DEFAULT `SCHEDULED`
- `origin` enum(`PUBLIC`, `RECEPTION`) NOT NULL
- `createdBy` UUID FK → User NULL — nulo en reserva pública
- `cancellationReason` varchar(200) NULL
- `version` bigint NOT NULL DEFAULT 0 — bloqueo optimista
- `createdAt`, `updatedAt`
- Constraint: `startAt < endAt`
- Índice compuesto: (`professionalId`, `startAt`, `endAt`), (`chairId`, `startAt`, `endAt`)

### ClinicalRecord
- `id` UUID PK
- `patientId` UUID FK → Patient UNIQUE
- `anamnesis` text NULL
- `allergies` text NULL
- `medication` text NULL
- `notes` text NULL
- `updatedBy` UUID FK → User
- `updatedAt` timestamptz

### ToothRecord
- `id` UUID PK
- `clinicalRecordId` UUID FK → ClinicalRecord
- `toothNumber` smallint NOT NULL CHECK (toothNumber BETWEEN 11 AND 85) — notación FDI
- `surface` varchar(2) NULL — M, D, V, L, O, I según notación
- `condition` enum(`HEALTHY`, `CARIES`, `FILLED`, `CROWN`, `MISSING`, `EXTRACTED`, `IMPLANT`) NOT NULL
- `notes` varchar(200) NULL
- Unique (`clinicalRecordId`, `toothNumber`, `surface`)

### Deposit
- `id` UUID PK
- `appointmentId` UUID FK → Appointment
- `amount` numeric(12,2) NOT NULL CHECK (amount > 0)
- `method` enum(`CASH`, `TRANSFER`, `CARD`) NOT NULL
- `registeredBy` UUID FK → User
- `registeredAt` timestamptz NOT NULL
- `note` varchar(200) NULL

### AuditEvent
- `id` UUID PK
- `clinicId` UUID FK → Clinic
- `entity` varchar(40) NOT NULL — `Appointment`, `Deposit`, ...
- `entityId` UUID NOT NULL
- `action` enum(`CREATE`, `RESCHEDULE`, `CANCEL`, `STATUS_CHANGE`, `UPDATE`) NOT NULL
- `actorId` UUID FK → User NULL
- `before` jsonb NULL
- `after` jsonb NULL
- `occurredAt` timestamptz NOT NULL

## Seed data inicial

| Entidad | Datos ficticios |
|---|---|
| Clinic | `Clínica Demo`, slug `demo`, `cancellationHours = 24` |
| Users | `recepcion@demo.test` (RECEPTION), `odontologo@demo.test` (DENTIST, dueño) — contraseñas de desarrollo, nunca reales |
| Professional | `Dra. Demo Uno` |
| Chair | `Sillón 1` |
| Services | `Consulta` 30 min, `Limpieza` 40 min, `Obturación` 45 min |
| Patients | `Paciente Ficticio A` (DNI 00000001), `Paciente Ficticio B` (DNI 00000002) |
| WorkingHours | Lunes a viernes 09:00–18:00 para `Dra. Demo Uno` |

> **Regla de datos:** todo dato de ejemplo es ficticio. Está prohibido usar datos reales de pacientes en seeds, tests, capturas o documentación (RN-GL-01).
