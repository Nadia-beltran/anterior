# Descripción General

## Stack tecnológico

| Capa | Tecnología | Versión mínima | Notas |
|---|---|---|---|
| Lenguaje backend | Java (LTS) | 17 | No instalado en la máquina al momento de la fundación |
| Framework backend | Spring Boot | 3.3 | Web, Validation, Data JPA, Security |
| Build | Gradle (wrapper) | 8.7 | `./gradlew` evita instalar Gradle global |
| Persistencia | Hibernate / JPA | Incluido en Spring Boot | Entidades y repositorios |
| Base de datos | PostgreSQL | 15 | Producción y tests con Testcontainers |
| Migraciones | Flyway | 10 | Versionado del esquema en `db/migration` |
| Frontend | TypeScript | 5.x | Vanilla, sin framework |
| Bundler frontend | Vite | 5.x | Solo para desarrollo y build estático |
| Tests backend | JUnit 5 + Testcontainers | — | Cobertura por escenario de spec |
| Tests frontend | Vitest | 1.x | Lógica de UI y validaciones |
| Empaquetado | JAR ejecutable + estáticos | — | El backend sirve el frontend compilado |

> **Decisión del grupo:** el frontend es TypeScript vanilla; no se usa React/Vue/Angular. El backend es Spring Boot con API REST, Gradle, Hibernate y PostgreSQL.

## Arquitectura general

Arquitectura **hexagonal (puertos y adaptadores)** en el backend, con separación estricta entre dominio y tecnología:

```
┌──────────────────────────────────────────────┐
│  Frontend TypeScript (SPA estática)          │
│  · Agenda de recepción                       │
│  · Reserva pública del paciente              │
│  · Ficha clínica                             │
└───────────────┬──────────────────────────────┘
                │ HTTP/JSON (REST)
┌───────────────▼──────────────────────────────┐
│  Adaptadores de entrada (controllers)        │
├──────────────────────────────────────────────┤
│  Aplicación (casos de uso, transacciones)    │
├──────────────────────────────────────────────┤
│  Dominio (entidades, reglas RN-*, servicios) │
├──────────────────────────────────────────────┤
│  Adaptadores de salida (JPA, email, auditoría)│
└───────────────┬──────────────────────────────┘
                │
     ┌──────────┴──────────┬───────────────┐
     ▼                     ▼               ▼
 PostgreSQL          Email transaccional  Log/Auditoría
```

**Regla de dependencia:** el dominio no conoce Spring, JPA ni HTTP. Las reglas de agenda se prueban en tests unitarios puros.

## Integraciones externas

| Servicio | Propósito | Tipo | Estado MVP |
|---|---|---|---|
| Proveedor de email (SMTP o API) | Recordatorios y confirmaciones | SMTP / REST | Activo |
| WhatsApp Business API | Mensajería al paciente | REST (Meta) | **Puerto con adaptador simulado**; servicio pago, no activo |
| Mercado Pago | Cobro online de seña | REST | Post-MVP |
| AFIP / ARCA | Facturación electrónica | Web service | Post-MVP |
| Obras sociales / prepagas | Liquidaciones | — | Post-MVP |

La mensajería se define como interfaz `NotificationPort` con dos adaptadores: `EmailNotificationAdapter` (activo) y `WhatsAppNotificationAdapter` (simulado, registra en log y no envía).

## API REST (resumen)

| Recurso | Endpoints principales | Acceso |
|---|---|---|
| Autenticación | `POST /api/auth/login`, `POST /api/auth/refresh` | Público |
| Disponibilidad pública | `GET /api/public/clinics/{slug}/availability`, `GET /api/public/services` | Público |
| Reserva pública | `POST /api/public/appointments` | Público, rate-limited |
| Turnos | `GET/POST /api/appointments`, `GET/PUT/DELETE /api/appointments/{id}`, `POST /api/appointments/{id}/reschedule`, `POST /api/appointments/{id}/cancel` | Staff |
| Agenda | `GET /api/agenda?from=&to=&professionalId=&chairId=` | Staff |
| Profesionales | `GET/POST/PUT /api/professionals` | Odontólogo (dueño) |
| Sillones | `GET/POST/PUT /api/chairs` | Odontólogo (dueño) |
| Prestaciones | `GET/POST/PUT /api/services` | Odontólogo (dueño) |
| Pacientes | `GET/POST/PUT /api/patients` | Staff |
| Ficha clínica | `GET/PUT /api/patients/{id}/clinical-record` | Odontólogo |
| Odontograma | `GET/PUT /api/patients/{id}/odontogram` | Odontólogo |
| Señones | `POST /api/appointments/{id}/deposit` | Recepción |
| Bloqueos | `GET/POST/DELETE /api/blocks` | Odontólogo (dueño) |
| Auditoría | `GET /api/audit?entity=&from=&to=` | Odontólogo (dueño) |

**Convenciones:** JSON camelCase, fechas ISO-8601 con zona horaria `America/Argentina/Buenos_Aires`, errores con `application/problem+json` (RFC 7807).
