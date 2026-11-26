# Mockups locales — C-09b-frontend-agenda-completion

**Design system revision:** 2 (aprobada el 2026-11-24, sin cambios de tokens ni assets).
**Approval:** approved (2026-11-26, by user) — el usuario aprobó explícitamente estos mockups antes de iniciar apply.
**Preview:** rendered (2026-11-26) — 10 capturas de viewport más 10 capturas de página completa en `previews/`.

## Design brief

- **Audiencia:** staff de clínica, principalmente recepción, que consulta y gestiona la agenda día a día.
- **Tarea:** consultar turnos por día o semana, filtrar por profesional y sillón, detectar huecos libres y crear, reprogramar o cancelar turnos con motivo.
- **Pantallas y estados:** agenda diaria (agrupación por profesional, hora local, duración, sillón, paciente, prestación y badges; navegación de día, filtros y "mostrar cancelados"), agenda semanal (siete días con cambio de semana), huecos libres (slots de availability con duración), formularios (alta, reprogramación y cancelación con validación y errores 422/409 en texto), y estados de carga, vacío, error con reintento y sin slots.
- **Tamaños:** 390×844 y 1440×900. A 390 px todo se apila en una columna; a 1440 px aparece el sidebar del shell y, en la vista semanal, siete columnas.
- **Tokens y assets aprobados (rev 2):** `design-system/tokens.css`, `design-system/brand.js` (`[data-brand-name]`) y `design-system/assets/logo.svg` (placeholder visible "logo provisional"), importados con rutas relativas. No se copiaron valores de color ni se cambió la identidad.
- **Constraint:** no hay backend en el mockup. Los datos son ficticios (`pac-1` a `pac-5`, `prof-1`, `prof-2`, `sillon-1`, `sillon-2`, `srv-1` a `srv-4`) y las requests se muestran solo como texto de ejemplo.
- **Fuentes:** `../specs/staff-agenda/spec.md` (delta) y `../design.md` (decisiones D1–D5). No se agregan endpoints ni catálogos inexistentes.

## Archivos

| Pantalla | HTML | Capturas |
|---|---|---|
| Agenda diaria | `agenda-daily.html` | `previews/agenda-daily-390.png`, `previews/agenda-daily-1440.png` |
| Agenda semanal | `agenda-weekly.html` | `previews/agenda-weekly-390.png`, `previews/agenda-weekly-1440.png` |
| Huecos libres | `agenda-slots.html` | `previews/agenda-slots-390.png`, `previews/agenda-slots-1440.png` |
| Formularios de turno | `agenda-forms.html` | `previews/agenda-forms-390.png`, `previews/agenda-forms-1440.png` |
| Estados de la agenda | `agenda-states.html` | `previews/agenda-states-390.png`, `previews/agenda-states-1440.png` |

CSS compartido: `agenda-mockups.css` (importa `../../../../design-system/tokens.css`). Las capturas adicionales `*-full-390.png` y `*-full-1440.png` son de página completa y sirven para revisar el contenido fuera del viewport.

## Cómo previsualizar

Abrir directamente en un navegador, por ejemplo:

- `file:///C:/Nadia/turnos-odontologia/openspec/changes/C-09b-frontend-agenda-completion/mockups/agenda-daily.html`
- `file:///C:/Nadia/turnos-odontologia/openspec/changes/C-09b-frontend-agenda-completion/mockups/agenda-weekly.html`
- `file:///C:/Nadia/turnos-odontologia/openspec/changes/C-09b-frontend-agenda-completion/mockups/agenda-slots.html`
- `file:///C:/Nadia/turnos-odontologia/openspec/changes/C-09b-frontend-agenda-completion/mockups/agenda-forms.html`
- `file:///C:/Nadia/turnos-odontologia/openspec/changes/C-09b-frontend-agenda-completion/mockups/agenda-states.html`

Si el navegador bloquea `file://`, servir esta carpeta con un servidor estático simple y abrir `http://localhost:<puerto>/agenda-daily.html`. No se requiere cuenta, fuente remota ni herramienta exclusiva.

## Evidencia del render

Capturado con Playwright (Edge instalado, `deviceScaleFactor: 1`, viewport exacto) el 2026-11-26. Para las diez combinaciones pantalla/viewport: `scrollWidth` igual al ancho del viewport, controles interactivos de al menos 44 px, sin errores de consola, sin `pageerror` y sin requests fallidas. Auditoría programática adicional: sin desbordes, sin textos recortados y contraste AA en todo el texto renderizado. La inspección visual de los PNG no pudo realizarse en este modelo por falta de soporte de entrada de imágenes; las capturas quedan disponibles para revisión humana.
