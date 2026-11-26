# Verificación visual — C-09b-frontend-agenda-completion

Fecha: 2026-11-26. Revisión del design system: 2 (aprobada). Método: frontend servido con `npm run dev` (sin build), `fetch` interceptado con datos ficticios (`prof-1`, `prof-2`, `pac-1`, `sillon-1`, `srv-2`), Chromium vía Playwright a 390×844 y 1440×900.

## Pantallas verificadas

| Pantalla | 390×844 | 1440×900 | Resultado |
|---|---|---|---|
| Agenda diaria | `agenda-daily-390.png` | `agenda-daily-1440.png` | Sin desborde: `scrollWidth == clientWidth` (375/390 y 1440/1440); 3 filas visibles |
| Agenda semanal | `agenda-weekly-390.png` | `agenda-weekly-1440.png` | Sin desborde; 7 secciones de día |
| Alta de turno | `agenda-create-390.png` | `agenda-create-1440.png` | Sin desborde; formulario presente |
| Reprogramación | `agenda-reschedule-390.png` | `agenda-reschedule-1440.png` | Sin desborde; `role="dialog"` con `aria-label="Reprogramar turno"` |
| Cancelación | `agenda-cancel-390.png` | `agenda-cancel-1440.png` | Sin desborde; `role="dialog"` con `aria-label="Cancelar turno"` |

Pantallas no verificadas: ninguna de las 5 definidas en los mockups aprobados.

## Hallazgos por prioridad

- **Blocker:** ninguno.
- **Major (detectado y corregido durante la verificación):** a 390 px el layout compartido desbordaba (`scrollWidth 413 > clientWidth 375`). Se corrigió en `frontend/src/shared/layout/layout.css` con `minmax(0, 1fr)`, `min-width: 0` y `@media (max-width: 719px)`; después del fix, `scrollWidth 375 == clientWidth 375`. Quedó cubierto por un test en `agenda.css.test.ts`.
- **Minor:** único error de consola es `404` de `/favicon.ico`, ajeno al alcance de este change. No hay requests fallidas de API ni errores de JavaScript.

## Límites de la verificación

Las métricas de layout, roles ARIA y requests se verificaron automáticamente. La comparación pixel-a-pixel de las imágenes no se automatizó en este modelo; las capturas quedan disponibles para revisión humana. La única imagen abierta durante la sesión fue `agenda-daily-390.png`.

## Comandos y estado

- `npm test`: 14 archivos, 73 tests en verde, 63.37 s.
- `npx tsc --noEmit -p tsconfig.json`: sin errores.
- Servidor de desarrollo detenido al finalizar.
- `npm run build`: pendiente de ejecución por el usuario (tarea 6.2).
