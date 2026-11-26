# Tasks

## 1. Precondiciones, rama y estructura

- [ ] 1.1 Verificar que C-07 y C-08 están completos en `CHANGES.md` y que el cliente HTTP y los formateadores de C-08 existen en `frontend/src/shared/`; verificación: los dos checkboxes en `[x]`, los ocho endpoints del contrato contrastados con `openspec/changes/public-channel/`, la forma real de `AvailabilityResponse` de C-04 ya implementado (`timezone` y `slots` con `startAt`, `endAt`, `startLocal`, `endLocal`) y ninguna reimplementación creada; si falta algo, detener y reportar antes de escribir código
- [ ] 1.2 Crear la rama `feature/c11-frontend-public-booking` desde `feature/c07-public-channel` mientras el PR #3 de C-07 no esté mergeado (no desde `main`); verificación: `git branch --show-current` devuelve ese nombre, `git merge-base --is-ancestor HEAD feature/c07-public-channel` confirma la base y `git status` muestra solo archivos de `frontend/src/features/public-booking/` y de este change; tras el merge de PR #3, rebasear desde `main` antes del PR de C-11
- [ ] 1.3 Crear la estructura de la feature y exponer su punto de montaje para las rutas del cliente `/reservar/{slug}` y `/mi-turno/{managementCode}`, sin editar `frontend/src/shared/` ni `frontend/src/main.ts`; verificación: test de enrutado con Vitest resuelve ambas rutas y `git diff --name-only` no incluye archivos fuera de la zona permitida; si el shell de C-08 no descubre el punto de montaje, reportar la precondición y pedir autorización antes de tocar otro archivo

## 2. Tipos y adaptadores del contrato de C-07

- [ ] 2.1 Definir tipos estrictos para catálogo, disponibilidad (`{ timezone, slots[{ startAt, endAt, startLocal, endLocal }] }`), reserva, autogestión, alternativas (`alternatives` con la misma forma de slot) y `ProblemDetail`, sin `any`; verificación: `tsc -b` pasa y un test comprueba que el modelo de alternativas admite de 0 a 3 slots con esa forma y que `Retry-After` es opcional
- [ ] 2.2 Implementar los adaptadores HTTP sobre el cliente de C-08 para los ocho endpoints exactos de C-07; verificación: tests con el cliente sustituido en el límite de la feature comprueban las rutas `GET /api/public/clinics/{slug}`, `/services`, `/professionals`, `/availability?serviceId=&professionalId=&from=&to=`, `POST /api/public/appointments`, `GET/POST /api/public/appointments/{managementCode}` y los sufijos `/cancel` y `/reschedule`, sin inventar rutas ni enviar `chairId`
- [ ] 2.3 Implementar la lectura del `ProblemDetail` en texto (`title`/`detail`) y de `Retry-After`; verificación: tests cubren `422` con detalle, `429` con `Retry-After: 30` y respuesta sin `detail`, devolviendo siempre un mensaje legible

## 3. Pasos 1 a 3: prestación, profesional y horario

- [ ] 3.1 Implementar la máquina de estados de los cinco pasos y la resolución del slug desde la URL, sin login; verificación: test de flujo avanza prestación → profesional → horario → datos → confirmación, permite retroceder y muestra el error textual para slug `no-existe` (`404`)
- [ ] 3.2 Renderizar prestaciones y profesionales desde `GET /api/public/services` y `GET /api/public/professionals`, con estados cargando, vacío y `404`; verificación: tests confirman que solo se muestran los registros devueltos y que no se completan opciones propias ni datos de staff
- [ ] 3.3 Renderizar horarios desde `GET /api/public/availability` leyendo `{ timezone, slots[{ startAt, endAt, startLocal, endLocal }] }`, con `startLocal`/`endLocal` (o formateando en `timezone`), sin asumir lista plana ni mostrar selector de sillón; verificación: tests cubren caso feliz, `slots: []`, `400` por rango mayor a 31 días y que una respuesta con campos extra de pacientes no los muestra ("sin datos de terceros")
- [ ] 3.4 Evidenciar el uso del contrato canónico de disponibilidad; verificación: test falla si el adaptador pide `GET /api/public/clinics/{slug}/availability` o cualquier otra ruta distinta de `GET /api/public/availability`

## 4. Pasos 4 y 5: datos, validación, confirmación y conflictos

