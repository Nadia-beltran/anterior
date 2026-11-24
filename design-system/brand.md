# Marca — Estudio Sonrisa

**Estado:** nombre definido por el usuario (2026-11-24). La pieza gráfica del logo sigue siendo provisional `(TBD)`, igual que imaginería y paleta definitiva.

## Nombre

- **Nombre en interfaz:** `Estudio Sonrisa` — definido por el usuario el 2026-11-24 (reemplaza el provisional `Turnos Odonto`).
- **Origen:** pedido explícito del usuario durante la revisión de la fundación visual.
- **Regla:** se escribe con mayúscula inicial en ambas palabras, sin guion ni punto. El nombre vive en `brand.js`; no se repite a mano en cada mockup.

## Tono

| Atributo | Sí | No |
|---|---|---|
| Voz | Directa, profesional, tranquilizadora | Infantil, grandilocuente, técnica innecesaria |
| Densidad | Compacta pero aireada; mucha información sin ruido | Tablas apretadas, texto gris sobre gris |
| Color | Verde petróleo como ancla; neutros fríos | Degradados llamativos, neón, rojo dominante |
| Iconografía | Trazo simple, 2 px, geométrica | Ilustraciones caricaturescas |
| Movimiento | Micro-transiciones de 120–200 ms | Rebotes, parallax, animaciones largas |

## Logo

- **Ubicación estable:** `design-system/assets/logo.svg`
- **Estado:** placeholder provisional, con leyenda visible "logo provisional".
- **Composición:** marca gráfica (pieza dental estilizada) + wordmark.
- **Área de resguardo:** al menos el alto de la letra "T" alrededor.
- **Fondo:** funciona sobre superficies claras y sobre el verde petróleo de marca (versión invertida pendiente).
- **Prohibido:** deformar, rotar, aplicar sombras duras, recolorear fuera de la paleta.
- **Reemplazo:** el archivo final debe conservar nombre, `viewBox="0 0 240 56"` y proporción 30:7.

## Imaginería

- **Estado:** `(TBD)`. La fundación no usa fotografías.
- **Dirección sugerida:** fotografía clínica real, luz natural, encuadres limpios; personas con datos ficticios y consentimiento de imagen.
- **Regla dura:** nunca imágenes de pacientes reales ni datos identificables (RN-GL-01 de la KB).

## Voz y microcopy

| Situación | Texto sugerido |
|---|---|
| Reserva exitosa | "Tu turno quedó reservado. Te enviamos el detalle por email." |
| Conflicto de horario | "Ese horario se acaba de ocupar. Elegí otro de los disponibles." |
| Cancelación fuera de plazo | "Solo se puede cancelar hasta 24 h antes del turno." |
| Error de datos | "Revisá el campo marcado: falta un dato obligatorio." |

- Tuteo rioplatense ("elegí", "tenés"), sin voseo forzado en textos legales.
- Fechas en formato `lun 24 nov, 10:30`.
- Importes en `ARS 12.500` con separador de miles.
