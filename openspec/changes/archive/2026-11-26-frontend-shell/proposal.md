# Proposal

## Why

Hoy el frontend solo es un placeholder (`frontend/src/main.ts` imprime "Turnos Odontología — scaffolding"). Sin shell, los changes posteriores (C-09 agenda, C-10 gestión del consultorio) no tienen dónde montar vistas ni cómo autenticar al staff. Necesitamos un esqueleto mínimo que monte el layout, proteja las rutas y centralice el cliente HTTP con refresh de token, además de los formateadores compartidos que toda la UI va a usar.

## What Changes

- Nuevo router mínimo sin framework (hash o history) con rutas protegidas y redirección a login sin sesión.
- Layout compartido: topbar con nombre de marca y sidebar de navegación.
- Cliente HTTP tipado que agrega el access token, refresca automáticamente antes de expirar y traduce `application/problem+json` (RFC 7807) a un error tipado.
- Formateadores de fecha (`lun 24 nov, 10:30`, zona `America/Argentina/Buenos_Aires`) e importes (`ARS 12.500`).
- Estados genéricos de carga, vacío y error reutilizables.
- Guard de sesión basado en presencia de access token (y validación vía `GET /api/auth/me`).
- Importación de `design-system/tokens.css` y uso de `brand.js` para el nombre de marca; sin valores de color literales.

## Capabilities

### New Capabilities

- `staff-shell`: esqueleto de la aplicación de staff (router, layout, guard de sesión, cliente HTTP tipado con refresh y manejo de ProblemDetail, formateadores y estados genéricos).

### Modified Capabilities

(none)

## Impact

- Código afectado: `frontend/src/shared/` (nuevo), `frontend/src/main.ts` (reescrito), `frontend/package.json` y `frontend/tsconfig.json` (ajustes mínimos).
- Dependencias: C-03 (auth-jwt) ya expone `POST /api/auth/login`, `/refresh`, `/logout`, `GET /api/auth/me`.
- No se tocan carpetas de features de otros integrantes (`features/*`).
- Tests en Vitest: guard redirige sin sesión, refresco automático de token, formateadores con zona `America/Argentina/Buenos_Aires`.