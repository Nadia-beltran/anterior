# Proposal

## Why

El shell (C-08) ya provee router, guard, cliente HTTP y formateadores, pero la aplicación sigue sin ninguna vista de negocio. Recepción necesita ver y operar la agenda del día/semana: crear, reprogramar y cancelar turnos. Sin esta interfaz, el backend de agenda (C-04/C-05/C-06) no es usable por el staff.

## What Changes

- Nueva feature `frontend/src/features/agenda/` y `frontend/src/features/appointments/` con vistas diaria y semanal.
- Componentes de agenda: agrupación por profesional, badges de estado, huecos libres con duración.
- Filtros por profesional y sillón, navegación de fechas (día/semana).
- Formulario de creación de turno con duración derivada de la prestación (no editable), selección sobre disponibilidad real y manejo explícito de `409` con motivo y alternativas.
- Diálogos de reprogramación y cancelación con motivo; mensajes de error de negocio en texto.
- Cancelados ocultos por defecto con filtro para mostrarlos.
- Responsive 390/1440 px, tap targets ≥ 44 px.
- Nota de alcance: ficha clínica y seña están fuera del MVP consolidado; los accesos se muestran deshabilitados o se omiten, sin inventar endpoints.

## Capabilities

### New Capabilities

- `staff-agenda`: interfaz de agenda de recepción (vistas diaria/semanal, filtros, CRUD de turnos, manejo de conflictos).

### Modified Capabilities

(none)

## Impact

- Código afectado: `frontend/src/features/agenda/`, `frontend/src/features/appointments/` y registro mínimo de rutas en el router compartido.
- Endpoints consumidos (existentes): `GET /api/agenda`, `GET /api/appointments`, `POST /api/appointments`, `POST /api/appointments/{id}/cancel`, `POST /api/appointments/{id}/reschedule`, `GET /api/appointments/availability`, `GET /api/auth/me`.
- No existen endpoints de catálogo (profesionales/sillones/servicios/pacientes) aún; la UI muestra IDs y deja placeholders para cuando existan (C-10). No se inventan endpoints.
- Reutiliza `shared/` de C-08 (http, session, formatters, layout, states).