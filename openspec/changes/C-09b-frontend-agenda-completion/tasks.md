# Tasks

Base: rama `C-09b-frontend-agenda-completion`, actualizada a `main` @ `ac5d3d7` con `git merge --ff-only origin/main` (ya incluye PR #15). Todo comportamiento se marca `[x]` solo con evidencia real de test ejecutado; no se buildea ni commitea sin pedido explícito.

## 1. Gate de mockups (prerrequisito de apply)

- [x] 1.1 Crear los mockups locales en `openspec/changes/C-09b-frontend-agenda-completion/mockups/` para agenda diaria, agenda semanal y los tres formularios (alta, reprogramación, cancelación), importando `design-system/tokens.css` y `design-system/brand.js`; evidencia: archivos HTML presentes, sin colores literales y datos ficticios (`prof-1`, `pac-1`, `sillon-1`).
- [x] 1.2 Renderizar cada mockup a 390×844 y 1440×900 y guardar las capturas en `mockups/previews/`; evidencia: capturas inspeccionadas, sin desborde horizontal ni errores de consola, y `Preview: rendered` registrado en `design.md` con fecha.
- [x] 1.3 Presentar HTML y capturas al usuario y obtener aprobación explícita; evidencia: `Approval: approved (<fecha>, by user)` en `design.md` para la revisión 2. NO iniciar ninguna tarea del grupo 2 al 6 sin esta aprobación.

## 2. Adaptador puro: estados, horarios, filtros y errores

- [x] 2.1 RED: test de `agenda.logic.test.ts` que falla al normalizar `status` a mayúsculas y ocultar `CANCELLED` salvo filtro; GREEN: mínimo cambio en el adaptador usando las funciones existentes `filterCancelled` y `groupByProfessional`; TRIANGULA: caso con `CONFIRMED`, `SCHEDULED` y `NO_SHOW` con badge de texto; REFACTOR: único punto de normalización. Evidencia: salida de `npm test` con los nuevos casos en verde y los 5 tests de PR #15 sin regresión.
- [x] 2.2 RED: test que falla cuando un turno `09:00`–`09:45` no muestra 45 minutos; GREEN: calcular la duración desde el intervalo del turno (AS-1, sin campo `durationMinutes` en el DTO); TRIANGULA: turno de 30 minutos y slot de availability de 45; REFACTOR: extraer la fórmula al adaptador. Evidencia: `npm test` en verde y ninguna lectura de `serviceId` para duración.
- [x] 2.3 RED: test que falla al convertir `yyyy-MM-dd'T'HH:mm` de `datetime-local` a instant ISO-8601 con zona `America/Argentina/Buenos_Aires`; GREEN: conversión con `Intl.DateTimeFormat` (nunca `new Date(textoLocal)`); TRIANGULA: medianoche, cambio de día y lunes→domingo de semana; REFACTOR: helpers `rangeForDay`/`rangeForWeek`. Evidencia: `npm test` en verde con los tres casos límite.
- [x] 2.4 RED: test que falla si la consulta no incorpora `professionalId`/`chairId`; GREEN: constructor de query con parámetros opcionales; TRIANGULA: sin filtros, solo profesional, profesional+sillón; REFACTOR: same helper para `agenda` y `availability`. Evidencia: `npm test` en verde comprobando las URLs exactas.
- [x] 2.5 RED: test que falla si `parseConflict` sigue devolviendo `alternatives`; GREEN: devolver `detail` (con fallback a `title`/mensaje genérico) más bandera de reintento para `422` y `409`; TRIANGULA: body con `detail`, sin `detail` y con `alternatives` espurio que debe ignorarse; REFACTOR: firma sin `any`. Evidencia: `npm test` en verde y ninguna renderización de alternativas.

## 3. Vista de agenda

- [x] 3.1 RED: test de vista que falla si `renderAgenda` no usa el adaptador para agrupar y mostrar horario local, duración, paciente, `serviceId`, sillón y badge; GREEN: conectar el adaptador al render existente conservando los 5 tests de PR #15; TRIANGULA: dos profesionales y un grupo sin turnos; REFACTOR: componentes pequeños sin lógica de negocio en el view. Evidencia: `npm test` en verde.
- [x] 3.2 RED: test que falla al avanzar día/semana (debe pedir `from`/`to` recalculados); GREEN: controles de navegación y estado local de rango/vista; TRIANGULA: retroceder día y cambiar de semana; REFACTOR: un único `load(range, filters)`. Evidencia: `npm test` en verde verificando las requests emitidas.
- [x] 3.3 RED: test que falla si la vista semanal no muestra siete días con turnos agrupados por profesional; GREEN: render semanal sobre el mismo rango; TRIANGULA: semana con un día vacío y dos turnos en otro; REFACTOR: shared row renderer. Evidencia: `npm test` en verde con aserciones sobre las siete secciones.
- [x] 3.4 RED: test que falla si `GET /api/appointments/availability` no se consulta con rango, filtros y `durationMinutes`; GREEN: bloques "Libre" con horario local y duración del slot; TRIANGULA: slot de 30 min y respuesta vacía; REFACTOR: mapping en el adaptador. Evidencia: `npm test` en verde.
- [x] 3.5 RED: test que falla si no hay reintento tras un error de carga; GREEN: botón "Reintentar" que repite la misma consulta conservando filtros, manteniendo `loadingState`/`emptyState`/`errorState` de PR #15; TRIANGULA: error→reintento exitoso y agenda vacía; REFACTOR: none. Evidencia: `npm test` en verde, sin regresión de los tests de estados de PR #15.

## 4. Operaciones de turno

- [x] 4.1 RED: test que falla si el formulario de alta envía un body distinto de `{patientId, serviceId, professionalId, chairId, startAt}` o permite editar duración; GREEN: `validateCreateForm` conectada al formulario y slots de availability; TRIANGULA: campo faltante bloquea envío con texto y caso válido publica `POST /api/appointments`; REFACTOR: sin `any`. Evidencia: `npm test` en verde comprobando body y mensajes.
- [x] 4.2 RED: test que falla si la reprogramación omite `newStartAt`, `professionalId` o `chairId`; GREEN: diálogo que envía `POST /api/appointments/{id}/reschedule` y recarga agenda/availability; TRIANGULA: reprogramación válida y cancelación del diálogo sin request; REFACTOR: shared dialog helper. Evidencia: `npm test` en verde con la URL y el body exactos.
- [x] 4.3 RED: test que falla si la cancelación permite `reason` vacío; GREEN: diálogo que exige `reason` y envía `POST /api/appointments/{id}/cancel`; TRIANGULA: cancelación fuera de plazo muestra el `detail` en texto y mantiene el turno visible; REFACTOR: reutilizar el presentador de errores. Evidencia: `npm test` en verde y ningún texto de error inventado.

## 5. Estilos y accesibilidad

- [x] 5.1 RED: captura o test de ancho que falla por desborde horizontal a 390 px; GREEN: `agenda.css` con `min-width: 0` y grilla mobile/desktop usando solo tokens (ya importados por `layout.ts`); TRIANGULA: 390 px y 1440 px contra los mockups aprobados; REFACTOR: eliminar cualquier color literal. Evidencia: capturas en `mockups/verify/` sin `scrollWidth` mayor al viewport y `npm test` en verde.
- [x] 5.2 RED: test de DOM que falla si algún botón mide menos de 44 px o el badge solo usa color; GREEN: `--control-height`, foco con `--focus-*`, texto en badges y `:active` con `transform`/`opacity`; TRIANGULA: hover detrás de `@media (hover: hover) and (pointer: fine)` y `prefers-reduced-motion`; REFACTOR: sin animar `top/left/width/height`. Evidencia: `npm test` en verde y capturas revisadas.

## 6. Verificación integrada

- [x] 6.1 Ejecutar `npm test` completo y registrar la salida (todos los tests, incluidos los de PR #15, en verde); evidencia: salida capturada en el handoff sin tests rojos ni omisiones.
- [x] 6.2 Pedir al usuario que ejecute `npm run build` y registrar el resultado; evidencia: salida de `tsc -b && vite build` sin errores de tipos (`any`, colores literales y zona horaria incluidos). Esta tarea no autoriza buildear por el agente. Ejecutado por el usuario el 2026-11-26: `npm run build` completó sin errores; `tsc -b` actualizó `frontend/tsconfig.tsbuildinfo` (19:46:19) y Vite generó `backend/src/main/resources/static/assets/index-CM1Y5mYw.js` e `index-Dj4azCUi.css`, con `index.html` apuntando a esos hashes (19:46:23).
- [x] 6.3 Comparar cada pantalla implementada con los mockups aprobados a 390×844 y 1440×900, revisar consola y requests fallidas, guardar capturas en `mockups/verify/` y actualizar `Visual verify:` en `design.md`; evidencia: informe por prioridad (blocker/major/minor), pantallas verificadas y no verificadas.

## Workflow follow-up

- Sincronizar el delta de `staff-agenda` a `openspec/specs/staff-agenda/spec.md` y archivar el change solo después de la revisión y del visto bueno del usuario.
- Dejar el handoff en `knowledge-base/entrega/C-09b.md` con qué se hizo, evidencia de tests y decisiones abiertas; actualizar `CHANGES.md` solo con autorización.
- No hacer commit, push ni merge a `main` sin autorización explícita; PR chico desde la rama del change.
