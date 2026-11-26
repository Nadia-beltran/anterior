# Design

## Context

Ver `proposal.md` para la motivación y `specs/public-booking/spec.md` para el contrato de comportamiento. Hoy `frontend/src/main.ts` es un placeholder y no existe `frontend/src/shared/`: el cliente HTTP y los formateadores de C-08 son precondición de este change. C-04 ya está implementado en `main`: `AvailabilityController`/`AvailabilityView` exponen el contrato real `AvailabilityResponse(timezone, slots[startAt, endAt, startLocal, endLocal])`. C-07 (en curso) fija los ocho endpoints públicos, reutiliza esa forma de slot también en `alternatives` del `409` y el manejo de `ProblemDetail`.

Restricciones que moldean el diseño: DD-03 (paciente sin cuenta con código), RN-TU-02 (nombre, DNI y contacto), RN-GL-05 (sin datos de terceros), RN-AG-11 (alternativas ante conflicto), la métrica de reserva ≤ 60 s en mobile, la política visual `system-and-mockups` (revisión 2 aprobada) y la decisión explícita del usuario de **no generar mockups gráficos en este change**.

La implementación depende de C-07 y C-08. Si al iniciar Apply cualquiera de los dos no está disponible, se detiene el trabajo y se reporta: este change no reimplementa su contrato ni edita su zona.

## Goals / Non-Goals

**Goals:**

- Mantener el flujo del paciente en cinco pasos, mobile-first, sin login ni fricción innecesaria.
- Consumir exactamente los endpoints de C-07; ningún cambio de contrato, ningún endpoint nuevo.
- Aislar todo el código nuevo en `frontend/src/features/public-booking/` (responsable m2).
- Usar tokens de `design-system/tokens.css` y la microcopy de `design-system/brand.md`, con la adaptación necesaria por la ausencia de email.
- Hacer verificable el flujo con Vitest y datos ficticios, incluidos los cuatro tests que pide C-11 en `CHANGES.md`.

**Non-Goals:**

- No implementar backend, reglas de agenda, emails, pagos ni UI de staff.
- No editar `frontend/src/shared/`: cliente HTTP y formateadores de C-08 se consumen, no se copian ni se corrigen acá.
- No elegir sillón en el cliente ni enviar `chairId`.
- No generar mockups ni capturas gráficas: las pantallas se describen en texto más abajo.
- No buildear, commitear ni abrir PR sin autorización explícita del responsable.

## Decisions

1. **Ruta pública por slug y cinco pasos.** El enlace del consultorio incluye el slug en la URL del frontend (`/reservar/{slug}`) y el flujo es prestación → profesional → horario → datos → confirmación. La autogestión usa `/mi-turno/{managementCode}`. Estas son rutas del cliente, no endpoints de la API. Alternativa rechazada: pedir login o mostrar un selector de consultorios, que agregaría pasos y rompería DD-03 y el objetivo de 60 s.

2. **Contrato HTTP tomado textualmente de C-07.** Se usan solo: `GET /api/public/clinics/{slug}`, `GET /api/public/services`, `GET /api/public/professionals`, `GET /api/public/availability?serviceId=&professionalId=&from=&to=`, `POST /api/public/appointments`, `GET /api/public/appointments/{managementCode}`, `POST /api/public/appointments/{managementCode}/cancel` y `POST /api/public/appointments/{managementCode}/reschedule`. La ruta `GET /api/public/clinics/{slug}/availability` de `knowledge-base/02_descripcion_general.md` queda explícitamente fuera porque C-07 ya fijó la canónica. Alternativa rechazada: soportar ambas rutas "por si acaso", porque duplicaría el contrato. Si el cuerpo exacto de la reprogramación difiere del nombre del campo usado por C-04/C-06 en el momento de Apply, se ajusta el adaptador al contrato publicado por C-07; no se crea un contrato nuevo.

3. **Disponibilidad y conflictos sin inventar datos.** El paso de horario lee `{ timezone, slots[{ startAt, endAt, startLocal, endLocal }] }` de `GET /api/public/availability`, muestra `startLocal`/`endLocal` (o formatea `startAt`/`endAt` en `timezone`) y no asume una lista plana de rangos. Ante un `409` se muestran hasta 3 elementos de `alternatives` con esa misma forma de slot, usando `startLocal`/`endLocal`; con `alternatives: []` se ofrece volver a elegir horario. Alternativa rechazada: recalcular horarios en el cliente, que duplicaría `AgendaPolicy` y podría ofrecer un sillón ocupado.

4. **Sillón transparente.** El paciente nunca ve un selector de sillón. La reserva y la reprogramación no envían `chairId`; el sillón asignado por el servidor se muestra como dato informativo después del éxito. Alternativa rechazada: conservar un `chairId` de la consulta de disponibilidad, que C-07 prohíbe explícitamente.

