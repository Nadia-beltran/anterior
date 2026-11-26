# Design

## Context

Ver `proposal.md` para la motivación. Estado actual verificado en disco sobre la base `main` @ `ac5d3d7`, que ya incluye PR #15 (`C-08-shell-nav-fix`, commit `c76b813`):

- `frontend/src/features/agenda/agenda.view.ts` solo pide `GET /api/agenda?from=&to=`, agrupa por profesional y muestra horarios `startLocal`/`endLocal` con estados de carga, vacío y error; no hay navegación, filtros, vista semanal, huecos libres ni formularios.
- `frontend/src/features/agenda/agenda.types.ts` ya define `AgendaResponse`, `ProfessionalAgenda` y `AgendaAppointment` según el DTO del backend. `frontend/src/shared/api/http.ts` lanza `ProblemDetailError` con `status`/`title`/`detail` (`parseProblem` descarta campos extra como `code`).
- `frontend/src/shared/layout/layout.ts` ya importa `design-system/tokens.css`, `brand.js` y `layout.css`; no hace falta volver a cargar los tokens.
- Política visual: `.active-orchestrator-state.json` (`visual_design.mode=system-and-mockups`, `revision=2`, `approval=approved`) coincide con `design-system/README.md` (`Mode: system-and-mockups`, `Revision: 2`, `Approval: approved (2026-11-24, by user)`). No se vuelve a preguntar ni se regenera la fundación.

Endpoints reales, confirmados leyendo los controllers y DTOs (no se agrega ninguno):

| Método y ruta | Parámetros / cuerpo | Uso en la vista |
|---|---|---|
| `GET /api/agenda` | `from`, `to`, `professionalId`, `chairId` (opcionales) | Devuelve `{timezone, groups:[{professionalId, appointments}]}`; cada turno trae `id`, `patientId`, `chairId`, `serviceId`, `startAt`, `endAt`, `startLocal`, `endLocal`, `status` |
| `GET /api/appointments` | `from`, `to`, `professionalId`, `chairId` | Lista plana para reprogramación/cancelación y verificación tras escribir |
| `POST /api/appointments` | `{patientId, serviceId, professionalId, chairId, startAt}` | Alta desde recepción |
| `POST /api/appointments/{id}/reschedule` | `{newStartAt, professionalId, chairId}` | Reprogramación |
| `POST /api/appointments/{id}/cancel` | `{reason}` | Cancelación con motivo |
| `GET /api/appointments/availability` | `from`, `to`, `professionalId`, `chairId`, `durationMinutes` (default 30) | Devuelve `{timezone, slots:[{startAt, endAt, startLocal, endLocal}]}` para huecos libres y selección de horario |

No existen `GET` de catálogo de profesionales, sillones, prestaciones ni pacientes. `AgendaResponse` y `AvailabilityResponse` **no** incluyen `durationMinutes`; solo `startAt`/`endAt` y `startLocal`/`endLocal`.

## Goals / Non-Goals

**Goals:**

- Completar los 10 requirements de `staff-agenda` con comportamientos verificables por test, sin rehacer lo que ya aportó PR #15.
- Un único adaptador de datos entre el contrato HTTP y la vista: normaliza estados, horarios y errores.
- Vista día/semana con filtros, huecos libres y operaciones de alta/reprogramación/cancelación sobre los endpoints existentes.
- Mockups revisables y aprobados antes de iniciar apply.

**Non-Goals:**

- Backend nuevo, migraciones Flyway, auth/RBAC, ficha clínica, seña ni catálogos.
- Borrar o reescribir el archive de C-09 ni el código de PR #15.
- Derivar duración desde una prestación o inventar alternativas de horario en el `409`.
- Ejecutar builds, tests, commit, push ni merge en esta fase de propose.

## Decisions

### D1 — Adaptador único de agenda

Se concentra en un módulo nuevo de `features/agenda/` (por ejemplo `agenda.adapter.ts`) la normalización que hoy está dispersa o ausente:

- **Estados:** pasar `status` a mayúsculas, ocultar `CANCELLED` salvo filtro, y derivar de ahí el texto y el `data-status` del badge (`SCHEDULED`, `CONFIRMED`, `IN_PROGRESS`, `COMPLETED`, `CANCELLED`, `NO_SHOW`). Alternativa descartada: comparar en minúsculas en varios lugares, que ya produjo el filtro parcial actual.
- **Horarios:** mostrar siempre `startLocal`/`endLocal` del turno; `startAt`/`endAt` se reservan para los parámetros `from`/`to` y para enviar `startAt`/`newStartAt`. `formatDate` de `shared/formatters/date.ts` sigue siendo el formateador de instants con zona `America/Argentina/Buenos_Aires`.
- **Entrada de fechas:** los controles `datetime-local` entregan `yyyy-MM-dd'T'HH:mm`. El adaptador interpreta ese valor como hora local de la clínica (`response.timezone`, con `America/Argentina/Buenos_Aires` por defecto) y lo convierte a instant ISO-8601 usando `Intl.DateTimeFormat` para resolver el offset; se prohíbe `new Date(textoLocal)` porque lo trataría como UTC. Para el rango semanal se usa lunes 00:00 → domingo 23:59. Alternativa descartada: agregar una librería de fechas (no está en `frontend/package.json` y se evita dependencia nueva).
- **Duración (supuesto AS-1):** `durationMinutes` no viene como campo en ningún DTO de respuesta. Se calcula desde el intervalo del propio turno/slot (`startAt`/`endAt`, o `startLocal`/`endLocal` cuando solo estén esos), y ese mismo número se envía como parámetro de `availability` al crear. Nunca se consulta ni se infiere desde `serviceId`. Si en el futuro el backend agrega el campo, el adaptador pasa a leerlo sin cambiar la vista.

### D2 — Errores 422 y 409

- `request` ya convierte los `ProblemDetail` en `ProblemDetailError`; la vista NO necesita un cliente nuevo.
- `422` = regla de negocio del canal staff (solapamiento, antelación de cancelación, transición inválida). Se muestra `detail` en texto (con fallback a `title` y luego a un mensaje genérico), se conservan los valores del formulario y se permite ajustar manualmente. El `detail` del backend es genérico; no se inventa un texto más específico ni se modifica el handler.
- `409` = concurrencia (`CONCURRENCY_CONFLICT`), sin `alternatives`. Se muestra `detail` en texto y se ofrece reintento/ajuste manual; tras reintentar se recarga `agenda` y `availability`.
- `parseConflict` de `agenda.logic.ts` se ajusta para devolver motivo + bandera de reintento, sin lista de alternativas; el escenario heredado "Conflicto muestra alternativas" se redefine en el delta para verificar exactamente esto.
- Alternativa descartada: renderizar `alternatives` del body. Nunca llegan en este canal y el DTO del frontend las descartaría igual.

### D3 — Estado y composición de la vista

DOM imperativo sin framework, reutilizando `shared/` y el router. Estado local del módulo con `{rango, vista, filtros, turnos, slots, errores}`. Cada cambio de filtro/rango dispara una carga nueva; las operaciones de escritura recargan agenda y availability. Las funciones puras existentes (`groupByProfessional`, `filterCancelled`, `validateCreateForm`) pasan a ser llamadas por la vista; `parseConflict` se reutiliza en los tres formularios. Alternativa descartada: store global compartido con otras features (fuera de alcance).

### D4 — CSS y responsive

- `agenda.css` usa exclusivamente variables de `design-system/tokens.css` (ya importado por `layout.ts`): `--color-*`, `--space-*`, `--radius-*`, `--control-height`, `--focus-*`, `--duration-*`. Sin colores literales ni `any` en TypeScript (regla dura del repo).
- 390 px: una columna, controles apilados, tablas convertidas en tarjetas; 1440 px: grilla con sidebar del shell y columnas por día/profesional. `min-width: 0` en contenedores para evitar desbordamiento horizontal.
- Tap targets ≥ 44 px con `--control-height`; foco visible con tokens; `:active` con `transform`/`opacity` (nunca `top/left/width/height`); hover detrás de `@media (hover: hover) and (pointer: fine)`; `prefers-reduced-motion` ya se resuelve en tokens.
- Badges y estados llevan texto, no solo color. Datos de prueba ficticios (`prof-1`, `pac-1`, `sillon-1`).

### D5 — TDD y gobernanza

Strict TDD: cada comportamiento del spec se escribe primero como test que falla (RED), se resuelve con el mínimo código (GREEN), se triangula con un segundo caso y se refactoriza. La evidencia de cada tarea se registra en `tasks.md`. Gobernanza MEDIUM para lógica de frontend; el cambio de contrato/spec es HIGH y ya fue decidido por el usuario.

