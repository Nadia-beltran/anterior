# Proposal

## Why

El change `C-09` (`frontend-agenda`) está archivado con `tasks.md` al 100% `[x]`, pero la auditoría del spec canónico `staff-agenda` muestra solo 1 de 10 requirements IMPLEMENTADO, 4 PARCIAL y 5 NO IMPLEMENTADO. `frontend/src/features/agenda/agenda.view.ts` tiene 55 líneas: no hay navegación de fechas, vista semanal, huecos libres, formularios de alta/reprogramación/cancelación, filtros ni CSS. Las funciones `groupByProfessional`, `validateCreateForm` y `parseConflict` están testeadas pero la vista nunca las invoca. Consecuencia: recepción no puede operar la agenda y el backend de agenda (C-04/C-05/C-06) sigue sin ser usable.

Este change **completa** C-09 sin borrar ni reemplazar su archive (`openspec/changes/archive/2026-11-26-frontend-agenda/`), que se conserva intacto como registro histórico. Aquí se documenta y subsana esa deuda.

## What Changes

- Construir la agenda completa sobre el contrato ya corregido en PR #15 (`C-08-shell-nav-fix` @ `c76b813`): tipos `AgendaResponse`, estados `loading`/`empty`/`error`, ocultación de `CANCELLED`, horarios `startLocal`, sidebar/login/guard/fallback SPA. Ese código es la base; no se rehace.
- Navegación de rango día/semana mediante `from`/`to`, y filtros por profesional y sillón con los query params que el backend ya acepta.
- Vista semanal, bloques de huecos libres alimentados por `GET /api/appointments/availability` y duración mostrada según el propio turno/slot, sin derivarla de una prestación.
- Alta, reprogramación y cancelación desde la vista, con motivos obligatorios donde el contrato lo exige y errores de negocio en texto.
- Ajustar el spec `staff-agenda` a la realidad del backend: el solapamiento del canal staff llega como `422` con `detail` en texto y el `409` es solo concurrencia (sin `alternatives`); por eso el requirement pasa a "mostrar el motivo y permitir reintento/ajuste manual". No se inventan catálogos de profesionales, sillones, prestaciones ni pacientes, ni endpoints nuevos.
- Estilos con `design-system/tokens.css`, responsive 390 px y 1440 px, tap targets ≥ 44 px y estados comunicados por texto además de color.
- Crear y hacer aprobar los mockups **antes** de cualquier apply; la política vigente es `system-and-mockups`, revisión 2 aprobada.

Cambio de comportamiento de UI (no de API): se retira la promesa de "alternativas del 409" porque el backend nunca las envía en el canal staff.

## Capabilities

### New Capabilities

(none)

### Modified Capabilities

- `staff-agenda`: modificar los requirements de duración, navegación, huecos libres y conflicto para ajustarlos al contrato HTTP existente; agregar comportamientos de filtros, vista semanal, availability, formularios con motivo, estados vacío/error y responsive. No se eliminan requirements no mencionados.

## Impact

- Código: `frontend/src/features/agenda/` (vista, lógica pura, tipos, CSS y tests) y, solo si es necesario, el registro de ruta en `frontend/src/main.ts`. Se reutiliza `frontend/src/shared/` (http, router, layout, session, formatters, states) tal como queda en PR #15.
- Endpoints consumidos, todos existentes: `GET /api/agenda?from=&to=&professionalId=&chairId=`, `GET /api/appointments`, `POST /api/appointments`, `POST /api/appointments/{id}/reschedule`, `POST /api/appointments/{id}/cancel`, `GET /api/appointments/availability?from=&to=&durationMinutes=`.
- Sin cambios de backend, sin migraciones Flyway, sin auth/RBAC, sin ficha clínica, sin seña y sin borrado del archive de C-09.
- Specs: delta en `openspec/changes/C-09b-frontend-agenda-completion/specs/staff-agenda/spec.md` contra `openspec/specs/staff-agenda/spec.md` (idéntico al delta archivado).
- PR #15 ya está mergeado en `main` @ `ac5d3d7`; la rama de este change se actualizó con `git merge --ff-only origin/main` y parte de ese commit. El contrato de PR #15 es la base y no se rehace.

## Criterios de aceptación

1. Dado `{timezone, groups}` de `GET /api/agenda`, la vista agrupa por `professionalId`, muestra `startLocal`/`endLocal`, paciente, sillón, prestación y badge de estado, y oculta `CANCELLED` salvo activación explícita del filtro (test de vista con Vitest + jsdom).
2. Dado un cambio de día o semana, se emite una nueva request con `from`/`to` calculados en `America/Argentina/Buenos_Aires`; el comportamiento se prueba con funciones puras y con la vista.
3. Dados turnos y slots de `availability`, los huecos libres muestran horario local y duración en minutos informada por el turno/slot, sin consultar catálogos inexistentes.
4. Dados formularios válidos, los bodies enviados coinciden con `CreateAppointmentRequest`, `RescheduleAppointmentRequest` y `CancelRequest`; la cancelación exige `reason` y los campos faltantes bloquean el envío con mensaje en texto.
5. Dado un `ProblemDetailError` con status `422` o `409`, la UI muestra `detail` en texto y ofrece reintento/ajuste manual, sin renderizar alternativas inexistentes.
6. Dados los estados de carga, vacío y error de PR #15, se conservan y se prueba su renderizado; a 390 px y 1440 px no hay scroll horizontal y los botones miden ≥ 44 px, verificado contra los mockups aprobados.
7. `npm test` y `npm run build` terminan en verde con evidencia registrada; la ejecución la hace el usuario (esta fase de propose no ejecuta builds ni tests).
