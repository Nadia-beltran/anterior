# Proposal

## Why

C-07 ya define el canal público (catálogo, disponibilidad, reserva y autogestión por código), pero el paciente todavía no tiene una interfaz para usarlo: hoy el frontend es un placeholder. C-04 ya está implementado en `main` y su contrato real es `AvailabilityResponse { timezone, slots[{ startAt, endAt, startLocal, endLocal }] }`; C-07 lo reutiliza, también en `alternatives` del `409`. Sin esta pantalla no se puede cumplir la métrica de reserva pública del MVP (≤ 60 s en mobile, `knowledge-base/01_vision_y_objetivos.md`) ni la historia US-008/US-009.

## What Changes

- Nueva experiencia pública por slug del consultorio, sin login ni instalación, con los pasos: prestación → profesional → horario → datos → confirmación.
- Consumo **exclusivo** del contrato de C-07, sin inventar rutas: `GET /api/public/clinics/{slug}`, `GET /api/public/services`, `GET /api/public/professionals`, `GET /api/public/availability?serviceId=&professionalId=&from=&to=`, `POST /api/public/appointments`, `GET /api/public/appointments/{managementCode}`, `POST /api/public/appointments/{managementCode}/cancel` y `POST /api/public/appointments/{managementCode}/reschedule`.
- El paciente no elige sillón: la reserva no envía `chairId`, porque el servidor lo asigna según C-07.
- Los horarios salen de `GET /api/public/availability`, cuya respuesta es `{ timezone, slots[{ startAt, endAt, startLocal, endLocal }] }`: la UI muestra `startLocal`/`endLocal` (o formatea en `timezone`) y no trata la respuesta como una lista plana. Si al confirmar hay `409`, se muestran hasta 3 `alternatives` con esa misma forma de slot; si `alternatives` está vacía, se ofrece volver a elegir horario.
- Validación en línea de nombre, DNI y al menos un contacto (teléfono o email), con mensajes textuales y accesibles.
- Pantalla de confirmación con el código de gestión, aviso de que se muestra una sola vez y de que **no se envía email** en el MVP; desde ahí se puede consultar, cancelar o reprogramar con ese código.
- Errores `422` y `429` comunicados en texto claro (no solo color), usando el `ProblemDetail` de C-07; en `429` se respeta `Retry-After`.
- Mobile-first a 390 px sin scroll horizontal, con `design-system/tokens.css` y la microcopy de `design-system/brand.md` adaptada a "sin email".
- Tests de Vitest que cubren flujo completo en mobile, conflicto de horario, cancelación con código y ausencia de datos de terceros, además de caso feliz, error de negocio y borde. Datos de ejemplo siempre ficticios.

**Fuera de alcance:** backend, reglas de agenda, envío de emails, pasarela de pago, UI de staff, edición de `frontend/src/shared/` y mockups gráficos (skip explícito del usuario para este change; la política `system-and-mockups` no cambia).

**Dependencias explícitas:** la implementación depende de C-07 (contrato HTTP) y C-08 (cliente HTTP y formateadores en `frontend/src/shared/`). Si alguna de las dos no está disponible al iniciar Apply, se detiene el trabajo y se reporta; no se reimplementan sus responsabilidades.

## Capabilities

### New Capabilities

- `public-booking`: experiencia del paciente sin cuenta para reservar por slug, gestionar el turno con código y entender errores y alternativas del canal público.

### Modified Capabilities

- (ninguna): `core-models` y `health-check` conservan sus requisitos. El contrato backend pertenece a C-07 y no se modifica desde este change.

## Impact

- Código nuevo únicamente en `frontend/src/features/public-booking/` (responsable m2). El cliente HTTP y los formateadores de C-08 en `frontend/src/shared/` son precondición y **no se editan**.
- Consume los ocho endpoints públicos de C-07 listados arriba; no agrega, renombra ni corrige ninguno. La ruta inconsistente `GET /api/public/clinics/{slug}/availability` de `knowledge-base/02_descripcion_general.md` queda fuera: C-07 fija la ruta canónica.
- Estilos: `design-system/tokens.css` (revisión 2, aprobada) y microcopy de `design-system/brand.md`; sin colores literales ni `any` en TypeScript.
- Sin cambios visuales en el design system ni mockups: las pantallas se describen en `design.md` por decisión explícita del usuario (2026-11-25).
- Bloqueado por C-07 y C-08; es el último change del roadmap (ola 7).
