# Flujos Principales

## Flujo 1: Crear un turno sin solapamiento (flujo núcleo)

**Disparador:** recepción confirma un horario, o el paciente completa la reserva pública.
**Actor:** recepción o paciente.
**Reglas:** RN-AG-01, RN-AG-02, RN-AG-03, RN-AG-04, RN-AG-05, RN-AG-06, RN-AG-11.

**Pasos:**

1. El cliente envía `POST /api/appointments` (o `/api/public/appointments`) con `patientId`/datos, `serviceId`, `professionalId`, `chairId`, `startAt`.
2. El controlador valida el contrato (campos, formato, zona horaria) y responde `400` si es inválido.
3. El caso de uso calcula `endAt = startAt + service.durationMinutes` (RN-AG-04).
4. Verifica que `startAt` no esté en el pasado (RN-TU-03).
5. Verifica que el intervalo caiga dentro de `WorkingHours` del profesional (RN-AG-05).
6. Verifica que no se superponga con `ScheduleBlock` del profesional o del sillón (RN-AG-06).
7. Consulta turnos activos del profesional y del sillón en el intervalo:
   `existing.startAt < nuevo.endAt AND existing.endAt > nuevo.startAt` (RN-AG-03).
8. Si hay superposición, responde `409` o `422` con el conflicto y alternativas.
9. Si no hay, persiste el turno con `status = SCHEDULED` y su `origin`.
10. Registra `AuditEvent` (`CREATE`).
11. Si el origen es `PUBLIC`, programa los recordatorios y devuelve el código de gestión.
12. Responde `201` con el turno.

**Diagrama de secuencia:**

```
Frontend → API → AppointmentService → AgendaPolicy → AppointmentRepository → DB
                                      ↑                     │
                                      └── reglas RN-AG ─────┘
API ← 201/409 ← AppointmentService ← DB
```

**Casos de error:**

| Caso | Respuesta | Manejo |
|---|---|---|
| Datos inválidos | `400` | Mensaje por campo |
| Turno en el pasado | `422` | Rechazo, sin persistir |
| Fuera del horario de trabajo | `422` | Ofrecer horarios válidos |
| Superposición con turno | `409` | Devolver conflicto y alternativas |
| Superposición con bloqueo | `422` | Informar el bloqueo |
| Dos reservas simultáneas | Una `201`, otra `409` | Reintento con horarios actualizados |

---

## Flujo 2: Reserva pública del paciente

**Disparador:** el paciente abre el enlace público.
**Actor:** paciente sin cuenta.
**Reglas:** RN-GL-05, RN-AU-05, RN-TU-02.

**Pasos:**

1. `GET /api/public/clinics/{slug}` devuelve nombre, zona horaria y prestaciones visibles.
2. El paciente elige prestación y profesional.
3. `GET /api/public/availability?serviceId=&professionalId=&from=&to=` devuelve solo rangos libres.
4. El paciente elige un horario y completa nombre, DNI y contacto.
5. El sistema crea el paciente si no existe (por DNI) o lo reutiliza.
6. Se ejecuta el Flujo 1 con `origin = PUBLIC`.
7. Se responde con el código de gestión y se envía email de confirmación.
8. El paciente puede volver con el código para cancelar o reprogramar (Flujo 4).

**Casos de error:**

| Caso | Respuesta |
|---|---|
| Horario tomado entre el paso 3 y el 6 | `409` + horarios alternativos |
| DNI con datos incompatibles | `422` + instrucción de contactar al consultorio |
| Abuso de solicitudes | `429` por rate limit |

---

## Flujo 3: Reprogramación con liberación atómica

**Disparador:** recepción mueve un turno.
**Reglas:** RN-AG-07, RN-TU-05.

**Pasos:**

1. `POST /api/appointments/{id}/reschedule` con `newStartAt`, `professionalId`, `chairId`.
2. Se abre una transacción.
3. Se valida el nuevo intervalo con todas las reglas de agenda.
4. Si falla: rollback; el turno original queda intacto.
5. Si pasa: se actualizan `startAt`, `endAt`, profesional y sillón en una sola operación.
6. Se registra `AuditEvent` (`RESCHEDULE`) con `before` y `after`.
7. Se reprograman los recordatorios.
8. Commit y `200`.

**Garantía:** no existe un estado intermedio donde el horario viejo esté libre y el nuevo ocupado, ni al revés.

---

## Flujo 4: Cancelación

**Disparador:** paciente con código o recepción.
**Reglas:** RN-AG-08, RN-AG-10, RN-TU-01, RN-TU-05.

**Pasos:**

1. `POST /api/appointments/{id}/cancel` con `reason`.
2. Se verifica que el turno no esté `IN_PROGRESS` ni `COMPLETED` (RN-AG-10).
3. Se calcula la antelación respecto de `clinic.cancellationHours` (RN-AG-08).
4. Si no cumple, `422` con el mínimo exigido.
5. Si cumple, `status = CANCELLED`, se libera el horario y se cancelan recordatorios pendientes.
6. Se registra `AuditEvent` (`CANCEL`) y se envía email de confirmación.

---

## Flujo 5: Recordatorio automático

**Disparador:** job programado cada 15 minutos.
**Reglas:** RN-GL-04.

**Pasos:**

1. El job busca turnos `SCHEDULED` o `CONFIRMED` que caigan en la ventana de 24 h o 2 h.
2. Verifica que no exista un envío previo para esa ventana.
3. Invoca `NotificationPort.send(...)` con la plantilla correspondiente.
4. El adaptador de email envía; el de WhatsApp simulado registra y no envía.
5. Registra el resultado (`SENT`, `FAILED`, `SKIPPED`).
6. Un fallo se reintenta con backoff; no bloquea la agenda.

---

## Flujo 6: Registro de seña

**Disparador:** el paciente deja una seña en el mostrador.
**Reglas:** RN-CO-01, RN-CO-02, RN-CO-03.

**Pasos:**

1. Recepción abre el turno y elige "Registrar seña".
2. Ingresa importe, medio (`CASH`, `TRANSFER`, `CARD`) y nota opcional.
3. El sistema valida que el turno exista y no esté cancelado.
4. Persiste `Deposit` con `registeredBy` y `registeredAt`.
5. Registra `AuditEvent` (`UPDATE` sobre el turno).
6. Muestra el total de señas del turno.

---

## Flujo 7: Atención con ficha clínica

**Disparador:** el odontólogo abre su agenda del día.
**Reglas:** RN-CL-01, RN-CL-03, RN-AU-03.

**Pasos:**

1. El odontólogo ve solo sus turnos.
2. Al abrir uno, el sistema carga paciente, ficha y odontograma.
3. Si no hay ficha, se crea vacía al primer guardado.
4. El odontólogo registra anamnesis, alergias y condiciones por pieza.
5. Cada guardado actualiza `updatedBy` y `updatedAt`.
6. Recepción puede leer la ficha desde el turno, sin botón de edición.

---

## Flujo 8: Login de staff

**Disparador:** un usuario del consultorio abre la aplicación.
**Reglas:** RN-AU-01, RN-AU-04.

**Pasos:**

1. `POST /api/auth/login` con email y contraseña.
2. Se compara el hash `bcrypt`.
3. Si es correcto, se emiten access token (15 min) y refresh token (7 días).
4. El frontend guarda el access token en memoria y el refresh en cookie `HttpOnly`.
5. Cada request de staff adjunta `Authorization: Bearer <token>`.
6. El filtro de seguridad resuelve rol y clínica; si el token expiró, se renueva con el refresh.
7. Un login fallido repetido se limita por rate limit.
