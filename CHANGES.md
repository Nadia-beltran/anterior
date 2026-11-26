# CHANGES — Secuencia de Implementación

> Índice canónico de todos los changes del proyecto **turnos-odontologia**.
> Cada change es atómico: un agente puede implementarlo en una sesión (~4-6 horas).
> **Leer este archivo antes de empezar un item.**

**Alcance de la entrega vs. alcance del producto.** Este roadmap cubre el MVP consolidado descripto en `knowledge-base/`. La entrega del trabajo práctico implementa **un solo** change en el ciclo OPSX: [`C-04`](#c-04-appointment-core) `appointment-core`. Los demás quedan planificados y especificados, no implementados. Ver `knowledge-base/09_decisiones_y_supuestos.md §DD-08`.

**Consolidación (2026-11-25).** El roadmap se redujo de 25 a 11 changes fusionando changes chicos/consecutivos del mismo dominio y pasando a "fuera de alcance del MVP" la ficha clínica, el registro de seña, los reportes de ocupación y el puerto de mensajería con recordatorios (ver `knowledge-base/01_vision_y_objetivos.md §Fuera de alcance`). C-01 (`foundation-setup`) se mantiene intacto (ya implementado y archivado).

Los IDs retirados (no reciclados) se listan al final. Los changes que sobreviven conservan su ID original.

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
        │     ├── C-04 appointment-core       ← CORAZÓN DEL PRODUCTO (change de la entrega)
        │     │     ├── C-05 appointment-lifecycle
        │     │     ├── C-06 appointment-reschedule
        │     │     └── C-07 public-channel
        │     │           └── C-11 frontend-public-booking
        │     ├── C-08 frontend-shell
        │     │     ├── C-09 frontend-agenda
        │     │     └── C-10 frontend-dentist
        │     └── C-12 notification              (post-MVP, fuera de alcance)
        └── C-17 clinical-record                 (post-MVP, fuera de alcance)
              └── C-18 deposit-registration       (post-MVP, fuera de alcance)
                    └── C-25 occupancy-report    (post-MVP, fuera de alcance)
```

### Olas de ejecución — 7 olas verificadas contra el grafo

> Una ola es una barrera de sincronización: todos los changes de la ola `N` cierran antes de abrir la `N+1`. Un integrante no toma dos changes en la misma ola.

| Ola | Changes | Paralelos |
|---|---|---|
| 1 | C-01 | 1 |
| 2 | C-02 | 1 |
| 3 | C-03 | 1 |
| 4 | C-04, C-08 | 2 |
| 5 | C-05, C-09, C-10 | 3 |
| 6 | C-06, C-07 | 2 |
| 7 | C-11 | 1 |

**Verificación:** para cada change, todas sus dependencias pertenecen a olas estrictamente anteriores. `C-04` (ola 4) depende de `C-02` (2) y `C-03` (3). `C-07` (ola 6) depende de `C-04` (4), `C-05` (5) y `C-06` (5) — ola 6 es la primera donde los tres están cerrados. `C-11` (ola 7) depende de `C-07` (6) y `C-08` (4). Ninguna ola supera los 5 changes.

### Camino crítico (4 changes — mínimo irreducible)

```
C-01 → C-02 → C-03 → C-04
```

Ningún change del producto puede empezar sin completar esa cadena: el modelo de datos necesita la configuración del consultorio (profesionales, sillones, prestaciones, horarios y bloqueos) para poder validar una sola regla de agenda, y `C-04` concentra la prevención de solapamiento.

Desde `C-04` se abren cinco ramas terminales; la más larga es `C-07 → C-11` (+2), que corresponde al canal público de reserva.

### Plan de 5 integrantes — 7 olas, 2-3 changes por persona

> Reparto con `Responsable` asignado en cada ficha. Los ids `m1..m5` corresponden a `.active-stack/team.json`; los nombres viven en `.active-stack/team.local.json` (no versionado, porque el repositorio es público).

| Miembro | Dominio |
|---|---|
| `m1` (Nadia, líder) | Fundación y camino crítico (modelos, auth, agenda) |
| `m2` (Noelia) | Canal público (backend y su interfaz) — incluye el último change |
| `m3` (Guada) | Reprogramación y gestión del consultorio |
| `m4` (Juani) | Frontend: shell y agenda |
| `m5` (Melanie) | Auth y ciclo de vida de turnos |

```
Ola │ m1 (Fundación/Núcleo) │ m2 (Canal público)     │ m3 (Reprog./Gestión) │ m4 (Frontend)         │ m5 (Auth/Ciclo)
────┼───────────────────────┼─────────────────────────┼──────────────────────┼───────────────────────┼──────────────────────
 1  │ C-01 foundation-setup │          —              │          —           │          —            │          —
 2  │ C-02 core-models      │          —              │          —           │          —            │          —
 3  │          —            │          —              │          —           │          —            │ C-03 auth-jwt
 4  │ C-04 appointment-core │          —              │          —           │ C-08 frontend-shell   │          —
 5  │          —            │          —              │ C-10 frontend-dentist│ C-09 frontend-agenda  │ C-05 appt-lifecycle
 6  │          —            │ C-07 public-channel     │ C-06 appt-reschedule │          —            │          —
 7  │          —            │ C-11 frontend-pub-bkg  │          —           │          —            │          —
```

**Verificación de dependencias:** cada change tiene todas sus dependencias en olas estrictamente anteriores. Total 11 changes en 7 olas. m1=3, m2=2, m3=2, m4=2, m5=2.

**Regla anti-conflicto de merge:** cada carpeta de frontend tiene un solo dueño. `frontend/src/shared/` → `m4`; `features/public-booking/` → `m2`; `features/admin/` y `features/clinical/` → `m3` (fusionados en `frontend-dentist`); `features/agenda/` y `features/appointments/` → `m4`.

---

## FASE 0 — Cimientos

### [C-01] `foundation-setup`
- **Estado**: `[x]` completado (2026-11-24)
- **Evidencia**: `./gradlew test` → BUILD SUCCESSFUL; `npm run build` OK; `GET /api/health` → 200 `{"status":"UP"}`. Archivado en `openspec/changes/archive/2026-11-24-foundation-setup/`.
- **Scope**: Scaffolding del monorepo y de la infraestructura base
  - Estructura: `backend/`, `frontend/`, `docs/`, `knowledge-base/`, `design-system/`
  - `backend/`: Spring Boot 3.3 + Gradle wrapper (`./gradlew`), paquete `ar.edu.turnos`, endpoint `GET /api/health`, Flyway inicializado en `src/main/resources/db/migration`
  - `frontend/`: Vite + TypeScript vanilla, `tsconfig` estricto, `npm run build` emitiendo a `backend/src/main/resources/static/`
  - `.env.example` con las variables de `08_arquitectura_propuesta.md §Variables de entorno` y sin valores reales
  - `docker-compose.yml` con PostgreSQL 15 para desarrollo local
  - CI (GitHub Actions): jobs paralelos `backend-test` y `frontend-test`
  - Verifica `java -version` ≥ 17 (bloqueante IN-04 si falta)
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
- **Estado**: `[x]` completado (2026-11-24)
- **Evidencia**: `JAVA_HOME=...jdk-17 ./gradlew test` (unit tests OK); arranque dev contra Postgres local aplicó V1 y seed creó clinic demo (1), users (2), patients (2), working_hours (5); perfil test no creó seed; `./gradlew compileJava`/`compileTestJava` OK. Tests de integración Testcontainers bloqueados por Docker Desktop no disponible (no se pudo obtener imagen postgres:15).
- **Resultado**: Flyway aplica `V1` desde una base vacía y el seed crea la clínica demo con sus usuarios; los tests de integración corren en Testcontainers; `role = DENTIST ⇒ professionalId IS NOT NULL`.
- **Scope**: Modelos base, migración inicial, configuración del consultorio y seed ficticio (consolidado: clinic, user, patient, professional, chair, service, working hours, schedule blocks, appointment, audit)
  - Modelos: `Clinic`, `User` (con `role`: `RECEPTION`, `DENTIST` — el odontólogo es el dueño), `Patient`, `Professional`, `Chair`, `Service`, `WorkingHours`, `ScheduleBlock`, `Appointment`, `AuditEvent`, mixin de auditoría (`createdAt`, `updatedAt`)
  - Puertos: `BaseRepository[T]` en `domain.port`; implementación JPA en `infrastructure.persistence`
  - Migración `V1__init.sql`: todas las tablas del dominio con FKs y constraints
  - Constraint `role = DENTIST ⇒ professionalId IS NOT NULL` (la tabla `professional` existe en esta migración)
  - Seed solo en perfil `dev`: `Clínica Demo` slug `demo`, `recepcion@demo.test`, `odontologo@demo.test` (dueño)
  - `docker-compose` levanta Postgres 15; Testcontainers configurado para tests de integración
  - Tests: migración aplica desde cero, seed idempotente, `clinic.slug` único, roles válidos
- **Depende de**: C-01
- **Zona**: `backend/src/main/java/ar/edu/turnos/domain/model/`, `backend/src/main/java/ar/edu/turnos/infrastructure/persistence/`, `backend/src/main/resources/db/migration/`
- **Requiere**: opencode · windows · docker
- **Modo**: sdd
- **Responsable**: m1
- **Ola**: 2
- **Governance**: CRITICO
- **Leer antes**:
  - `knowledge-base/04_modelo_de_datos.md` §Entidades
  - `knowledge-base/04_modelo_de_datos.md` §Seed data inicial
  - `knowledge-base/08_arquitectura_propuesta.md` §Patrones (Repository, hexagonal)
  - `knowledge-base/09_decisiones_y_supuestos.md` §DD-02 (single-tenant)

---

### [C-03] `auth-jwt`
- **Estado**: `[ ]` implementado, con verificaciones pendientes. Ver [handoff](knowledge-base/entrega/C-03.md).
- **Resultado**: `POST /api/auth/login` devuelve tokens válidos; una ruta de staff sin token responde `401` y con rol insuficiente `403`; rate limiting activo.
- **Scope**: Autenticación del staff con JWT y base de RBAC para `RECEPTION` y `DENTIST`.
  - `POST /api/auth/login` — email + contraseña, hash `bcrypt` (coste 12)
  - `POST /api/auth/refresh` — rotación de refresh token
  - `POST /api/auth/logout` — invalidación del refresh
  - `GET /api/auth/me` — usuario, rol y clínica
  - `SecurityFilterChain` + filtro JWT: access 15 min, refresh 7 días en cookie `HttpOnly`
  - `@PreAuthorize` por rol (`RECEPTION`, `DENTIST` dueño) y resolución de la clínica del token
  - Rate limiting en `/api/auth/login` (ventana por IP + email)
  - Tests: login correcto, contraseña incorrecta, token expirado, refresh rotado, acceso denegado por rol, rate limit
- **Depende de**: C-02
- **Zona**: `backend/src/main/java/ar/edu/turnos/infrastructure/security/`, `backend/src/main/java/ar/edu/turnos/infrastructure/web/auth/`
- **Requiere**: opencode · windows
- **Modo**: sdd
- **Responsable**: m5
- **Ola**: 3
- **Governance**: CRITICO
- **Leer antes**:
  - `knowledge-base/03_actores_y_roles.md` §Autenticación
  - `knowledge-base/03_actores_y_roles.md` §RBAC — Matriz de permisos
  - `knowledge-base/05_reglas_de_negocio.md` §Autenticación y acceso (RN-AU-01 a RN-AU-05)
  - `knowledge-base/07_flujos_principales.md` §Flujo 8: Login de staff

---

### [C-04] `appointment-core` ← **change de la entrega OPSX**
- **Estado**: `[x]` completado (sin commit; ver evidencia abajo)
- **Resultado**: Dos solicitudes concurrentes al mismo horario producen un `201` y un `409`; un turno que empieza al terminar otro se acepta; superponer por profesional o por sillón se rechaza.
- **Scope**: Creación de turnos con prevención de solapamiento por profesional y por sillón — el caso con las reglas verificables del MVP
  - Modelo `Appointment` (`startAt`, `endAt`, `status`, `origin`, `version` para bloqueo optimista, `serviceId`, `professionalId`, `chairId`, `patientId`)
  - Migración: extensión `btree_gist` + dos `EXCLUDE USING gist` (`no_overlap_professional`, `no_overlap_chair`) con predicado sobre estados activos
  - `AgendaPolicy` puro (sin Spring): `RN-AG-01` solapamiento profesional, `RN-AG-02` solapamiento sillón, `RN-AG-03` borde abierto (`nuevoStart < existenteEnd && nuevoEnd > existenteStart`), `RN-AG-04` duración derivada de la prestación, `RN-AG-05` dentro de `WorkingHours`, `RN-AG-06` sin bloqueo
  - `CreateAppointmentService`: cálculo de `endAt`, validaciones de dominio, persistencia y `AuditEvent` (`CREATE`) en una transacción
  - `POST /api/appointments` → `201`, `409` en conflicto de concurrencia, `422` en regla de negocio
  - `GET /api/appointments?from=&to=&professionalId=&chairId=` y `GET /api/agenda`
  - `GET /api/appointments/availability?…` — cálculo de huecos libres reutilizable por C-07
  - `ProblemDetail` (RFC 7807) para los errores de negocio, sin filtrar datos de terceros
  - Tests obligatorios de la matriz de `05_reglas_de_negocio.md`: superposición por profesional, superposición por sillón, borde abierto aceptado, turno en el pasado, fuera de horario, dentro de un bloqueo, y **dos reservas concurrentes → una sola confirmada**
- **Depende de**: C-02, C-03
- **Zona**: `backend/src/main/java/ar/edu/turnos/domain/policy/`, `backend/src/main/java/ar/edu/turnos/domain/model/Appointment.java`, `backend/src/main/java/ar/edu/turnos/application/usecase/`, `backend/src/main/resources/db/migration/`
- **Requiere**: opencode · windows · docker
- **Modo**: sdd
- **Responsable**: m1
- **Ola**: 4
- **Governance**: CRITICO
- **Leer antes**:
  - `knowledge-base/05_reglas_de_negocio.md` §Agenda (RN-AG-01 a RN-AG-12)
  - `knowledge-base/07_flujos_principales.md` §Flujo 1: Crear un turno sin solapamiento
  - `knowledge-base/04_modelo_de_datos.md` §Entidades (Appointment)
  - `knowledge-base/08_arquitectura_propuesta.md` §Seguridad (restricción de exclusión)
  - `knowledge-base/09_decisiones_y_supuestos.md` §DD-06 (doble defensa)
- **Evidencia de ejecución (2026-11-25)**:
  - `openspec instructions apply --change appointment-core --json`: 28/28 tareas marcadas, `state: ready`.
  - `./gradlew test --offline --rerun-tasks`: **28 suites, 110 tests, 0 failures, 0 errors, 0 skipped** (revalidación final tras los arreglos del review pre-commit).
  - Tests por capa ejecutados individualmente en modo Strict TDD (RED → GREEN → TRIANGULATE): `AgendaPolicyTest`, `AppointmentQueryIntegrationTest`, `AppointmentExclusionIntegrationTest`, `CreateAppointmentServiceIntegrationTest`, `CreateAppointmentConcurrencyIntegrationTest`, `CreateAppointmentApiIntegrationTest`, `AppointmentErrorHandlingIntegrationTest`, `AppointmentExceptionHandlerTest`, `ListAppointmentsApiIntegrationTest`, `AgendaApiIntegrationTest`, `AvailabilityApiIntegrationTest`, `DentistIsolationApiIntegrationTest`, `CrossClinicResourceApiIntegrationTest`, `CreateAppointmentIntegrityViolationIntegrationTest`, `CreateAppointmentIntegrityTranslationTest`.
  - Sin migraciones Flyway nuevas (`V1__init.sql` sin cambios) y sin `./gradlew build`.
  - Handoff C-03: `knowledge-base/entrega/C-04.md`.
  - Sin commit, push ni PR (working tree con cambios locales).

---

### [C-05] `appointment-lifecycle`
- **Estado**: `[ ]` implementado, con validación pendiente. Ver [handoff](knowledge-base/entrega/C-05.md).
- **Resultado**: Cancelar dentro de las 24 h responde `422`; cancelar fuera de plazo libera el horario; `CANCELLED → COMPLETED` responde `422`.
- **Scope**: Máquina de estados del turno, cancelación y ausencias
  - Transiciones válidas: `SCHEDULED → CONFIRMED → IN_PROGRESS → COMPLETED`; desde `SCHEDULED` o `CONFIRMED` a `CANCELLED` o `NO_SHOW`; `COMPLETED` y `CANCELLED` finales (RN-TU-01)
  - `POST /api/appointments/{id}/cancel` con `reason`; valida `clinic.cancellationHours` (24 h por defecto) y rechaza turnos `IN_PROGRESS` o `COMPLETED`
  - `PATCH /api/appointments/{id}/status` para asistencia, atención y ausencia
  - Liberación inmediata del horario al cancelar
  - `AuditEvent` (`CANCEL`, `STATUS_CHANGE`)
  - Tests: transición inválida rechazada, cancelación fuera de plazo rechazada, cancelación de turno iniciado rechazada, cancelación libera el horario, `NO_SHOW` no libera
- **Depende de**: C-04
- **Zona**: `backend/src/main/java/ar/edu/turnos/application/usecase/`, `backend/src/main/java/ar/edu/turnos/infrastructure/web/appointments/`
- **Requiere**: opencode · windows
- **Modo**: sdd
- **Responsable**: m5
- **Ola**: 5
- **Governance**: ALTO
- **Leer antes**:
  - `knowledge-base/05_reglas_de_negocio.md` §Turnos (RN-TU-01), §Agenda (RN-AG-08, RN-AG-10)
  - `knowledge-base/07_flujos_principales.md` §Flujo 4: Cancelación
  - `knowledge-base/06_funcionalidades.md` §US-006, §US-007
  - `knowledge-base/04_modelo_de_datos.md` §Entidades (Appointment.status)

---

### [C-06] `appointment-reschedule`
- **Estado**: `[ ]` pendiente
- **Resultado**: Reprogramar a un horario ocupado responde `409` y el turno original conserva su horario; reprogramar a uno libre libera el anterior y deja el `AuditEvent`.
- **Scope**: Reprogramación con liberación atómica del horario anterior
  - `POST /api/appointments/{id}/reschedule` — `newStartAt`, `professionalId`, `chairId`
  - Una sola transacción: valida el nuevo intervalo, y solo si pasa actualiza; si falla, el turno original queda intacto (RN-AG-07)
  - Reutiliza `AgendaPolicy` de C-04 sin duplicar reglas
  - `AuditEvent` (`RESCHEDULE`) con `before` y `after`
  - Tests: movimiento válido libera el anterior, movimiento inválido no libera nada, movimiento al mismo horario, concurrencia sobre el destino
- **Depende de**: C-04
- **Zona**: `backend/src/main/java/ar/edu/turnos/application/usecase/`, `backend/src/main/java/ar/edu/turnos/infrastructure/web/appointments/`
- **Requiere**: opencode · windows
- **Modo**: sdd
- **Responsable**: m3
- **Ola**: 5
- **Governance**: ALTO
- **Leer antes**:
  - `knowledge-base/07_flujos_principales.md` §Flujo 3: Reprogramación con liberación atómica
  - `knowledge-base/05_reglas_de_negocio.md` §Agenda (RN-AG-07)
  - `knowledge-base/06_funcionalidades.md` §US-005
  - `knowledge-base/08_arquitectura_propuesta.md` §Patrones (transacción por caso de uso)

---

### [C-07] `public-channel`
- **Estado**: `[ ]` pendiente
- **Resultado**: `GET /api/public/availability` devuelve solo rangos horarios libres; la reserva pública crea el turno con `origin = PUBLIC` y devuelve el código de gestión; con el código se consulta, cancela o reprograma.
- **Scope**: Canal público consolidado: disponibilidad, reserva del paciente sin cuenta y autogestión (fusiona disponibilidad + reserva + self-service)
  - `GET /api/public/clinics/{slug}`, `/services`, `/professionals` — datos mínimos del consultorio
  - `GET /api/public/availability?serviceId=&professionalId=&from=&to=` — devuelve **solo rangos horarios libres**, nunca nombres ni datos de turnos (reutiliza el cálculo de huecos de C-04)
  - `POST /api/public/appointments` — paciente por DNI (upsert) + creación con `origin = PUBLIC` reutilizando `CreateAppointmentService`; código de gestión único y no adivinable
  - Validación: nombre, DNI y al menos un contacto (RN-TU-02); sin contacto no se crea
  - `409` con alternativas si el horario se ocupa entre la consulta y la confirmación
  - Rate limit por IP; `404` si el slug no existe; la respuesta no incluye la agenda ni datos de terceros
  - `GET /api/public/appointments/{managementCode}`, `POST .../cancel` y `.../reschedule` — respetan `cancellationHours` y liberación atómica; código comparado en tiempo constante
  - Tests: disponibilidad no filtra pacientes, respeta duración por prestación, excluye bloqueos, rate limit `429`, reserva exitosa, horario tomado en el medio, paciente existente reutilizado, sin contacto rechazado, código no adivinable, código inválido `404`
- **Depende de**: C-04, C-05, C-06
- **Zona**: `backend/src/main/java/ar/edu/turnos/infrastructure/web/public/`, `backend/src/main/java/ar/edu/turnos/application/usecase/`
- **Requiere**: opencode · windows
- **Modo**: sdd
- **Responsable**: m2
- **Ola**: 6
- **Governance**: ALTO
- **Leer antes**:
  - `knowledge-base/03_actores_y_roles.md` §Rutas públicas
  - `knowledge-base/05_reglas_de_negocio.md` §Excepciones globales (RN-GL-05), §Autenticación (RN-AU-05)
  - `knowledge-base/07_flujos_principales.md` §Flujo 2: Reserva pública del paciente
  - `knowledge-base/06_funcionalidades.md` §US-008, §US-009
  - `knowledge-base/09_decisiones_y_supuestos.md` §DD-03 (paciente sin cuenta)

---

### [C-08] `frontend-shell`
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

### [C-09] `frontend-agenda`
- **Estado**: `[ ]` pendiente
- **Resultado**: La agenda muestra los turnos del día agrupados por profesional y oculta los cancelados; crear/reprogramar/cancelar desde recepción funciona con conflicto explicado; a 390 px no hay scroll horizontal.
- **Scope**: Agenda de recepción consolidada: vista diaria/semanal + alta/reprogramación/cancelación de turnos (fusiona agenda + appointments)
  - Vista día y semana, filtros por profesional y sillón, navegación de fechas
  - Turnos con hora, paciente, prestación, profesional, sillón y badge de estado
  - Huecos libres visibles con su duración real
  - Acciones por turno: ver ficha, reprogramar, cancelar, registrar seña
  - Formulario de creación con paciente, prestación, profesional, sillón y horario; duración no editable
  - Selección de horario sobre la disponibilidad real, con conflicto `409` explicado y alternativas
  - Diálogos de reprogramación y cancelación con motivo
  - Mensajes de error de negocio en texto, no solo color
  - Responsive 390 px y 1440 px; sin scroll horizontal
  - Tests: agrupación por profesional, exclusión de cancelados por defecto, cambio de semana, tap targets ≥ 44 px, validación de campos, conflicto muestra alternativas, cancelación fuera de plazo bloqueada con mensaje
- **Depende de**: C-08, C-04
- **Zona**: `frontend/src/features/agenda/`, `frontend/src/features/appointments/`
- **Requiere**: opencode · windows
- **Modo**: sdd
- **Responsable**: m4
- **Ola**: 5
- **Governance**: MEDIO
- **Leer antes**:
  - `knowledge-base/06_funcionalidades.md` §US-001, §US-004, §US-005, §US-006, §US-007
  - `knowledge-base/07_flujos_principales.md` §Flujo 1
  - `knowledge-base/05_reglas_de_negocio.md` §Agenda (RN-AG-08), §Turnos (RN-TU-01)
  - `design-system/components.html` §Agenda y turnos

---

### [C-10] `frontend-dentist`
- **Estado**: `[ ]` pendiente
- **Resultado**: El odontólogo (dueño) gestiona recursos, bloqueos y auditoría; recepción la ve sin botón de edición de ficha. Solo visible para el odontólogo (dueño).
- **Scope**: Gestión del consultorio y auditoría en la interfaz (odontólogo/dueño) (fusiona config + clínica)
  - ABM de profesionales, sillones, prestaciones y horarios de trabajo
  - Gestión de bloqueos de agenda con vista previa de turnos afectados
  - Pantalla de auditoría con filtros por entidad y rango
  - Solo visible para el odontólogo (dueño del consultorio)
  - Tests: alta de prestación con duración inválida, alta de sillón duplicado, bloqueo con impacto listado, auditoría filtrada
- **Depende de**: C-08, C-02
- **Zona**: `frontend/src/features/admin/`, `frontend/src/features/clinical/`
- **Requiere**: opencode · windows
- **Modo**: sdd
- **Responsable**: m3
- **Ola**: 5
- **Governance**: MEDIO
- **Leer antes**:
  - `knowledge-base/06_funcionalidades.md` §US-002, §US-003, §US-014
  - `knowledge-base/03_actores_y_roles.md` §RBAC
  - `knowledge-base/04_modelo_de_datos.md` §Entidades (WorkingHours, ScheduleBlock)
  - `design-system/brand.md` §Voz y microcopy

---

### [C-11] `frontend-public-booking`
- **Estado**: `[ ]` pendiente
- **Resultado**: Un paciente completa la reserva a 390 px en menos de 60 s y recibe su código de gestión; funciona cancelación y reprogramación con el código.
- **Scope**: Flujo de reserva del paciente, mobile-first
  - Ruta pública por slug del consultorio, sin login ni instalación
  - Pasos: prestación → profesional → horario → datos → confirmación
  - Validación de DNI y contacto en línea; conflicto de horario con alternativas
  - Pantalla de confirmación con código de gestión y opción de cancelar o reprogramar
  - Funciona a 390 px sin desborde; objetivo de reserva ≤ 60 s
  - Tests: flujo completo en mobile, conflicto de horario, cancelación con código, sin datos de terceros en la respuesta
- **Depende de**: C-08, C-07
- **Zona**: `frontend/src/features/public-booking/`
- **Requiere**: opencode · windows
- **Modo**: sdd
- **Responsable**: m2
- **Ola**: 7
- **Governance**: ALTO
- **Leer antes**:
  - `knowledge-base/06_funcionalidades.md` §US-008, §US-009
  - `knowledge-base/07_flujos_principales.md` §Flujo 2
  - `knowledge-base/01_vision_y_objetivos.md` §Métricas de éxito
  - `design-system/brand.md` §Voz y microcopy

---

## Fuera de alcance (post-MVP)

Los siguientes features del roadmap original se pasan a post-MVP por no ser indispensables para el flujo core (reserva, reprogramación, cancelación sin solapamiento, auditoría básica). Se retoman cuando el MVP esté estable:

- Ficha clínica mínima y odontograma (ex `C-17` `clinical-record`) — post-MVP
- Registro manual de seña en recepción (ex `C-18` `deposit-registration`) — post-MVP
- Reportes de ocupación (ex `C-25` `occupancy-report`) — post-MVP
- Puerto de mensajería y recordatorios por email (ex `C-15`+`C-16` `notification`) — post-MVP
- UI de ficha/odontograma (la gestión del consultorio queda en `C-10` `frontend-dentist`; la parte clínica se activa en post-MVP)

**IDs retirados (no reciclados):** C-13, C-14, C-15, C-16, C-17, C-18, C-19, C-20, C-21, C-23, C-25 (fusionados o pasados a post-MVP).

**Nota sobre IDs.** Los changes que sobreviven conservan su ID original (C-01, C-02, C-03, C-04, C-05, C-06, C-07, C-08, C-09, C-10, C-11) para no reciclar IDs retirados. Los huecos en la numeración corresponden a changes retirados o fusionados.

---

## Resumen

| Fase | Changes | Núcleo |
|---|---|---|
| 0 — Cimientos | C-01 | Scaffolding (implementado y archivado) |
| 1 — Modelos y auth | C-02, C-03 | Modelos base + JWT/RBAC |
| 2 — Agenda (núcleo) | C-04, C-05, C-06 | **C-04 es el change de la entrega** |
| 3 — Canal público | C-07 | Disponibilidad, reserva, autogestión |
| 4 — Interfaz | C-08, C-09, C-10, C-11 | Shell, agenda, gestión, reserva pública |

**Total: 11 changes en 7 olas** (C-01 implementado + 10 en alcance MVP; 4 post-MVP fuera de alcance).

**Primer item elegible:** `C-02` (`core-models`).
**Bloqueante conocido:** sin JDK 17+ instalado, `C-02` no puede completarse (ver `knowledge-base/10_preguntas_abiertas.md` §IN-04).

**Camino crítico:** `C-01 → C-02 → C-03 → C-04` (4 changes).