## UI Mockups

- Design system revision: 2
- Decision: yes (2026-11-26)
- Mockups: openspec/changes/C-09b-frontend-agenda-completion/mockups/
- Approval: approved (2026-11-26, by user)
- Preview: rendered (2026-11-26) — `openspec/changes/C-09b-frontend-agenda-completion/mockups/previews/agenda-daily-390.png`, `openspec/changes/C-09b-frontend-agenda-completion/mockups/previews/agenda-daily-1440.png`, `openspec/changes/C-09b-frontend-agenda-completion/mockups/previews/agenda-weekly-390.png`, `openspec/changes/C-09b-frontend-agenda-completion/mockups/previews/agenda-weekly-1440.png`, `openspec/changes/C-09b-frontend-agenda-completion/mockups/previews/agenda-slots-390.png`, `openspec/changes/C-09b-frontend-agenda-completion/mockups/previews/agenda-slots-1440.png`, `openspec/changes/C-09b-frontend-agenda-completion/mockups/previews/agenda-forms-390.png`, `openspec/changes/C-09b-frontend-agenda-completion/mockups/previews/agenda-forms-1440.png`, `openspec/changes/C-09b-frontend-agenda-completion/mockups/previews/agenda-states-390.png`, `openspec/changes/C-09b-frontend-agenda-completion/mockups/previews/agenda-states-1440.png`
- Visual verify: passed (2026-11-26) — implementación servida con Vite y datos ficticios interceptados; capturas e informe en `mockups/verify/`

Los mockups se crearon y renderizaron el 2026-11-26 sobre la revisión 2 aprobada, sin cambiar tokens ni assets. Las diez combinaciones pantalla/viewport no muestran desborde horizontal, tienen controles de al menos 44 px y no registran errores de consola ni requests fallidas; hay capturas adicionales de página completa en `mockups/previews/*-full-*.png`. La aprobación del usuario quedó registrada el 2026-11-26, por lo que se inició apply sobre la rama del change.

Verificación de la implementación: se sirvió el frontend con `npm run dev` (sin build), se interceptoron `fetch` con datos ficticios (`prof-1`, `pac-1`, `sillon-1`) y se capturaron agenda diaria, agenda semanal y los tres formularios a 390×844 y 1440×900 en `mockups/verify/`. Métricas: `scrollWidth == clientWidth` en todas las pantallas y viewports (375/390 mobile, 1425/1440 desktop); siete columnas/días en la vista semanal; sin requests fallidas de API; único error de consola es `favicon.ico` 404, ajeno al change. Se detectó y corrigió un desborde del layout compartido a 390 px (`layout.css`, media query `max-width: 719px`), cubierto por `agenda.css.test.ts`. La inspección visual de los PNG no pudo automatizarse en este modelo por falta de soporte de entrada de imágenes; quedan disponibles para revisión humana.

## Risks / Trade-offs

- [Base ya incluye PR #15] → este change parte de `ac5d3d7` (ff-only desde `d73d558`) y se aplica sobre el contrato de `c76b813`; se conservan tipos, estados y guard/fallback existentes.
- [Sin catálogos] → se muestran UUIDs con etiqueta de profesional/sillón/prestación; se mejorará en C-10, no acá.
- [Duración ausente en el contrato] → se calcula del intervalo del turno/slot (AS-1); se registra el supuesto y se aísla en el adaptador para cambiarlo en un solo lugar.
- [Detalle de error genérico] → se muestra el `detail` tal cual; no se promete el texto exacto de la regla ni alternativas.
- [Zona horaria] → conversión de `yyyy-MM-dd'T'HH:mm` con `Intl` y tests de límites (media noche, cambio de día/semana).
- [Deuda histórica de C-09] → `tasks.md` del archive decía 100% pero no era evidencia real; acá cada `[x]` exige test ejecutado.

## Migration Plan

No aplica a base de datos ni a API. Implementación posterior a la aprobación de mockups, sobre la rama `C-09b-frontend-agenda-completion`. Rollback: revertir los commits del change conservando PR #15 y el archive de C-09. Sin commit, push ni merge en esta fase.

## Open Questions

Ninguna: las decisiones de alcance, contrato y política visual fueron confirmadas explícitamente por el usuario. El único supuesto técnico registrado es AS-1 (duración calculada del intervalo del turno/slot).