- [ ] 4.1 Implementar validación en línea de nombre, DNI y al menos un contacto, con mensajes textuales y `aria-invalid`; verificación: tests cubren solo email, solo teléfono y sin contacto, con el texto "Revisá el campo marcado: falta un dato obligatorio." y Confirmar deshabilitado cuando falla
- [ ] 4.2 Enviar `POST /api/public/appointments` sin `chairId` y mostrar la pantalla de confirmación con el código de 10 caracteres, el aviso de una sola vez y la aclaración de que no se envía email; verificación: test de caso feliz confirma el cuerpo sin `chairId`, la presencia del código ficticio `K7R2M9Q4XZ` y las acciones consultar, cancelar y reprogramar; test borde confirma que al salir no se recupera el código automáticamente
- [ ] 4.3 Mostrar el conflicto `409` con hasta 3 `alternatives` devueltas por la API, cada una con forma `{ startAt, endAt, startLocal, endLocal }` y mostrando `startLocal`/`endLocal`, y con `alternatives: []` la opción "Volver a elegir horario"; verificación: tests de conflicto de horario cubren 3, 2 y 0 alternativas, validan esa forma de slot en cada una, usan la microcopy "Ese horario se acaba de ocupar. Elegí otro de los disponibles." y no inventan horarios
- [ ] 4.4 Mostrar errores `422` y `429` en texto claro cerca de la acción fallida, usando `Retry-After`; verificación: tests comprueban que el mensaje es visible como texto, que no depende solo del color y que el formulario conserva los datos ficticios cargados

## 5. Autogestión con código de gestión

- [ ] 5.1 Implementar la consulta con `GET /api/public/appointments/{managementCode}` sin login y mostrando solo ese turno; verificación: tests de caso feliz y de código inválido (`404`) comprueban el mensaje textual y que no se renderizan agenda completa ni datos de otros pacientes
- [ ] 5.2 Implementar la cancelación con `POST /api/public/appointments/{managementCode}/cancel` y sus estados; verificación: tests cubren caso feliz, `422` mostrando el `detail` del `ProblemDetail` o, si no viene, "Solo se puede cancelar hasta {N} h antes del turno." con N = `cancellationHours` de `GET /api/public/clinics/{slug}`, y el borde en el mínimo exacto decidido por el servidor; ningún componente ni test hardcodea 24 h
- [ ] 5.3 Implementar la reprogramación con `POST /api/public/appointments/{managementCode}/reschedule` usando un slot de `GET /api/public/availability`, sin `chairId`; verificación: tests confirman éxito con el mismo código, `409` con `alternatives` con forma `{ startAt, endAt, startLocal, endLocal }` mostradas desde `startLocal`/`endLocal` y turno original intacto, `422` por reprogramación fuera de plazo con el texto del `ProblemDetail` y el turno original intacto, y que el código sigue sirviendo para consultar, cancelar y reprogramar

## 6. Mobile, accesibilidad y verificación integral

- [ ] 6.1 Importar `design-system/tokens.css` en la feature, consumir solo variables `var(--...)`, y cumplir 390 px sin scroll horizontal, targets de 44×44 px, etiquetas asociadas, foco visible y `prefers-reduced-motion`; verificación: test de DOM a 390×844 confirma `scrollWidth` ≤ 390, un test de accesibilidad revisa etiquetas y `aria-invalid`, y una búsqueda en la feature no encuentra colores literales
- [ ] 6.2 Verificar el objetivo de reserva ≤ 60 s como tiempo humano; verificación: (a) test automático con datos ficticios confirma que el flujo tiene exactamente los cinco pasos, sin login, elección de sillón ni pantallas extra, y (b) medición manual cronometrada con una persona en 390 px desde la entrada por slug hasta la pantalla del código, registrada en la evidencia de C-11 con el tiempo obtenido y si cumple el objetivo
- [ ] 6.3 Ejecutar la suite completa y el build con datos ficticios; verificación: `npm test` y `npm run build` en `frontend/` terminan sin errores, los ejecuta el responsable y no se commitea sin autorización
- [ ] 6.4 Registrar la evidencia en la ficha C-11 de `CHANGES.md`; verificación: la ficha contiene una línea de evidencia con comandos, resultados, los cuatro tests pedidos (flujo móvil completo, conflicto de horario, cancelación con código y sin datos de terceros) y la verificación visual manual contra `design.md` §Pantallas, sin mockups generados

## Workflow follow-up

- No commitear, pushear ni abrir PR sin autorización explícita; una rama por ficha y PR chico, sin co-autoría de IA.
- Archivar el change con `openspec archive` después de la revisión; verificar el resultado archivado.
- Mantener la política `system-and-mockups` del proyecto intacta: el skip de mockups es solo de este change y no habilita omitirlos en otros.