5. **Validación y errores textuales.** Nombre, DNI y al menos un contacto se validan en línea antes de habilitar Confirmar; cada mensaje queda asociado a su campo con `aria-invalid` y texto visible. Los `ProblemDetail` de `422`/`429` se muestran cerca de la acción que falló; `429` usa `Retry-After` para decir cuándo reintentar. Alternativa rechazada: badges de color sin texto, que fallarían el baseline de accesibilidad del design system.

6. **Confirmación sin email.** El código de 10 caracteres se muestra una sola vez en pantalla, con la aclaración de que no se envía email en el MVP, y se ofrecen consultar, cancelar y reprogramar. La microcopy de `design-system/brand.md` dice "Te enviamos el detalle por email"; se adapta a "Anotá el código: te lo mostramos una sola vez y no te enviamos email" porque C-07 no envía correo y C-12 está fuera de alcance. No se persiste el código en `localStorage` ni en analytics; si el paciente sale sin anotarlo, se ofrece la consulta por código sin prometer recuperación. Alternativa rechazada: repetir la frase de la KB, que sería falsa en el MVP.

7. **Arquitectura frontend dentro de la zona.** Estado del flujo como máquina de pasos con tipos estrictos (sin `any`), adaptadores HTTP que envuelven el cliente de C-08, validadores puros y componentes de UI, todos bajo `frontend/src/features/public-booking/`. Los nombres concretos de los exports de C-08 se confirman al iniciar Apply; si la interfaz esperada no existe, se reporta la precondición en vez de reimplementarla. La feature expone un único punto de montaje para que el shell/router de C-08 la cargue en las rutas públicas: no se edita `frontend/src/main.ts` ni `frontend/src/shared/`; si el shell no descubre esa entrada, se pide autorización antes de tocar un archivo fuera de la zona. Alternativa rechazada: crear un cliente HTTP propio o modificar el entrypoint, zonas de otros responsables.

8. **Estilos y accesibilidad.** Se importa `design-system/tokens.css` (revisión 2) y se consumen solo variables `var(--...)`; está prohibido escribir colores literales. Se respetan foco visible, targeting de 44×44 px, `prefers-reduced-motion` y contraste AA del baseline. Se usan `startLocal`/`endLocal` con los formateadores de C-08, o se formatea `startAt`/`endAt` en el `timezone` devuelto por la API, con el formato `mié 2 dic, 10:30` de `brand.md`; no se hardcodea `America/Argentina/Buenos_Aires`. Alternativa rechazada: duplicar tokens en la feature, porque desincronizaría el sistema aprobado.

9. **Estrategia de pruebas.** Vitest para validadores, máquina de estados y adaptadores, con el cliente HTTP de C-08 sustituido en el límite de la feature (no hay base de datos en el frontend; la regla de Testcontainers aplica al backend). El test del flujo a 390 px cubre happy path, `409` con alternativas, `422`, `429`, cancelación con código y el caso de "sin datos de terceros". El objetivo de 60 s es tiempo humano: el test automático confirma solo que existen los cinco pasos y que no hay pasos extra; el cronómetro se toma con una persona a 390 px y se registra en la evidencia. No se mide con respuestas simuladas. Todos los datos son ficticios: clínica `demo`, "Ana Ejemplo", DNI `00000001`, código `K7R2M9Q4XZ`, email `ana.ejemplo@example.com` (RN-GL-01).

## Pantallas (descripción textual, sin mockups)

Las pantallas se describen acá en lugar de generar HTML de mockup o capturas, por decisión explícita del usuario (2026-11-25). La política `system-and-mockups` del proyecto **no se modifica**.

| Pantalla | Contenido y estados |
|---|---|
| 1. Entrada y prestación — `/reservar/{slug}` | Cabecera con `[data-brand-name]` y logo provisional de `design-system/assets/logo.svg`; indicador de 5 pasos; tarjetas de prestación activas desde `GET /api/public/services`. Estados: cargando, sin prestaciones, `404` de slug con texto del `ProblemDetail`. |
| 2. Profesional | Tarjetas de profesionales activos desde `GET /api/public/professionals`; se descarta cualquier dato de staff que no esté en el contrato. Estados: cargando y lista vacía. |
| 3. Horario | Grilla de chips `startLocal`/`endLocal` de `slots`, agrupados por día, con formato `mié 2 dic, 10:30` y nota del `timezone` devuelto. Sin selector de sillón. Estados: cargando, `slots: []`, `400` por rango > 31 días. |
| 4. Datos | Campos nombre, DNI, teléfono y email con etiquetas visibles; ayuda "Dejá al menos un contacto: teléfono o email". Errores en línea con el texto de `brand.md`. Botón Confirmar deshabilitado hasta validar. |
| 5. Confirmación (paso) y éxito | El paso muestra el resumen (prestación, profesional, horario, datos) y el botón Confirmar. Tras `201`, se sustituye por la pantalla con el código `K7R2M9Q4XZ`, el aviso de una sola vez y sin email, y las acciones Consultar, Cancelar y Reprogramar. Tras `409`, se sustituye por el texto de conflicto más hasta 3 `alternatives` con forma de slot, mostrando `startLocal`/`endLocal`, o el enlace "Volver a elegir horario". |
| 6. Gestión por código — `/mi-turno/{managementCode}` | Consulta vía `GET /api/public/appointments/{managementCode}`; muestra solo ese turno y sus acciones. Estados: `404` con texto genérico, `429` con tiempo de reintento, `422` al cancelar o reprogramar fuera de plazo con el texto del `ProblemDetail`, y `409` al reprogramar a un horario ocupado con `alternatives` con forma de slot. |

