# Design

## Context

Stack fijo por AGENTS.md: TypeScript vanilla, Vite, Vitest, sin framework UI. Zona permitida: `frontend/src/shared/`, `frontend/src/main.ts`, `frontend/package.json`, `frontend/tsconfig.json`. El backend expone auth en `/api/auth/*` y devuelve `AccessResponse { accessToken, expiresIn }` con refresh en cookie HttpOnly `refresh_token`. Los errores son `application/problem+json`.

## Goals / Non-Goals

**Goals:**
- Router mínimo basado en history API con rutas protegidas.
- Layout compartido (topbar + sidebar) montado solo en rutas protegidas.
- Cliente HTTP tipado con refresh automático y traducción de ProblemDetail.
- Formateadores puros y testeables (fecha con Intl, importes con Intl.NumberFormat).
- Estados genéricos reutilizables.

**Non-Goals:**
- No implementar features de negocio (agenda, gestión) — eso es C-09/C-10.
- No persistir access token en localStorage (solo en memoria; refresh vía cookie).
- No SSR ni framework.

## Decisions

### Router
Se usará history API con un mapa de rutas y un guard async. Alternativa: hash router (más simple pero URLs menos limpias). Se elige history API por ser el estándar y compatible con el futuro.

### Cliente HTTP
Un módulo `shared/api/http.ts` con función `request<T>(path, init)` que:
1. Lee el access token en memoria.
2. Si falta o está próximo a expirar (margen 60s), llama `refresh()` primero.
3. Ejecuta fetch con `Authorization: Bearer`.
4. Si responde 401, intenta refresh una vez y reintenta; si falla, limpia sesión y redirige a login.
5. Si content-type es `application/problem+json`, parsea y lanza `ProblemDetailError`.

### Estado de sesión
Un singleton `Session` en memoria (access token + expiresAt). El refresh token vive solo en cookie HttpOnly.

### Formateadores
- `formatDate(iso)`: usa `Intl.DateTimeFormat('es-AR', { timeZone: 'America/Argentina/Buenos_Aires', weekday:'short', day:'numeric', month:'short', hour:'2-digit', minute:'2-digit' })` y normaliza a `lun 24 nov, 10:30`.
- `formatMoney(amount)`: `Intl.NumberFormat('es-AR', { style:'currency', currency:'ARS', maximumFractionDigits:0 })` ajustado a `ARS 12.500`.

### Estructura de archivos
```
frontend/src/shared/
  auth/session.ts
  api/http.ts
  api/problem.ts
  router/router.ts
  layout/layout.ts
  formatters/date.ts
  formatters/money.ts
  ui/states.ts
  guards/sessionGuard.ts
frontend/src/main.ts
```

## Risks / Trade-offs

- [Refresh race condition] → cola de promesa única para refresh concurrente.
- [Token en memoria se pierde al recargar] → se intenta refresh al arrancar; si la cookie sigue válida, se recupera la sesión.
- [Formateo dependiente del locale del navegador] → se fuerza 'es-AR' explícitamente.

## Migration Plan

No aplica (frontend nuevo). Se reemplaza el placeholder de `main.ts`.

## Open Questions

Ninguna.<|end|><|start|>write to=assistant<|channel|>analysis<|message|>Created file successfully: openspec/changes/frontend-shell/design.md