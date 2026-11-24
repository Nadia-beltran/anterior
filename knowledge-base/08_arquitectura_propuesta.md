# Arquitectura Propuesta

## Patrones aplicados

| Patrón | Dónde se usa | Por qué |
|---|---|---|
| Arquitectura hexagonal (puertos y adaptadores) | Backend completo | El dominio de agenda se testea sin Spring ni base de datos |
| Policy objects | `AgendaPolicy`, `CancellationPolicy` | Concentrar reglas RN-AG en clases puras y testeables |
| Transacción por caso de uso | `RescheduleAppointmentService` | Garantiza liberación atómica (RN-AG-07) |
| Bloqueo optimista | `Appointment.version` | Detecta conflictos sin bloquear lecturas |
| Restricción de exclusión PostgreSQL | Tabla `appointment` | Última línea de defensa contra doble reserva (RN-AG-11) |
| Adapter | `EmailNotificationAdapter`, `WhatsAppNotificationAdapter` | Permitir cambiar de canal sin tocar el dominio |
| Repository | Interfaces en `domain.port`, implementación JPA | Aislar persistencia |
| DTO + Mapper | Capa web | No exponer entidades ni datos sensibles |
| Problem Details (RFC 7807) | Manejo de errores | Errores de negocio explícitos (RN-GL-03) |
| Job idempotente | Recordatorios | Un envío por ventana y por turno |
| SPA estática servida por Spring | Frontend | Simplicidad de despliegue en el MVP |

## Estructura de directorios

```
turnos-odontologia/
├── backend/
│   ├── build.gradle
│   ├── settings.gradle
│   ├── gradlew / gradlew.bat
│   └── src/
│       ├── main/
│       │   ├── java/ar/edu/turnos/
│       │   │   ├── domain/
│       │   │   │   ├── model/          # Appointment, Patient, Chair...
│       │   │   │   ├── policy/         # AgendaPolicy, CancellationPolicy
│       │   │   │   ├── event/          # AppointmentCreated, ...
│       │   │   │   └── port/           # AppointmentRepository, NotificationPort
│       │   │   ├── application/
│       │   │   │   ├── usecase/        # CreateAppointmentService, Reschedule...
│       │   │   │   └── dto/
│       │   │   ├── infrastructure/
│       │   │   │   ├── persistence/    # JPA entities, repositories, mappers
│       │   │   │   ├── notification/   # Email + WhatsApp simulado
│       │   │   │   ├── security/       # JWT, filtros, RBAC
│       │   │   │   ├── scheduling/     # job de recordatorios
│       │   │   │   └── web/            # controllers, exception handlers
│       │   │   └── TurnosApplication.java
│       │   └── resources/
│       │       ├── application.yml
│       │       └── db/migration/       # V1__init.sql, V2__agenda_rules.sql
│       └── test/java/ar/edu/turnos/
│           ├── domain/policy/          # tests puros de reglas
│           ├── application/            # tests de casos de uso
│           └── integration/            # Testcontainers + PostgreSQL
├── frontend/
│   ├── package.json
│   ├── tsconfig.json
│   ├── vite.config.ts
│   └── src/
│       ├── features/
│       │   ├── agenda/
│       │   ├── appointments/
│       │   ├── public-booking/
│       │   ├── clinical/
│       │   └── admin/          # gestión del consultorio (odontólogo/dueño)
│       ├── shared/                     # api client, formatters, guards
│       └── main.ts
├── docs/discovery/
├── knowledge-base/
├── openspec/
│   ├── specs/
│   ├── changes/
│   └── archive/
├── AGENTS.md
├── CLAUDE.md
├── CHANGES.md
└── README.md
```

## Seguridad

- **Autenticación:** email + contraseña; hash `bcrypt` (coste 12); JWT de acceso de 15 minutos y refresh de 7 días.
- **Autorización:** RBAC por rol en cada endpoint; verificación de pertenencia a la clínica en cada consulta.
- **Validación de input:** Bean Validation en DTOs + validaciones de dominio; nunca confiar en el cliente.
- **Secretos:** solo por variables de entorno; prohibido versionar `.env`, claves o tokens (RN-GL-02).
- **Transporte:** HTTPS obligatorio en producción; HSTS.
- **CORS:** solo el origen del frontend configurado.
- **Rate limiting:** rutas públicas y login.
- **Datos sensibles:** no se registran datos de pacientes en logs; los mensajes de error no revelan información de terceros.
- **Auditoría:** toda mutación de turno y ficha deja `AuditEvent`.
- **Respaldos:** backup diario de PostgreSQL (operación, no código).

### Restricción de exclusión en base de datos

```sql
CREATE EXTENSION IF NOT EXISTS btree_gist;

ALTER TABLE appointment
  ADD CONSTRAINT no_overlap_professional
  EXCLUDE USING gist (
    professional_id WITH =,
    tstzrange(start_at, end_at) WITH &&
  )
  WHERE (status IN ('SCHEDULED', 'CONFIRMED', 'IN_PROGRESS'));

ALTER TABLE appointment
  ADD CONSTRAINT no_overlap_chair
  EXCLUDE USING gist (
    chair_id WITH =,
    tstzrange(start_at, end_at) WITH &&
  )
  WHERE (status IN ('SCHEDULED', 'CONFIRMED', 'IN_PROGRESS'));
```

Esta restricción convierte RN-AG-01 y RN-AG-02 en invariantes de base de datos: aunque dos procesos pasen la validación en aplicación, la base rechaza el segundo insert.

## Variables de entorno

| Variable | Descripción | Ejemplo | Sensible |
|---|---|---|---|
| `SPRING_PROFILES_ACTIVE` | Perfil activo | `dev` | No |
| `DB_URL` | JDBC de PostgreSQL | `jdbc:postgresql://localhost:5432/turnos` | No |
| `DB_USER` | Usuario de base | `turnos` | No |
| `DB_PASSWORD` | Contraseña de base | `cambiar-en-local` | **Sí** |
| `JWT_SECRET` | Clave de firma JWT | 256 bits aleatorios | **Sí** |
| `JWT_ACCESS_TTL` | Vida del access token | `PT15M` | No |
| `CORS_ORIGIN` | Origen permitido del frontend | `http://localhost:5173` | No |
| `MAIL_HOST` / `MAIL_PORT` | Servidor SMTP | `smtp.local` / `1025` | No |
| `MAIL_USER` / `MAIL_PASSWORD` | Credenciales SMTP | — | **Sí** |
| `NOTIFICATION_CHANNEL` | Canal activo | `email` \| `whatsapp-simulated` | No |
| `PUBLIC_BOOKING_BASE_URL` | URL del enlace público | `http://localhost:8080/reservar/demo` | No |
| `REMINDER_JOB_ENABLED` | Activa el job de recordatorios | `true` | No |

## Despliegue del MVP

1. PostgreSQL accesible por el backend.
2. `./gradlew bootJar` genera el JAR.
3. El build del frontend (`npm run build`) deja los estáticos en `backend/src/main/resources/static/`.
4. Se ejecuta el JAR con las variables de entorno.
5. Flyway aplica las migraciones al arrancar.
6. El seed de datos ficticios corre solo en perfil `dev` (RN-GL-01).
