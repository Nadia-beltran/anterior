# Proposal

## Why

El MVP define la reserva sin cuenta del paciente (US-008, US-009, DD-03), pero hoy el backend solo expone `GET /api/health` y no ofrece disponibilidad, reserva ni autogestión pública. C-07 es el canal que habilita la interfaz móvil de reserva (C-11) y debe apoyarse en las reglas de agenda ya planificadas, sin duplicarlas.

## What Changes

- Nuevas rutas públicas sin autenticación: `GET /api/public/clinics/{slug}`, `GET /api/public/services`, `GET /api/public/professionals` y `GET /api/public/availability?serviceId=&professionalId=&from=&to=`. La disponibilidad devuelve únicamente rangos horarios libres con profesional y sillón activo libre, nunca nombres ni datos de turnos de terceros (RN-GL-05).
- `POST /api/public/appointments`: paciente por DNI sin cuenta, validación de nombre/DNI/contacto (RN-TU-02), reutilización de paciente existente por `(clinicId, dni)` sin sobrescribir sus datos, asignación de sillón en el servidor y creación del turno con `origin = PUBLIC` reutilizando `CreateAppointmentService` de C-04.
- Código de gestión de 10 caracteres alfanuméricos generado con `SecureRandom`, almacenado hasheado, devuelto en la respuesta y comparado en tiempo constante. No se envía email en el MVP (C-12 está fuera de alcance); no se rota al reprogramar.
- Autogestión con ese código: `GET /api/public/appointments/{managementCode}`, `POST .../cancel` y `POST .../reschedule`, reutilizando los casos de uso de C-05 y C-06 (`cancellationHours`, liberación atómica, auditoría). Código inválido responde `404`.
- Migración Flyway `V2` que agrega una columna nullable y única para el hash del código de gestión, aplicable solo a turnos `PUBLIC`, sin backfill de turnos existentes. V1 no se modifica.
- Rate limit por IP en **todas** las rutas públicas, incluidas las de autogestión, con `429` y cabecera `Retry-After`. Implementación en memoria como limitación explícita del MVP.
- Precondición de C-03: su `SecurityFilterChain` debe proveer `permitAll` para `/api/public/**` y mantener protegidas las rutas de staff. C-07 no edita esa cadena ni la zona de seguridad (otro responsable).
- Respuestas con DTOs/records y `ProblemDetail` (RFC 7807): `201` feliz, `409` con hasta 3 próximos horarios libres del mismo profesional y prestación ante un conflicto de horario o sillón, `422` por regla de negocio, `429` por rate limit, `404` por slug/código inexistente y `400` por contrato inválido.
- Tests unitarios y de integración con Testcontainers PostgreSQL que cubren los casos de `CHANGES.md` C-07, incluidos caso feliz, error de negocio y borde.

**Fuera de alcance:** interfaz de reserva (C-11), envío de emails/recordatorios (C-12), pasarela de pago, reimplementación de reglas de agenda, y resolución definitiva de la asignación fija profesional-sillón (Q-03 queda como pregunta abierta; el paciente no envía `chairId`).

**Dependencias explícitas:** la implementación depende de C-03, C-04, C-05 y C-06. No se duplican las reglas de `AgendaPolicy`, cancelación ni reprogramación: el canal público invoca los mismos casos de uso que el canal de staff. C-07 está en la ola 6 y no debe iniciarse antes de que esos changes estén cerrados.

## Capabilities

### New Capabilities

- `public-channel`: disponibilidad pública sin datos de pacientes, reserva con identificación por DNI y código de gestión, y consulta/cancelación/reprogramación autogestionadas por código.

### Modified Capabilities

- (ninguna): `core-models` y `health-check` conservan sus requisitos actuales. La columna nueva del código de gestión es un requisito del canal público, no una modificación de los requisitos de los specs existentes.

## Impact

- Código nuevo en `backend/src/main/java/ar/edu/turnos/infrastructure/web/public/`, `application/usecase/` y `domain/port/`; extensión de puertos de paciente y turno; migración `backend/src/main/resources/db/migration/V2__public_management_code.sql`.
- Seguridad: precondición de C-03 (`permitAll` para `/api/public/**` en su cadena); C-07 no modifica `infrastructure/security/` ni la configuración de seguridad de `build.gradle`.
- Contratos nuevos consumidos por C-11 (`frontend/src/features/public-booking/`). Sin cambios visuales ni gate de mockups en este change.
- Depende de C-03 (auth/rate limit), C-04 (`CreateAppointmentService`, `AgendaPolicy`, cálculo de huecos, mapeo `409/422`), C-05 (cancelación) y C-06 (reprogramación). Bloquea C-11.
- Se documenta en `design.md` la inconsistencia entre la ruta canónica de disponibilidad y `knowledge-base/02_descripcion_general.md`.
