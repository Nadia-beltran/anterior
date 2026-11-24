# CHANGES — Secuencia de Implementación

> Índice canónico de todos los changes del proyecto **turnos-odontologia**.
> Cada change es atómico: un agente puede implementarlo en una sesión (~4-6 horas).
> **Leer este archivo antes de empezar un item.**

**Alcance de la entrega vs. alcance del producto.** Este roadmap cubre el MVP completo descripto en `knowledge-base/`. La entrega del trabajo práctico implementa **un solo** change en el ciclo OPSX: [`C-09`](#c-09-appointment-core) `appointment-core`. Los demás quedan planificados y especificados, no implementados. Ver `knowledge-base/09_decisiones_y_supuestos.md §DD-08`.

---

## Cómo usar este documento

1. Identificar el item a implementar y verificar que sus dependencias figuran completas en este roadmap.
2. Leer los docs de la knowledge-base indicados en "Leer antes", con la sección señalada.
3. Acordar el alcance y los criterios de aceptación del item antes de escribir código.
4. Implementar, verificar los criterios acordados y registrar la evidencia (tests, capturas, comandos).
5. Marcar el checkbox `[x]` en este archivo solo cuando la verificación técnica esté completa.

Conservá los IDs de las fichas al editar o reordenar. Para agregar trabajo usá IDs nuevos: no recicles los retirados.

---

## Árbol de dependencias

```
C-01 foundation-setup
  └── C-02 core-models                        ← modelos que todo lo demás referencia
        ├── C-03 auth-jwt
        │     ├── C-04 clinic-resources
        │     │     └── C-05 working-hours
        │     │           └── C-07 schedule-blocks
        │     ├── C-06 patient-registry
        │     └── C-19 frontend-shell
        │           ├── C-20 frontend-agenda
        │           │     ├── C-21 frontend-appointments
        │           │     └── C-22 frontend-clinical
        │           ├── C-23 frontend-admin
        │           └── C-24 frontend-public-booking
        ├── C-08 audit-trail
        └── C-15 notification-port
              └── C-16 appointment-reminders
```

Y el núcleo de agenda, que concentra las dependencias:

```
C-04 + C-05 + C-06 + C-07 + C-08
  └── C-09 appointment-core                   ← CORAZÓN DEL PRODUCTO (change de la entrega)
        ├── C-10 appointment-reschedule
        ├── C-11 appointment-lifecycle
        ├── C-12 public-availability
        │     └── C-13 public-booking
        │           └── C-14 patient-self-service
        ├── C-17 clinical-record
        ├── C-18 deposit-registration
        └── C-25 occupancy-report
```

### Olas de ejecución — 11 olas verificadas contra el grafo

> Una ola es una barrera de sincronización: todos los changes de la ola `N` cierran antes de abrir la `N+1`. Un integrante no toma dos changes en la misma ola.

| Ola | Changes | Paralelos |
|---|---|---|
| 1 | C-01 | 1 |
| 2 | C-02 | 1 |
| 3 | C-03, C-08, C-15 | 3 |
| 4 | C-04, C-06, C-19 | 3 |
| 5 | C-05 | 1 |
| 6 | C-07 | 1 |
| 7 | C-09, C-23 | 2 |
| 8 | C-10, C-12, C-17 | 3 |
| 9 | C-11, C-13, C-18, C-20 | 4 |
| 10 | C-14, C-21, C-22, C-25 | 4 |
| 11 | C-16, C-24 | 2 |

**Verificación:** para cada change, todas sus dependencias pertenecen a olas estrictamente anteriores. `C-09` (ola 7) depende de `C-04` (4), `C-05` (5), `C-06` (4), `C-07` (6) y `C-08` (3). Ninguna ola supera los 5 changes.

**Capacidad ociosa real.** Las olas 1, 2, 5, 6 y 11 tienen 1 o 2 changes: el grafo no permite más. Actividad útil para quien quede libre en esas olas, sin violar dependencias:

- **Olas 4-6:** mockups de `C-20`, `C-22`, `C-23`, `C-24` (la política `system-and-mockups` exige mockup aprobado antes de cada Apply visual).
- **Olas 5-6:** los tests TDD de `AgendaPolicy` (`RN-AG-01..06`) — dominio puro, sin base de datos ni configuración. Escribirlos antes descuenta la mitad de `C-09`.
- **Ola 7:** arnés de Testcontainers y prueba de concurrencia de `C-09`; revisión en vivo del change crítico.
- **Olas 8-11:** revisión de PRs de las ramas paralelas y datos ficticios de seed.

### Camino crítico (7 changes — mínimo irreducible)

```
C-01 → C-02 → C-03 → C-04 → C-05 → C-07 → C-09
```

Ningún change del producto puede empezar sin completar esa cadena: el modelo de datos necesita la configuración del consultorio (profesionales, sillones, prestaciones, horarios y bloqueos) para poder validar una sola regla de agenda.

Desde `C-09` se abren seis ramas terminales; la más larga es `C-12 → C-13 → C-24` (+3), que corresponde al canal público de reserva.

### Plan de 5 integrantes — 11 olas, 5 changes por persona

> Reparto con `Responsable` asignado en cada ficha. Los ids `m1..m5` corresponden a
> `.active-stack/team.json`; los nombres viven en `.active-stack/team.local.json`
> (no versionado, porque el repositorio es público).

| Miembro | Dominio |
|---|---|
| `m1` (líder) | Fundación, acceso, configuración de recursos y el change de la entrega |
| `m2` | Backend de turnos: auditoría, pacientes, reprogramación, ciclo de vida y reportes |
| `m3` | Horarios, bloqueos, pantalla de administración, seña y ficha clínica |
| `m4` | Canal público completo (backend y su interfaz) y shell del frontend |
| `m5` | Notificaciones, historia clínica y pantallas de agenda y turnos |

```
Ola │ m1 (Fundación/Núcleo)     │ m2 (Backend turnos)      │ m3 (Horarios/Admin)   │ m4 (Canal público)     │ m5 (Notif./Clínica)
────┼───────────────────────────┼──────────────────────────┼───────────────────────┼────────────────────────┼──────────────────────────
 1  │ C-01 foundation-setup     │            —             │           —           │           —            │            —
 2  │ C-02 core-models          │            —             │           —           │           —            │            —
 3  │ C-03 auth-jwt             │ C-08 audit-trail         │           —           │           —            │ C-15 notification-port
 4  │ C-04 clinic-resources     │ C-06 patient-registry    │           —           │ C-19 frontend-shell    │            —
 5  │            —              │            —             │ C-05 working-hours    │           —            │            —
 6  │            —              │            —             │ C-07 schedule-blocks  │           —            │            —
 7  │ C-09 appointment-core     │            —             │ C-23 frontend-admin   │           —            │            —
 8  │            —              │ C-10 appt-reschedule     │           —           │ C-12 public-avail.     │ C-17 clinical-record
 9  │            —              │ C-11 appt-lifecycle      │ C-18 deposit-reg.     │ C-13 public-booking    │ C-20 frontend-agenda
10  │            —              │ C-25 occupancy-report    │ C-22 frontend-clinical│ C-14 patient-self-svc  │ C-21 frontend-appts
11  │            —              │            —             │           —           │ C-24 frontend-pub-bkg. │ C-16 appt-reminders
```

**Verificación de dependencias:** cada change tiene todas sus dependencias en olas estrictamente anteriores. Total 25 changes, 5 por integrante, ninguna ola con más de 5 changes.

**Regla anti-conflicto de merge:** cada carpeta de frontend tiene un solo dueño.
`frontend/src/shared/` → `m4`; `features/public-booking/` → `m4`; `features/admin/` y `features/clinical/` → `m3`; `features/agenda/` y `features/appointments/` → `m5`.

**Alternativa para bajar de 11 a 9 olas:** fusionar `C-04 + C-05 + C-06 + C-07` en un solo change `clinic-config`. La cadena queda `C-03 → C-04' → C-09`. No se adopta: el PR resultante (~14-18 h) rompe la atomicidad de "un change por sesión" y concentra el riesgo en el eslabón que todos esperan.

---

## FASE 0 — Cimientos

### [C-01] `foundation-setup`
- **Estado**: `[x]` completado (2026-11-24)
- **Evidencia**: `./gradlew test` → BUILD SUCCESSFUL (4 tests, HealthControllerTest verde); `npm run build` → build OK emitiendo a `backend/src/main/resources/static/`; `GET /api/health` → 200 `{"status":"UP"}` (verificado con backend arrancado).
- **Resultado**: El backend arranca con `./gradlew bootRun` y responde `200` en `/api/health`; `npm run build` compila el frontend sin errores de tipos.
- **Scope**: Scaffolding del monorepo y de la infraestructura base
  - Estructura: `backend/`, `frontend/`, `docs/`, `knowledge-base/`, `design-system/`
  - `backend/`: Spring Boot 3.3 + Gradle wrapper (`./gradlew`), paquete `ar.edu.turnos`, endpoint `GET /api/health`, Flyway inicializado en `src/main/resources/db/migration`
  - `frontend/`: Vite + TypeScript vanilla, `tsconfig` estricto, `npm run build` emitiendo a `backend/src/main/resources/static/`
  - `.env.example` con las variables de `08_arquitectura_propuesta.md §Variables de entorno` y sin valores reales
  - `docker-compose.yml` con PostgreSQL 15 para desarrollo local
  - CI (GitHub Actions): jobs paralelos `backend-test` y `frontend-test`
  - Verifica `java -version` ≥ 17; si falta, el change se bloquea y lo reporta (ver `10_preguntas_abiertas.md §IN-04`)
- **Depende de**: ninguna
- **Zona**: `backend/build.gradle`, `backend/settings.gradle`, `frontend/`, `docker-compose.yml`, `.github/workflows/`
- **Requiere**: opencode · windows
- **Modo**: sdd
- **Responsable**: m1
- **Ola**: 1
- **Governance**: BAJO
- **Leer antes**:
  - `knowledge-base/02_descripcion_general.md` §Stack tecnológico
  - `knowledge-base/08_arquitectura_propuesta.md` §Estructura de directorios
  - `knowledge-base/08_arquitectura_propuesta.md` §Variables de entorno
  - `knowledge-base/01_vision_y_objetivos.md` §Alcance v0.1

---

### [C-02] `core-models`
- **Estado**: `[ ]` pendiente
- **Resultado**: Flyway aplica `V1` desde una base vacía y el seed crea la clínica demo con sus dos usuarios; los tests de integración corren en Testcontainers.
- **Scope**: Modelos base, migración inicial y seed ficticio
  - Modelos: `Clinic`, `User` (con `role`) y mixin de auditoría (`createdAt`, `updatedAt`)
  - Puertos: `BaseRepository[T]` en `domain.port`; implementación JPA en `infrastructure.persistence`
  - Migración `V1__init.sql`: `clinic`, `app_user` (nombre de tabla explícito: `user` es palabra reservada en PostgreSQL)
  - Constraint `role = DENTIST ⇒ professionalId IS NOT NULL` diferida a C-04 (la tabla `professional` no existe todavía); se documenta el aplazamiento en el comentario de la migración
  - Seed solo en perfil `dev`: `Clínica Demo` slug `demo`, `admin@demo.test`, `recepcion@demo.test`
  - `docker-compose` levanta Postgres 15; Testcontainers configurado para tests de integración
  - Tests: migración aplica desde cero, seed idempotente, `clinic.slug` único
- **Depende de**: C-01
- **Zona**: `backend/src/main/java/ar/edu/turnos/domain/model/`, `backend/src/main/java/ar/edu/turnos/infrastructure/persistence/`, `backend/src/main/resources/db/migration/`
- **Requiere**: opencode · windows
- **Modo**: sdd
- **Responsable**: m1
- **Ola**: 2
- **Governance**: CRITICO
- **Leer antes**:
  - `knowledge-base/04_modelo_de_datos.md` §Entidades (Clinic, User)
  - `knowledge-base/04_modelo_de_datos.md` §Seed data inicial
  - `knowledge-base/08_arquitectura_propuesta.md` §Patrones (Repository, hexagonal)
  - `knowledge-base/09_decisiones_y_supuestos.md` §DD-02 (single-tenant)

---

## FASE 1 — Acceso y seguridad

### [C-03] `auth-jwt`
- **Estado**: `[ ]` pendiente
- **Resultado**: `POST /api/auth/login` devuelve tokens válidos; una ruta de staff sin token responde `401` y con rol insuficiente `403`.
- **Scope**: Autenticación del staff con JWT y base de RBAC
  - `POST /api/auth/login` — email + contraseña, hash `bcrypt` (coste 12)
  - `POST /api/auth/refresh` — rotación de refresh token
  - `POST /api/auth/logout` — invalidación del refresh
  - `GET /api/auth/me` — usuario, rol y clínica
  - `SecurityFilterChain` + filtro JWT: access 15 min, refresh 7 días en cookie `HttpOnly`
  - `@PreAuthorize` por rol (`ADMIN`, `RECEPTION`, `DENTIST`) y resolución de la clínica del token
  - Rate limiting en `/api/auth/login` (ventana por IP + email)
  - Tests: login correcto, contraseña incorrecta, token expirado, refresh rotado, acceso denegado por rol, rate limit
- **Depende de**: C-02
- **Zona**: `backend/src/main/java/ar/edu/turnos/infrastructure/security/`, `backend/src/main/java/ar/edu/turnos/infrastructure/web/auth/`
- **Requiere**: opencode · windows
- **Modo**: sdd
- **Responsable**: m1
- **Ola**: 3
- **Governance**: CRITICO
- **Leer antes**:
  - `knowledge-base/03_actores_y_roles.md` §Autenticación
  - `knowledge-base/03_actores_y_roles.md` §RBAC — Matriz de permisos
  - `knowledge-base/05_reglas_de_negocio.md` §Autenticación y acceso (RN-AU-01 a RN-AU-05)
  - `knowledge-base/07_flujos_principales.md` §Flujo 8: Login de staff

---

## FASE 2 — Configuración del consultorio

### [C-04] `clinic-resources`
- **Estado**: `[ ]` pendiente
- **Resultado**: Se crean profesionales, sillones y prestaciones por API; una duración de 500 minutos responde `422` y un sillón duplicado también.
- **Scope**: Alta y edición de los recursos que la agenda necesita
  - Modelos: `Professional`, `Chair`, `Service`
  - Migración `V2__clinic_resources.sql`; se completa aquí la FK `user.professional_id` y su constraint
  - `GET/POST/PUT /api/professionals`, `/api/chairs`, `/api/services` (solo `ADMIN` para escritura)
  - Validación `durationMinutes BETWEEN 5 AND 480`; `name` de sillón único por clínica
  - Desactivación lógica (`active = false`): no borra turnos históricos
  - Seed ampliado: `Dra. Demo Uno`, `Sillón 1`, prestaciones `Consulta` 30 min / `Limpieza` 40 min / `Obturación` 45 min
  - Tests: CRUD, duración fuera de rango, sillón duplicado, desactivar profesional con turnos
- **Depende de**: C-03
- **Zona**: `backend/src/main/java/ar/edu/turnos/domain/model/`, `backend/src/main/java/ar/edu/turnos/infrastructure/web/admin/`, `backend/src/main/resources/db/migration/`
- **Requiere**: opencode · windows
- **Modo**: sdd
- **Responsable**: m1
- **Ola**: 4
- **Governance**: MEDIO
- **Leer antes**:
  - `knowledge-base/04_modelo_de_datos.md` §Entidades (Professional, Chair, Service)
  - `knowledge-base/06_funcionalidades.md` §US-002
  - `knowledge-base/05_reglas_de_negocio.md` §Agenda (RN-AG-04)
  - `knowledge-base/02_descripcion_general.md` §API REST

---

### [C-05] `working-hours`
- **Estado**: `[ ]` pendiente
- **Resultado**: Se guardan horarios por profesional y el reemplazo del set completo es atómico; una franja invertida responde `422`.
- **Scope**: Horarios de atención por profesional
  - Modelo `WorkingHours` (`weekday` 1-7, `startTime`, `endTime`, única por profesional/día/inicio)
  - Migración `V3__working_hours.sql`
  - `GET/PUT /api/professionals/{id}/working-hours` — reemplazo del set completo en una transacción
  - Validación `startTime < endTime` y no solapamiento entre franjas del mismo día
  - Seed: `Dra. Demo Uno` lunes a viernes 09:00-18:00
  - Tests: reemplazo completo, franja invertida, solapamiento de franjas, día sin horario
- **Depende de**: C-04
- **Zona**: `backend/src/main/java/ar/edu/turnos/domain/model/WorkingHours.java`, `backend/src/main/java/ar/edu/turnos/infrastructure/web/admin/`, `backend/src/main/resources/db/migration/`
- **Requiere**: opencode · windows
- **Modo**: sdd
- **Responsable**: m3
- **Ola**: 5
- **Governance**: MEDIO
- **Leer antes**:
  - `knowledge-base/04_modelo_de_datos.md` §Entidades (WorkingHours)
  - `knowledge-base/05_reglas_de_negocio.md` §Agenda (RN-AG-05)
  - `knowledge-base/06_funcionalidades.md` §US-002 (CA-4)

---

### [C-06] `patient-registry`
- **Estado**: `[ ]` pendiente
- **Resultado**: Se registra un paciente con DNI único; el intento de duplicar el DNI responde `409` sin crear el segundo registro.
- **Scope**: Registro de pacientes con identidad mínima
  - Modelo `Patient` con `dni` único por clínica
  - Migración `V4__patients.sql`
  - `GET/POST/PUT /api/patients` (staff autenticado); búsqueda por DNI o apellido
  - Validación: DNI, nombre completo y al menos un contacto (RN-PA-02)
  - Upsert interno reutilizable por el canal público (`findOrCreateByDni`) — lo consume C-13
  - Prohibición explícita de datos reales en seeds y fixtures (RN-GL-01): dos pacientes ficticios `00000001` y `00000002`
  - Tests: DNI duplicado, paciente sin contacto, búsqueda, aislamiento por clínica
- **Depende de**: C-03
- **Zona**: `backend/src/main/java/ar/edu/turnos/domain/model/Patient.java`, `backend/src/main/java/ar/edu/turnos/infrastructure/web/patients/`, `backend/src/main/resources/db/migration/`
- **Requiere**: opencode · windows
- **Modo**: sdd
- **Responsable**: m2
- **Ola**: 4
- **Governance**: MEDIO
- **Leer antes**:
  - `knowledge-base/04_modelo_de_datos.md` §Entidades (Patient)
  - `knowledge-base/05_reglas_de_negocio.md` §Pacientes (RN-PA-01 a RN-PA-03)
  - `knowledge-base/06_funcionalidades.md` §US-004
  - `knowledge-base/03_actores_y_roles.md` §RBAC — Matriz de permisos

---

### [C-07] `schedule-blocks`
- **Estado**: `[ ]` pendiente
- **Resultado**: Se crea un bloqueo y un turno dentro de él responde `422`; `GET /api/blocks/impact` lista los turnos afectados.
- **Scope**: Bloqueos de agenda por ausencia o feriado
  - Modelo `ScheduleBlock` (`startAt`, `endAt`, `professionalId` y/o `chairId`, `reason`)
  - Migración `V5__schedule_blocks.sql` con índice por rango
  - `GET/POST/DELETE /api/blocks` (solo `ADMIN`)
  - Validación: `startAt < endAt`; al menos uno de `professionalId` o `chairId`
  - `GET /api/blocks/impact?from=&to=` — lista los turnos que quedarían afectados antes de confirmar
  - Tests: bloqueo por profesional, bloqueo por sillón, bloqueo que impacta turnos existentes, rango invertido
- **Depende de**: C-05
- **Zona**: `backend/src/main/java/ar/edu/turnos/domain/model/ScheduleBlock.java`, `backend/src/main/java/ar/edu/turnos/infrastructure/web/admin/`, `backend/src/main/resources/db/migration/`
- **Requiere**: opencode · windows
- **Modo**: sdd
- **Responsable**: m3
- **Ola**: 6
- **Governance**: MEDIO
- **Leer antes**:
  - `knowledge-base/04_modelo_de_datos.md` §Entidades (ScheduleBlock)
  - `knowledge-base/06_funcionalidades.md` §US-003
  - `knowledge-base/05_reglas_de_negocio.md` §Agenda (RN-AG-06)

---

## FASE 3 — Agenda y turnos (núcleo del producto)

### [C-08] `audit-trail`
- **Estado**: `[ ]` pendiente
- **Resultado**: Cada mutación auditada deja un `AuditEvent` consultable con `before` y `after`; un usuario no administrador recibe `403`.
- **Scope**: Trazabilidad de mutaciones, requisito de todos los changes de turno
  - Modelo `AuditEvent` (`entity`, `entityId`, `action`, `actorId`, `before`, `after`, `occurredAt`)
  - Migración `V6__audit_events.sql` con índice `(entity, entityId, occurredAt)`
  - Puerto `AuditPort` en `domain.port` + adaptador JPA; el dominio no conoce el mecanismo de persistencia
  - Helper `AuditRecorder.record(action, entity, before, after)` invocable desde los casos de uso
  - `GET /api/audit?entity=&from=&to=` (solo `ADMIN`), paginado
  - Tests: registro con `before`/`after`, filtrado por entidad y rango, acceso denegado a no-admin
- **Depende de**: C-02
- **Zona**: `backend/src/main/java/ar/edu/turnos/domain/port/AuditPort.java`, `backend/src/main/java/ar/edu/turnos/infrastructure/persistence/audit/`, `backend/src/main/resources/db/migration/`
- **Requiere**: opencode · windows
- **Modo**: sdd
- **Responsable**: m2
- **Ola**: 3
- **Governance**: ALTO
- **Leer antes**:
  - `knowledge-base/04_modelo_de_datos.md` §Entidades (AuditEvent)
  - `knowledge-base/05_reglas_de_negocio.md` §Turnos (RN-TU-05)
  - `knowledge-base/06_funcionalidades.md` §US-014
  - `knowledge-base/08_arquitectura_propuesta.md` §Patrones (Adapter, puertos)

---

### [C-09] `appointment-core` ← **change de la entrega OPSX**
- **Estado**: `[ ]` pendiente
- **Resultado**: Dos solicitudes concurrentes al mismo horario producen un `201` y un `409`; un turno que empieza al terminar otro se acepta; superponer por profesional o por sillón se rechaza.
- **Scope**: Creación de turnos con prevención de solapamiento por profesional y por sillón — el caso con las reglas verificables del MVP
  - Modelo `Appointment` (`startAt`, `endAt`, `status`, `origin`, `version` para bloqueo optimista, `serviceId`, `professionalId`, `chairId`, `patientId`)
  - Migración `V7__appointments.sql`: extensión `btree_gist` + dos `EXCLUDE USING gist` (`no_overlap_professional`, `no_overlap_chair`) con predicado sobre estados activos
  - `AgendaPolicy` puro (sin Spring): `RN-AG-01` solapamiento profesional, `RN-AG-02` solapamiento sillón, `RN-AG-03` borde abierto (`nuevoStart < existenteEnd && nuevoEnd > existenteStart`), `RN-AG-04` duración derivada de la prestación, `RN-AG-05` dentro de `WorkingHours`, `RN-AG-06` sin bloqueo
  - `CreateAppointmentService`: cálculo de `endAt`, validaciones de dominio, persistencia y `AuditEvent` (`CREATE`) en una transacción
  - `POST /api/appointments` → `201`, `409` en conflicto de concurrencia, `422` en regla de negocio
  - `GET /api/appointments?from=&to=&professionalId=&chairId=` y `GET /api/agenda`
  - `GET /api/appointments/availability?…` — cálculo de huecos libres reutilizable por C-12
  - `ProblemDetail` (RFC 7807) para los errores de negocio, sin filtrar datos de terceros
  - Tests obligatorios de la matriz de `05_reglas_de_negocio.md`: superposición por profesional, superposición por sillón, borde abierto aceptado, turno en el pasado, fuera de horario, dentro de un bloqueo, y **dos reservas concurrentes → una sola confirmada**
- **Depende de**: C-04, C-05, C-06, C-07, C-08
- **Zona**: `backend/src/main/java/ar/edu/turnos/domain/policy/`, `backend/src/main/java/ar/edu/turnos/domain/model/Appointment.java`, `backend/src/main/java/ar/edu/turnos/application/usecase/`, `backend/src/main/resources/db/migration/`
- **Requiere**: opencode · windows
- **Modo**: sdd
- **Responsable**: m1
- **Ola**: 7
- **Governance**: CRITICO
- **Leer antes**:
  - `knowledge-base/05_reglas_de_negocio.md` §Agenda (RN-AG-01 a RN-AG-12)
  - `knowledge-base/07_flujos_principales.md` §Flujo 1: Crear un turno sin solapamiento
  - `knowledge-base/04_modelo_de_datos.md` §Entidades (Appointment)
  - `knowledge-base/08_arquitectura_propuesta.md` §Seguridad (restricción de exclusión)
  - `knowledge-base/09_decisiones_y_supuestos.md` §DD-06 (doble defensa)

---

### [C-10] `appointment-reschedule`
- **Estado**: `[ ]` pendiente
- **Resultado**: Reprogramar a un horario ocupado responde `409` y el turno original conserva su horario; reprogramar a uno libre libera el anterior y deja el `AuditEvent`.
- **Scope**: Reprogramación con liberación atómica del horario anterior
  - `POST /api/appointments/{id}/reschedule` — `newStartAt`, `professionalId`, `chairId`
  - Una sola transacción: valida el nuevo intervalo, y solo si pasa actualiza; si falla, el turno original queda intacto (RN-AG-07)
  - Reutiliza `AgendaPolicy` de C-09 sin duplicar reglas
  - `AuditEvent` (`RESCHEDULE`) con `before` y `after`
  - Reprograma los recordatorios pendientes (integración con C-16 cuando exista; en su ausencia, marca los envíos como obsoletos)
  - Tests: movimiento válido libera el anterior, movimiento inválido no libera nada, movimiento al mismo horario, concurrencia sobre el destino
- **Depende de**: C-09
- **Zona**: `backend/src/main/java/ar/edu/turnos/application/usecase/`, `backend/src/main/java/ar/edu/turnos/infrastructure/web/appointments/`
- **Requiere**: opencode · windows
- **Modo**: sdd
- **Responsable**: m2
- **Ola**: 8
- **Governance**: ALTO
- **Leer antes**:
  - `knowledge-base/07_flujos_principales.md` §Flujo 3: Reprogramación con liberación atómica
  - `knowledge-base/05_reglas_de_negocio.md` §Agenda (RN-AG-07)
  - `knowledge-base/06_funcionalidades.md` §US-005
  - `knowledge-base/08_arquitectura_propuesta.md` §Patrones (transacción por caso de uso)

---

### [C-11] `appointment-lifecycle`
- **Estado**: `[ ]` pendiente
- **Resultado**: Cancelar dentro de las 24 h responde `422`; cancelar fuera de plazo libera el horario; `CANCELLED → COMPLETED` responde `422`.
- **Scope**: Máquina de estados del turno, cancelación y ausencias
  - Transiciones válidas: `SCHEDULED → CONFIRMED → IN_PROGRESS → COMPLETED`; desde `SCHEDULED` o `CONFIRMED` a `CANCELLED` o `NO_SHOW`; `COMPLETED` y `CANCELLED` finales (RN-TU-01)
  - `POST /api/appointments/{id}/cancel` con `reason`; valida `clinic.cancellationHours` (24 h por defecto) y rechaza turnos `IN_PROGRESS` o `COMPLETED`
  - `PATCH /api/appointments/{id}/status` para asistencia, atención y ausencia
  - Liberación inmediata del horario al cancelar
  - `AuditEvent` (`CANCEL`, `STATUS_CHANGE`)
  - Tests: transición inválida rechazada, cancelación fuera de plazo rechazada, cancelación de turno iniciado rechazada, cancelación libera el horario, `NO_SHOW` no libera
- **Depende de**: C-09
- **Zona**: `backend/src/main/java/ar/edu/turnos/application/usecase/`, `backend/src/main/java/ar/edu/turnos/infrastructure/web/appointments/`
- **Requiere**: opencode · windows
- **Modo**: sdd
- **Responsable**: m2
- **Ola**: 9
- **Governance**: ALTO
- **Leer antes**:
  - `knowledge-base/05_reglas_de_negocio.md` §Turnos (RN-TU-01), §Agenda (RN-AG-08, RN-AG-10)
  - `knowledge-base/07_flujos_principales.md` §Flujo 4: Cancelación
  - `knowledge-base/06_funcionalidades.md` §US-006, §US-007
  - `knowledge-base/04_modelo_de_datos.md` §Entidades (Appointment.status)

---

## FASE 4 — Canal público de reserva

### [C-12] `public-availability`
- **Estado**: `[ ]` pendiente
- **Resultado**: `GET /api/public/availability` devuelve solo rangos horarios libres y ninguna respuesta incluye nombres de pacientes.
- **Scope**: Consulta pública de disponibilidad sin exponer datos de pacientes
  - `GET /api/public/clinics/{slug}`, `/services`, `/professionals` — datos mínimos del consultorio
  - `GET /api/public/availability?serviceId=&professionalId=&from=&to=` — devuelve **solo rangos horarios libres**, nunca nombres ni datos de turnos
  - Reutiliza el cálculo de huecos de C-09 (RN-AG-01, 02, 05, 06)
  - Rate limit por IP; `404` si el slug no existe
  - Tests: disponibilidad no filtra pacientes, respeta duración por prestación, excluye bloqueos, rate limit responde `429`
- **Depende de**: C-09
- **Zona**: `backend/src/main/java/ar/edu/turnos/infrastructure/web/public/`
- **Requiere**: opencode · windows
- **Modo**: sdd
- **Responsable**: m4
- **Ola**: 8
- **Governance**: ALTO
- **Leer antes**:
  - `knowledge-base/03_actores_y_roles.md` §Rutas públicas
  - `knowledge-base/05_reglas_de_negocio.md` §Excepciones globales (RN-GL-05), §Autenticación (RN-AU-05)
  - `knowledge-base/07_flujos_principales.md` §Flujo 2: Reserva pública del paciente
  - `knowledge-base/06_funcionalidades.md` §US-008

---

### [C-13] `public-booking`
- **Estado**: `[ ]` pendiente
- **Resultado**: La reserva pública crea el turno con `origin = PUBLIC`, devuelve el código de gestión y responde `409` con alternativas si el horario se ocupó.
- **Scope**: Reserva del paciente sin cuenta ni app
  - `POST /api/public/appointments` — paciente por DNI (upsert de C-06) + creación con `origin = PUBLIC` reutilizando `CreateAppointmentService`
  - Código de gestión único y no adivinable, devuelto en la respuesta y enviado por email cuando C-15 esté disponible
  - Validación: nombre, DNI y al menos un contacto (RN-TU-02); sin contacto no se crea
  - `409` con alternativas si el horario se ocupa entre la consulta y la confirmación
  - Rate limit y captcha opcional ante abuso
  - La respuesta no incluye la agenda ni datos de terceros
  - Tests: reserva exitosa, horario tomado en el medio, paciente existente reutilizado, sin contacto rechazado, código no adivinable
- **Depende de**: C-12
- **Zona**: `backend/src/main/java/ar/edu/turnos/infrastructure/web/public/`, `backend/src/main/java/ar/edu/turnos/application/usecase/`
- **Requiere**: opencode · windows
- **Modo**: sdd
- **Responsable**: m4
- **Ola**: 9
- **Governance**: ALTO
- **Leer antes**:
  - `knowledge-base/07_flujos_principales.md` §Flujo 2: Reserva pública del paciente
  - `knowledge-base/05_reglas_de_negocio.md` §Turnos (RN-TU-02, RN-TU-03, RN-TU-04)
  - `knowledge-base/06_funcionalidades.md` §US-008
  - `knowledge-base/09_decisiones_y_supuestos.md` §DD-03 (paciente sin cuenta)

---

### [C-14] `patient-self-service`
- **Estado**: `[ ]` pendiente
- **Resultado**: Con el código de gestión se consulta, cancela o reprograma el turno; un código inválido responde `404`.
- **Scope**: Gestión del propio turno con el código recibido
  - `GET /api/public/appointments/{managementCode}` — detalle acotado del turno
  - `POST /api/public/appointments/{managementCode}/cancel` y `/reschedule`
  - Respetan `cancellationHours` y la liberación atómica (reutilizan C-10 y C-11)
  - El código se compara en tiempo constante; no se puede enumerar
  - Tests: código inválido `404`, cancelación dentro de plazo, cancelación fuera de plazo `422`, reprogramación que libera el horario anterior
- **Depende de**: C-13, C-10, C-11
- **Zona**: `backend/src/main/java/ar/edu/turnos/infrastructure/web/public/`
- **Requiere**: opencode · windows
- **Modo**: sdd
- **Responsable**: m4
- **Ola**: 10
- **Governance**: MEDIO
- **Leer antes**:
  - `knowledge-base/06_funcionalidades.md` §US-009
  - `knowledge-base/05_reglas_de_negocio.md` §Agenda (RN-AG-08), §Turnos (RN-TU-05)
  - `knowledge-base/03_actores_y_roles.md` §Rutas públicas

---

## FASE 5 — Notificaciones

### [C-15] `notification-port`
- **Estado**: `[ ]` pendiente
- **Resultado**: El adaptador de email entrega a un SMTP falso y el de WhatsApp registra en log sin abrir ninguna conexión de red.
- **Scope**: Puerto de mensajería con email activo y WhatsApp simulado
  - Interfaz `NotificationPort.send(Notification)` en `domain.port`
  - `EmailNotificationAdapter` (SMTP configurable por variables de entorno) y `WhatsAppNotificationAdapter` simulado que registra en log y no envía
  - Selección de canal por `NOTIFICATION_CHANNEL`
  - Plantillas de confirmación, recordatorio y cancelación en texto plano + HTML mínimo
  - El fallo de envío no rompe el caso de uso que lo invoca (RN-GL-04)
  - Tests: adaptador de email con servidor falso, adaptador de WhatsApp no realiza llamadas de red, fallo de envío no propaga excepción al dominio
- **Depende de**: C-02
- **Zona**: `backend/src/main/java/ar/edu/turnos/domain/port/NotificationPort.java`, `backend/src/main/java/ar/edu/turnos/infrastructure/notification/`
- **Requiere**: opencode · windows
- **Modo**: sdd
- **Responsable**: m5
- **Ola**: 3
- **Governance**: MEDIO
- **Leer antes**:
  - `knowledge-base/02_descripcion_general.md` §Integraciones externas
  - `knowledge-base/09_decisiones_y_supuestos.md` §DD-04 (WhatsApp como puerto)
  - `knowledge-base/05_reglas_de_negocio.md` §Excepciones globales (RN-GL-04)

---

### [C-16] `appointment-reminders`
- **Estado**: `[ ]` pendiente
- **Resultado**: Ejecutar el job dos veces en la misma ventana envía un solo recordatorio; un turno cancelado no genera ningún envío.
- **Scope**: Recordatorios automáticos idempotentes
  - Job programado cada 15 minutos (`REMINDER_JOB_ENABLED`)
  - Ventanas de 24 h y 2 h antes del turno, solo para `SCHEDULED` y `CONFIRMED`
  - Tabla `reminder_dispatch` (o equivalente) que garantiza un envío por turno y ventana: idempotencia real, no por memoria
  - Cancelación o reprogramación invalida los envíos pendientes
  - Registro de resultado `SENT` / `FAILED` / `SKIPPED` con reintento y backoff
  - Tests: no duplica envío si el job corre dos veces, no envía para turnos cancelados, reintenta fallos, respeta `prefers` de canal configurado
- **Depende de**: C-15, C-13
- **Zona**: `backend/src/main/java/ar/edu/turnos/infrastructure/scheduling/`, `backend/src/main/resources/db/migration/`
- **Requiere**: opencode · windows
- **Modo**: sdd
- **Responsable**: m5
- **Ola**: 11
- **Governance**: MEDIO
- **Leer antes**:
  - `knowledge-base/07_flujos_principales.md` §Flujo 5: Recordatorio automático
  - `knowledge-base/06_funcionalidades.md` §US-010
  - `knowledge-base/09_decisiones_y_supuestos.md` §DD-07 (email como canal del MVP)

---

## FASE 6 — Historia clínica

### [C-17] `clinical-record`
- **Estado**: `[ ]` pendiente
- **Resultado**: Recepción lee la ficha pero recibe `403` al intentar editarla; el odontograma guarda condición por pieza y superficie en notación FDI.
- **Scope**: Ficha clínica mínima y odontograma
  - Modelos `ClinicalRecord` (1:1 con paciente) y `ToothRecord` (`toothNumber` FDI 11-85, `surface`, `condition`)
  - Migración `V8__clinical_records.sql` con unicidad `(clinicalRecordId, toothNumber, surface)`
  - `GET/PUT /api/patients/{id}/clinical-record` — lectura para recepción y administrador; escritura solo `DENTIST`
  - `GET/PUT /api/patients/{id}/odontogram`
  - Toda escritura registra `updatedBy` y `updatedAt` (RN-CL-03) y emite `AuditEvent`
  - Sin imágenes, receta electrónica ni firma digital (RN-CL-04)
  - Tests: recepción no puede editar, odontograma valida rango FDI, unicidad por pieza y superficie, trazabilidad de edición
- **Depende de**: C-06, C-09
- **Zona**: `backend/src/main/java/ar/edu/turnos/domain/model/ClinicalRecord.java`, `backend/src/main/java/ar/edu/turnos/domain/model/ToothRecord.java`, `backend/src/main/java/ar/edu/turnos/infrastructure/web/clinical/`
- **Requiere**: opencode · windows
- **Modo**: sdd
- **Responsable**: m5
- **Ola**: 8
- **Governance**: ALTO
- **Leer antes**:
  - `knowledge-base/04_modelo_de_datos.md` §Entidades (ClinicalRecord, ToothRecord)
  - `knowledge-base/05_reglas_de_negocio.md` §Clínica (RN-CL-01 a RN-CL-04)
  - `knowledge-base/06_funcionalidades.md` §US-011, §US-012
  - `knowledge-base/09_decisiones_y_supuestos.md` §DD-09 (ficha mínima)

---

## FASE 7 — Cobros

### [C-18] `deposit-registration`
- **Estado**: `[ ]` pendiente
- **Resultado**: Se registra una seña con importe y medio de pago; una seña sobre un turno cancelado responde `422`.
- **Scope**: Registro manual de la seña en el mostrador
  - Modelo `Deposit` (`amount`, `method`, `registeredBy`, `registeredAt`, `note`)
  - Migración `V9__deposits.sql`
  - `POST /api/appointments/{id}/deposit` (recepción y administrador) y `GET /api/appointments/{id}/deposit`
  - Validación `amount > 0`; rechazo si el turno está cancelado; `AuditEvent`
  - Sin pasarela de pago: no hay integración externa (RN-CO-01)
  - Tests: importe inválido, seña sobre turno cancelado, seña múltiple sobre el mismo turno, auditoría registrada
- **Depende de**: C-09
- **Zona**: `backend/src/main/java/ar/edu/turnos/domain/model/Deposit.java`, `backend/src/main/java/ar/edu/turnos/infrastructure/web/appointments/`, `backend/src/main/resources/db/migration/`
- **Requiere**: opencode · windows
- **Modo**: sdd
- **Responsable**: m3
- **Ola**: 9
- **Governance**: MEDIO
- **Leer antes**:
  - `knowledge-base/04_modelo_de_datos.md` §Entidades (Deposit)
  - `knowledge-base/05_reglas_de_negocio.md` §Cobros (RN-CO-01 a RN-CO-04)
  - `knowledge-base/06_funcionalidades.md` §US-013
  - `knowledge-base/09_decisiones_y_supuestos.md` §DD-05 (seña manual)

---

## FASE 8 — Interfaz de staff

> Todos los changes de esta fase consumen `design-system/tokens.css` y `design-system/brand.js` (Revisión 2, aprobada). Cada change visual requiere su mockup aprobado antes de Apply, según la política `system-and-mockups`.

### [C-19] `frontend-shell`
- **Estado**: `[ ]` pendiente
- **Resultado**: Sin sesión, cualquier ruta de staff redirige al login; con sesión, el token se refresca solo antes de expirar.
- **Scope**: Esqueleto de la aplicación de staff
  - Router mínimo sin framework, layout con topbar y sidebar, guard de sesión
  - Cliente HTTP tipado con refresco automático de token y manejo de `ProblemDetail`
  - Formateadores de fecha (`lun 24 nov, 10:30`) e importes (`ARS 12.500`) según `design-system/brand.md`
  - Importa `tokens.css`; sin valores de color literales en componentes
  - Estado vacío, de carga y de error genéricos
  - Tests: guard redirige sin sesión, refresco de token, formateadores con zona `America/Argentina/Buenos_Aires`
- **Depende de**: C-03
- **Zona**: `frontend/src/shared/`, `frontend/src/main.ts`, `frontend/package.json`, `frontend/tsconfig.json`
- **Requiere**: opencode · windows
- **Modo**: sdd
- **Responsable**: m4
- **Ola**: 4
- **Governance**: BAJO
- **Leer antes**:
  - `knowledge-base/08_arquitectura_propuesta.md` §Estructura de directorios (frontend)
  - `design-system/README.md` §Uso en mockups posteriores
  - `design-system/brand.md` §Voz y microcopy
  - `knowledge-base/02_descripcion_general.md` §API REST

---

### [C-20] `frontend-agenda`
- **Estado**: `[ ]` pendiente
- **Resultado**: La agenda muestra los turnos del día agrupados por profesional y oculta los cancelados; a 390 px no hay scroll horizontal.
- **Scope**: Agenda diaria y semanal de recepción
  - Vista día y semana, filtros por profesional y sillón, navegación de fechas
  - Turnos con hora, paciente, prestación, profesional, sillón y badge de estado
  - Huecos libres visibles con su duración real
  - Acciones por turno: ver ficha, reprogramar, cancelar, registrar seña
  - Responsive 390 px y 1440 px; sin scroll horizontal
  - Tests: agrupación por profesional, exclusión de cancelados por defecto, cambio de semana, tap targets ≥ 44 px
- **Depende de**: C-19, C-09
- **Zona**: `frontend/src/features/agenda/`
- **Requiere**: opencode · windows
- **Modo**: sdd
- **Responsable**: m5
- **Ola**: 9
- **Governance**: MEDIO
- **Leer antes**:
  - `knowledge-base/06_funcionalidades.md` §US-001
  - `knowledge-base/07_flujos_principales.md` §Flujo 1
  - `design-system/components.html` §Agenda y turnos

---

### [C-21] `frontend-appointments`
- **Estado**: `[ ]` pendiente
- **Resultado**: Crear un turno en horario ocupado muestra el conflicto y las alternativas en texto; la duración del formulario no es editable.
- **Scope**: Alta, reprogramación y cancelación desde recepción
  - Formulario de creación con paciente, prestación, profesional, sillón y horario; duración no editable
  - Selección de horario sobre la disponibilidad real, con conflicto `409` explicado y alternativas
  - Diálogos de reprogramación y cancelación con motivo
  - Mensajes de error de negocio en texto, no solo color
  - Tests: validación de campos, conflicto muestra alternativas, cancelación fuera de plazo bloqueada con mensaje
- **Depende de**: C-20, C-10, C-11
- **Zona**: `frontend/src/features/appointments/`
- **Requiere**: opencode · windows
- **Modo**: sdd
- **Responsable**: m5
- **Ola**: 10
- **Governance**: MEDIO
- **Leer antes**:
  - `knowledge-base/06_funcionalidades.md` §US-004, §US-005, §US-006, §US-007
  - `knowledge-base/05_reglas_de_negocio.md` §Agenda (RN-AG-08), §Turnos (RN-TU-01)
  - `design-system/brand.md` §Voz y microcopy

---

### [C-22] `frontend-clinical`
- **Estado**: `[ ]` pendiente
- **Resultado**: El odontólogo edita y guarda la ficha desde el turno; recepción la ve sin botón de edición.
- **Scope**: Ficha clínica y odontograma en la interfaz
  - Ficha abierta desde el turno en un clic
  - Edición de anamnesis, alergias, medicación y notas solo para odontólogo; recepción en modo lectura
  - Odontograma FDI interactivo por pieza y superficie
  - Indicador de última edición (`updatedBy`, `updatedAt`)
  - Tests: recepción sin botón de edición, guardado del odontograma, representación de las 32 piezas
- **Depende de**: C-17, C-20
- **Zona**: `frontend/src/features/clinical/`
- **Requiere**: opencode · windows
- **Modo**: sdd
- **Responsable**: m3
- **Ola**: 10
- **Governance**: ALTO
- **Leer antes**:
  - `knowledge-base/06_funcionalidades.md` §US-011, §US-012
  - `knowledge-base/05_reglas_de_negocio.md` §Clínica (RN-CL-01 a RN-CL-04)
  - `knowledge-base/03_actores_y_roles.md` §RBAC

---

### [C-23] `frontend-admin`
- **Estado**: `[ ]` pendiente
- **Resultado**: El administrador da de alta una prestación y un bloqueo con su impacto listado; un usuario no administrador no accede a la pantalla.
- **Scope**: Configuración del consultorio en la interfaz
  - ABM de profesionales, sillones, prestaciones y horarios de trabajo
  - Gestión de bloqueos de agenda con vista previa de turnos afectados
  - Pantalla de auditoría con filtros por entidad y rango
  - Solo visible para `ADMIN`
  - Tests: alta de prestación con duración inválida, alta de sillón duplicado, bloqueo con impacto listado, auditoría filtrada
- **Depende de**: C-19, C-04, C-05, C-07
- **Zona**: `frontend/src/features/admin/`
- **Requiere**: opencode · windows
- **Modo**: sdd
- **Responsable**: m3
- **Ola**: 7
- **Governance**: MEDIO
- **Leer antes**:
  - `knowledge-base/06_funcionalidades.md` §US-002, §US-003, §US-014
  - `knowledge-base/03_actores_y_roles.md` §RBAC
  - `knowledge-base/04_modelo_de_datos.md` §Entidades (WorkingHours, ScheduleBlock)

---

## FASE 9 — Canal público (interfaz)

### [C-24] `frontend-public-booking`
- **Estado**: `[ ]` pendiente
- **Resultado**: Un paciente completa la reserva a 390 px en menos de 60 s y recibe su código de gestión.
- **Scope**: Flujo de reserva del paciente, mobile-first
  - Ruta pública por slug del consultorio, sin login ni instalación
  - Pasos: prestación → profesional → horario → datos → confirmación
  - Validación de DNI y contacto en línea; conflicto de horario con alternativas
  - Pantalla de confirmación con código de gestión y opción de cancelar o reprogramar
  - Funciona a 390 px sin desborde; objetivo de reserva ≤ 60 s
  - Tests: flujo completo en mobile, conflicto de horario, cancelación con código, sin datos de terceros en la respuesta
- **Depende de**: C-19, C-13
- **Zona**: `frontend/src/features/public-booking/`
- **Requiere**: opencode · windows
- **Modo**: sdd
- **Responsable**: m4
- **Ola**: 11
- **Governance**: ALTO
- **Leer antes**:
  - `knowledge-base/06_funcionalidades.md` §US-008, §US-009
  - `knowledge-base/07_flujos_principales.md` §Flujo 2
  - `knowledge-base/01_vision_y_objetivos.md` §Métricas de éxito
  - `design-system/brand.md` §Voz y microcopy

---

## FASE 10 — Reportes

### [C-25] `occupancy-report`
- **Estado**: `[ ]` pendiente
- **Resultado**: `GET /api/reports/occupancy` devuelve porcentajes por profesional y por sillón que excluyen cancelados y no incluyen datos personales.
- **Scope**: Ocupación de la agenda en un rango de fechas
  - `GET /api/reports/occupancy?from=&to=&professionalId=&chairId=`
  - Porcentaje de ocupación por profesional y por sillón; excluye turnos cancelados
  - Exportación sin datos personales de pacientes (RN-GL-05)
  - Tests: cálculo de porcentaje con huecos y bloqueos, exclusión de cancelados, exportación anonimizada
- **Depende de**: C-09
- **Zona**: `backend/src/main/java/ar/edu/turnos/infrastructure/web/reports/`
- **Requiere**: opencode · windows
- **Modo**: sdd
- **Responsable**: m2
- **Ola**: 10
- **Governance**: MEDIO
- **Leer antes**:
  - `knowledge-base/06_funcionalidades.md` §US-015
  - `knowledge-base/05_reglas_de_negocio.md` §Excepciones globales (RN-GL-05)
  - `knowledge-base/04_modelo_de_datos.md` §Entidades (Appointment, ScheduleBlock)

---

## Resumen

| Fase | Changes | Núcleo |
|---|---|---|
| 0 — Cimientos | C-01, C-02 | Scaffolding y modelos base |
| 1 — Acceso | C-03 | JWT + RBAC |
| 2 — Configuración | C-04 a C-07 | Profesionales, sillones, prestaciones, horarios, bloqueos, pacientes |
| 3 — Agenda y turnos | C-08 a C-11 | **C-09 es el change de la entrega** |
| 4 — Canal público | C-12 a C-14 | Disponibilidad, reserva y autogestión |
| 5 — Notificaciones | C-15, C-16 | Puerto de mensajería y recordatorios |
| 6 — Historia clínica | C-17 | Ficha y odontograma |
| 7 — Cobros | C-18 | Seña manual |
| 8 — Interfaz de staff | C-19 a C-23 | Shell, agenda, turnos, ficha, admin |
| 9 — Canal público UI | C-24 | Reserva mobile-first |
| 10 — Reportes | C-25 | Ocupación |

**Total: 25 changes en 11 fases.**

**Primer item elegible:** `C-01` (`foundation-setup`).
**Bloqueante conocido:** sin JDK 17+ instalado, `C-01` no puede completarse (ver `knowledge-base/10_preguntas_abiertas.md §IN-04`).