Microcopy usada (de `design-system/brand.md`, salvo la adaptación documentada en la decisión 6):

- Conflicto: "Ese horario se acaba de ocupar. Elegí otro de los disponibles."
- Cancelación fuera de plazo: "Solo se puede cancelar hasta {N} h antes del turno.", donde N es `cancellationHours` devuelto por `GET /api/public/clinics/{slug}`; si el `422` incluye `detail`, se muestra ese texto. La interfaz no calcula la regla ni hardcodea 24 h.
- Error de datos: "Revisá el campo marcado: falta un dato obligatorio."
- Voz: tuteo rioplatense, sin infantilismo ni tecnicismos; densidad compacta pero aireada.

## Risks / Trade-offs

- [C-07 o C-08 no implementados] → no iniciar Apply; verificar sus checkboxes y contratos antes de tocar archivos.
- [Nombres de exports de C-08 distintos a lo previsto] → ajustar solo el adaptador dentro de `frontend/src/features/public-booking/`; nunca editar `shared/` ni reimplementar el cliente.
- [Cuerpo de `409` con más de 3 alternativas] → mostrar como máximo 3, sin inventar ni reordenar las que devuelve la API.
- [Código perdido por el paciente] → sin recuperación ni email en el MVP; se ofrece la consulta por código y se deja registrado el trade-off en la confirmación.
- [Microcopy de brand.md incompatible con "sin email"] → se adapta el texto y se documenta acá; no se cambia el design system aprobado.
- [Sin mockups gráficos] → la verificación visual en Apply se hace contra esta descripción y los tokens; se registra como verificación manual, no como comparación con capturas aprobadas.
- [Objetivo de ≤ 60 s entendido como tiempo humano] → no se mide con respuestas simuladas: el test automático solo verifica los cinco pasos sin extras y la medición se hace cronometrando a una persona a 390 px, con el resultado registrado en la evidencia.
- [Datos sensibles en consola] → no loguear DNI, teléfono, email ni código de gestión; los errores se muestran en UI, no se depositan en analytics.

## Migration Plan

1. Confirmar que C-07 y C-08 están completos en `CHANGES.md` y que sus contratos coinciden con lo descripto; si no, detenerse y reportar.
2. Crear la rama `feature/c11-frontend-public-booking` desde `feature/c07-public-channel` mientras el PR #3 de C-07 no esté mergeado (no desde `main`); cuando se mergee, actualizar/rebasear la rama desde `main` antes de abrir el PR de C-11. Todo cambio queda dentro de `frontend/src/features/public-booking/` y de los artefactos OpenSpec del change.
3. Implementar por pasos con tests en cada grupo de `tasks.md`; ejecutar `npm test` en `frontend/` con datos ficticios.
4. El responsable ejecuta `npm run build` y revisa el diff. Rollback: revertir los archivos de la feature; no hay migraciones ni datos que revertir.
5. Registrar evidencia en la ficha C-11 de `CHANGES.md` y archivar el change después de la revisión. Nada directo a `main`: PR chico sin co-autoría de IA.

## Open Questions

- ¿El enlace público se distribuye bajo el dominio principal o con un subdominio propio? No cambia el comportamiento de la pantalla; define solo cómo se comparte el URL.
- ¿Se instrumentará la medición de 60 s con analytics real en piloto? Para el MVP alcanza la medición manual cronometrada registrada en la evidencia; la medición en producción se decide después del despliegue.
- ¿Se agregará un recordatorio por email cuando C-12 entre en alcance? Recién ahí se revisará la microcopy adaptada de la decisión 6.

## UI Mockups

- Design system revision: 2 (aprobada el 2026-11-24, sin cambios en este change).
- Decision: no (skip explícito del usuario para este change, 2026-11-25; la política `system-and-mockups` permanece vigente y no se crea un opt-out permanente).
- Mockups: n/a — las pantallas están descriptas en `## Pantallas`; no se generan HTML ni imágenes de mockup.
- Approval: n/a (no hay mockups que aprobar; la revisión 2 del sistema sigue aprobada).
- Preview: n/a (sin mockups que previsualizar).
- Visual verify: pendiente — en Apply se verificará contra `## Pantallas` y `design-system/tokens.css`, con verificación manual registrada en la evidencia de C-11.
