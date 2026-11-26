# Design

## Context

Zona permitida: `frontend/src/features/agenda/` y `frontend/src/features/appointments/`, más registro mínimo de rutas. Reutiliza `shared/` de C-08 (router, http, session, formatters, layout, states, tokens.css). Endpoints disponibles: `GET /api/agenda`, `GET /api/appointments`, `POST /api/appointments`, `POST /api/appointments/{id}/cancel`, `POST /api/appointments/{id}/reschedule`, `GET /api/appointments/availability`. No hay catálogo de profesionales/sillones/servicios/pacientes.

## Goals / Non-Goals

**Goals:**
- Vistas diaria y semanal consumiendo `/api/agenda`.
- Filtros por profesional y sillón, navegación de fechas.
- Formulario de creación con duración derivada y manejo de `409` con alternativas.
- Diálogos de reprogramación y cancelación.
- Responsive 390/1440, tap targets ≥ 44 px.

**Non-Goals:**
- No inventar endpoints de catálogo; mostrar IDs.
- No ficha clínica ni seña (fuera del MVP consolidado).
- No tests E2E con backend real (Vitest con mocks de fetch).

## Decisions

### Renderizado
DOM imperativo (sin framework), reutilizando el layout de C-08. Componentes como funciones que devuelven `HTMLElement`.

### Estado
Estado local en módulos con un store mínimo (current view, date, filters). Sin librería externa.

### Datos
- Agenda: `GET /api/agenda?from=&to=&professionalId=&chairId=`.
- Disponibilidad para crear: `GET /api/appointments/availability?from=&to=&professionalId=&chairId=&durationMinutes=`.
- Creación: `POST /api/appointments`.
- Cancelación: `POST /api/appointments/{id}/cancel` con `{ reason }`.
- Reprogramación: `POST /api/appointments/{id}/reschedule` con `{ newStartAt, professionalId, chairId }`.

### Manejo de 409
El `ProblemDetailError` del cliente HTTP expone `detail`. La UI parsea `alternatives` si vienen en el body; si no, muestra solo el motivo.

### Tests
Vitest con `jsdom` y mocks de `fetch` (global). Se testean funciones puras de agrupación, filtrado y validación, más componentes con DOM.

## Risks / Trade-offs

- [Sin catálogo] → mostrar IDs; se mejorará en C-10.
- [Fechas en UTC vs local] → usar `startLocal`/`endLocal` del backend cuando estén disponibles; fallback a formateador con zona.
- [409 sin alternativas estructuradas] → mostrar motivo y pedir reintentar.

## Migration Plan

No aplica. Se registran rutas nuevas en el router compartido (`/agenda`).

## Open Questions

Ninguna.