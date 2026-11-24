# Sistema de diseño — Estudio Sonrisa

**Mode:** system-and-mockups
**Revision:** 2
**Approval:** approved (2026-11-24, by user)
**Decided on:** 2026-11-23
**Revised on:** 2026-11-24
**Owner:** design-system (Active Orchestrator)
**Preview:** rendered (2026-11-24) — `previews/mobile-390.png`, `previews/desktop-1440.png`

## Propósito

Fundación visual portable para `turnos-odontologia`: agenda y turnos para consultorios odontológicos chicos de Argentina. Define color, tipografía, espaciado, estados y componentes base para que la agenda de recepción, la reserva pública y la ficha clínica se vean y se comporten igual.

## Fuentes del brief

| Fuente | Qué aportó |
|---|---|
| `knowledge-base/01_vision_y_objetivos.md` | Producto, actores, alcance, métricas |
| `knowledge-base/03_actores_y_roles.md` | Roles y prioridades de interfaz |
| `knowledge-base/06_funcionalidades.md` | Pantallas y estados reales |
| `docs/discovery/informe-discovery.md` | Mercado: teal/petróleo como código de salud, competidores con interfaces saturadas |
| Decisión del usuario (2026-11-23) | Tono "clínico y sereno" |
| Decisión del usuario (2026-11-24) | Nombre de marca `Estudio Sonrisa` (reemplaza el provisional `Turnos Odonto`) |

## Archivos

| Archivo | Contenido |
|---|---|
| `brand.md` | Nombre, tono, logo, imaginería y reglas de uso |
| `brand.js` | Constante de nombre y binding `[data-brand-name]` |
| `tokens.css` | Variables de color, tipografía, espaciado, radios, sombras, foco y movimiento |
| `components.html` | Referencia local de componentes y estados |
| `assets/logo.svg` | Logo provisional, visiblemente marcado |
| `previews/` | Capturas mobile 390×844 y desktop 1440×900 |

## Decisiones abiertas `(TBD)`

| Tema | Estado | Cómo se reemplaza |
|---|---|---|
| Nombre definitivo | ✅ `Estudio Sonrisa` (2026-11-24) | Ya aplicado; se cambia solo en `brand.js` si vuelve a cambiar |
| Logo definitivo | `(TBD)` — placeholder con leyenda | Reemplazar `assets/logo.svg` por el archivo final con el mismo nombre |
| Imaginería | `(TBD)` — sin fotos en la fundación | Agregar assets locales en `assets/` y referenciarlos desde mockups |
| Tipografía de marca | `(TBD)` — se usa pila del sistema | Si hay fuente licenciada, self-hostear y actualizar `--font-sans` |
| Paleta de marca definitiva | `(TBD)` — paleta provisional aprobable | Editar valores en `tokens.css` y subir `Revision:` |

## Cómo reemplazar la identidad

1. **Nombre:** editar `BRAND_NAME` en `design-system/brand.js`. Todo elemento con `data-brand-name` se actualiza.
2. **Logo:** reemplazar `design-system/assets/logo.svg` manteniendo el nombre y el `viewBox` (`0 0 240 56`).
3. **Colores y tipografía:** editar las variables de `design-system/tokens.css`. No escribir colores literales en los mockups.
4. **Revisión:** al cambiar un token o asset compartido, subir `Revision:` en este README, volver `Approval: pending`, re-renderizar `previews/` y pedir revisión de nuevo.

## Baseline de accesibilidad

- Contraste mínimo **AA**: texto normal ≥ 4.5:1; texto grande ≥ 3:1.
- Foco visible siempre: anillo de 3 px con offset de 2 px.
- Objetivos táctiles ≥ 44×44 px en mobile.
- No se usa color como único portador de información: los estados llevan texto.
- Movimiento reducido respetado con `prefers-reduced-motion`.
- Formularios con `label` asociado, `aria-invalid` y mensaje de error textual.

## Cómo se previsualiza

Abrir `design-system/components.html` en un navegador.

Capturas verificadas el 2026-11-24 (Revisión 2) con Playwright (`playwright-core`) sobre Microsoft Edge, viewport exacto y `deviceScaleFactor: 1`:

| Captura | Viewport | Resultado |
|---|---|---|
| `previews/mobile-390.png` | 390×844 | `scrollWidth` 390 → sin desborde horizontal |
| `previews/desktop-1440.png` | 1440×900 | `scrollWidth` 1440 → sin desborde horizontal |

Ambas sin errores de consola ni `pageerror`. El nombre de marca se renderiza una sola vez (`[data-brand-name]` → `Estudio Sonrisa`).

## Historial de revisiones

| Revisión | Fecha | Cambio | Aprobación |
|---|---|---|---|
| 1 | 2026-11-23 | Fundación inicial: paleta petróleo, tokens, componentes, logo placeholder | Rechazada — el usuario pidió cambiar la marca |
| 2 | 2026-11-24 | Nombre `Turnos Odonto` → `Estudio Sonrisa`; wordmark del SVG regenerado | approved (2026-11-24, by user) |

Script reproducible: `node design-system/scripts/capture-previews.mjs` — requiere `playwright-core` y Edge instalado; devuelve exit code 1 si hay desborde horizontal o errores de consola.

## Uso en mockups posteriores

Los mockups de cada change importan `../design-system/tokens.css` y `../design-system/brand.js`, y referencian `assets/logo.svg`. No copian valores literales. El gate de mockup reutiliza esta `Revision:` mientras no cambie.
