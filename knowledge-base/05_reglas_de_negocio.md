# Reglas de Negocio

Cada regla tiene un código `RN-{DOMINIO}-{NN}` para trazabilidad con funcionalidades, flujos y tests.

## Dominio: Agenda (RN-AG)

- **RN-AG-01 — Sin solapamiento por profesional.** Dos turnos activos del mismo profesional no pueden superponerse en el tiempo. Un turno está activo si su estado es `SCHEDULED`, `CONFIRMED` o `IN_PROGRESS`.
  _Justificación:_ es el riesgo principal identificado en el Discovery.
- **RN-AG-02 — Sin solapamiento por sillón.** Dos turnos activos no pueden ocupar el mismo sillón en el mismo intervalo, aunque sean profesionales distintos.
- **RN-AG-03 — Borde abierto.** Un turno que empieza exactamente cuando termina otro **no** es solapamiento. La comparación es `nuevoStart < existenteEnd && nuevoEnd > existenteStart`.
- **RN-AG-04 — Duración variable.** `endAt = startAt + service.durationMinutes`. No existen bloques fijos de 30 minutos.
- **RN-AG-05 — Disponibilidad dentro del horario de trabajo.** Un turno solo puede crearse dentro de un `WorkingHours` del profesional, salvo sobreturno explícito (ver RN-AG-09).
- **RN-AG-06 — Bloqueos.** Un turno no puede superponerse con un `ScheduleBlock` que afecte a su profesional o a su sillón.
- **RN-AG-07 — Liberación atómica al reprogramar.** Al mover un turno, el intervalo anterior se libera y el nuevo se ocupa en la misma transacción. Si el nuevo horario falla, no se libera el anterior.
- **RN-AG-08 — Antelación mínima de cancelación.** Un turno no puede cancelarse si faltan menos de `clinic.cancellationHours` horas (24 por defecto). El odontólogo (dueño) puede modificarlo.
- **RN-AG-09 — Sobreturnos.** En el MVP **no** se permiten sobreturnos: todo turno debe respetar RN-AG-01 y RN-AG-02. (Pendiente de confirmación, ver `10_preguntas_abiertas.md`.)
- **RN-AG-10 — No se cancela un turno iniciado.** Un turno en estado `IN_PROGRESS` o `COMPLETED` no puede cancelarse.
- **RN-AG-11 — Concurrencia.** Dos solicitudes simultáneas para el mismo intervalo: solo una se confirma. La otra recibe `409 Conflict`. Se resuelve con bloqueo optimista (`version`) más una restricción de exclusión en base de datos.
- **RN-AG-12 — Zona horaria.** Todas las fechas se persisten en UTC (`timestamptz`) y se muestran en `clinic.timezone`.

## Dominio: Turnos (RN-TU)

- **RN-TU-01 — Estados y transiciones.** `SCHEDULED → CONFIRMED → IN_PROGRESS → COMPLETED`; desde `SCHEDULED` o `CONFIRMED` se puede pasar a `CANCELLED` o `NO_SHOW`. `COMPLETED` y `CANCELLED` son finales.
- **RN-TU-02 — Datos mínimos del paciente.** Para crear un turno se exigen nombre, DNI y un canal de contacto (teléfono o email). Sin contacto no hay recordatorio y el turno no se crea desde el canal público.
- **RN-TU-03 — Turno en el pasado.** No se crea un turno con `startAt` anterior al instante de la solicitud.
- **RN-TU-04 — Origen registrado.** Todo turno guarda si nació por `PUBLIC` o por `RECEPTION`, y el usuario que lo creó cuando aplica.
- **RN-TU-05 — Reprogramación registra motivo.** Toda reprogramación o cancelación deja un `AuditEvent` con estado anterior y posterior.
- **RN-TU-06 — Un turno, un servicio.** El MVP no permite combinar prestaciones en un mismo turno; si se necesitan dos, se crean dos turnos consecutivos.

## Dominio: Pacientes (RN-PA)

- **RN-PA-01 — DNI único por consultorio.** No se duplican pacientes con el mismo DNI en la misma clínica.
- **RN-PA-02 — Datos mínimos.** DNI, nombre completo y al menos un contacto.
- **RN-PA-03 — Datos ficticios en desarrollo.** Prohibido usar datos reales de pacientes en seeds, tests, capturas y documentación (ver RN-GL-01).

## Dominio: Clínica (RN-CL)

- **RN-CL-01 — Acceso a ficha clínica.** Solo el odontólogo (dueño) accede a la ficha clínica (edición y lectura). Recepción no edita contenido clínico.
- **RN-CL-02 — Odontograma en notación FDI.** `toothNumber` entre 11 y 85; una condición por pieza y superficie.
- **RN-CL-03 — Trazabilidad de la ficha.** Toda modificación de `ClinicalRecord` registra `updatedBy` y `updatedAt`.
- **RN-CL-04 — Ficha mínima.** El MVP no incluye receta electrónica, imágenes ni firma digital.

## Dominio: Cobros (RN-CO)

- **RN-CO-01 — Seña manual.** La seña se registra en recepción o por el odontólogo (dueño) con importe y medio de pago. No hay pasarela online.
- **RN-CO-02 — Importe positivo.** `amount > 0`.
- **RN-CO-03 — Una seña requiere turno existente** y no puede registrarse sobre un turno cancelado.
- **RN-CO-04 — La seña no bloquea el turno.** Su ausencia no impide reservar; es un registro contable en el MVP.

## Dominio: Autenticación y acceso (RN-AU)

- **RN-AU-01 — Staff autenticado.** Toda ruta de staff exige JWT válido.
- **RN-AU-02 — Roles.** El rol determina el acceso según la matriz RBAC de `03_actores_y_roles.md`.
- **RN-AU-03 — Odontólogo acotado.** Solo opera sobre turnos donde es el profesional asignado.
- **RN-AU-04 — Contraseñas.** Hash `bcrypt`; nunca se persiste ni se loguea la contraseña en claro.
- **RN-AU-05 — Rate limiting público.** Las rutas públicas limitan solicitudes por IP para evitar creación masiva de turnos.

## Dominio: Excepciones globales (RN-GL)

- **RN-GL-01 — Datos ficticios.** Ningún dato real de paciente en el repositorio, seeds, tests, capturas o documentación.
- **RN-GL-02 — Sin secretos versionados.** Credenciales, tokens y claves solo por variables de entorno.
- **RN-GL-03 — Errores de negocio explícitos.** Una regla incumplida devuelve `422` (regla de negocio) o `409` (conflicto de concurrencia), nunca `500`.
- **RN-GL-04 — Mensajería desacoplada.** El dominio no conoce el canal; depende de `NotificationPort`.
- **RN-GL-05 — Privacidad.** La disponibilidad pública no expone nombres ni datos de pacientes.

## Matriz de trazabilidad regla → test

| Regla | Test obligatorio |
|---|---|
| RN-AG-01 | Crear turno superpuesto del mismo profesional → rechazo |
| RN-AG-02 | Crear turno superpuesto en el mismo sillón → rechazo |
| RN-AG-03 | Turno que empieza al terminar otro → aceptado |
| RN-AG-07 | Reprogramación fallida no libera el horario original |
| RN-AG-08 | Cancelación dentro de las 24 h → rechazo |
| RN-AG-11 | Dos reservas concurrentes → una sola confirmada |
| RN-TU-01 | Transición inválida (`CANCELLED → COMPLETED`) → rechazo |
| RN-PA-01 | DNI duplicado en la misma clínica → rechazo |
| RN-CO-01 | Registrar seña sin pasarela → aceptado y auditado |
