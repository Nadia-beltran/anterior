# Funcionalidades

Organizadas por épica y por historia de usuario. Cada historia referencia sus reglas.

## Épica 1: Agenda del consultorio

### US-001 — Ver la agenda diaria y semanal
**Como** recepción
**Quiero** ver la agenda en vistas diaria y semanal, filtrada por profesional y sillón
**Para** coordinar el día sin planillas paralelas

**Criterios de aceptación:**
- [ ] CA-1: la vista diaria muestra todos los turnos activos con hora, paciente, prestación, profesional y sillón.
- [ ] CA-2: la vista semanal agrupa por profesional y permite cambiar de semana.
- [ ] CA-3: cada turno muestra su color según el profesional.
- [ ] CA-4: los turnos cancelados no se muestran por defecto y pueden mostrarse con un filtro.

**Reglas relacionadas:** RN-AG-01, RN-AG-02, RN-AG-12

### US-002 — Configurar profesionales, sillones y prestaciones
**Como** odontólogo (dueño del consultorio)
**Quiero** dar de alta profesionales, sillones y prestaciones con su duración
**Para** que la agenda refleje los recursos reales del consultorio

**Criterios de aceptación:**
- [ ] CA-1: una prestación exige nombre y duración entre 5 y 480 minutos.
- [ ] CA-2: no se pueden duplicar nombres de sillón dentro de una clínica.
- [ ] CA-3: desactivar un profesional no borra sus turnos históricos.
- [ ] CA-4: se pueden definir horarios de trabajo por día de la semana.

**Reglas relacionadas:** RN-AG-04, RN-AG-05

### US-003 — Bloquear horarios por ausencia o feriado
**Como** odontólogo (dueño del consultorio)
**Quiero** bloquear rangos de la agenda por profesional o por consultorio
**Para** que no se reserven turnos en días no laborables

**Criterios de aceptación:**
- [ ] CA-1: un bloqueo tiene inicio, fin y motivo.
- [ ] CA-2: un bloqueo impide crear turnos que se superpongan (RN-AG-06).
- [ ] CA-3: si un bloqueo afecta turnos existentes, el sistema los lista antes de confirmar.

**Reglas relacionadas:** RN-AG-06

## Épica 2: Turnos

### US-004 — Crear un turno desde recepción
**Como** recepción
**Quiero** crear un turno eligiendo paciente, prestación, profesional, sillón y horario
**Para** dejar registrada la reserva en el momento

**Criterios de aceptación:**
- [ ] CA-1: el sistema valida solapamiento por profesional y por sillón antes de guardar.
- [ ] CA-2: la duración se toma de la prestación y no se puede editar libremente.
- [ ] CA-3: si el horario está ocupado, muestra el conflicto y no guarda.
- [ ] CA-4: el turno registra origen `RECEPTION` y el usuario que lo creó.
- [ ] CA-5: no se permite un turno en el pasado.

**Reglas relacionadas:** RN-AG-01, RN-AG-02, RN-AG-04, RN-TU-03, RN-TU-04

### US-005 — Reprogramar un turno
**Como** recepción u odontólogo
**Quiero** mover un turno a otro horario o profesional
**Para** resolver un imprevisto sin perder al paciente

**Criterios de aceptación:**
- [ ] CA-1: el nuevo horario se valida con las mismas reglas que la creación.
- [ ] CA-2: si la validación falla, el turno original queda intacto (RN-AG-07).
- [ ] CA-3: si la validación pasa, el horario anterior queda libre y el nuevo ocupado en la misma transacción.
- [ ] CA-4: se registra un `AuditEvent` con estado anterior y posterior.

**Reglas relacionadas:** RN-AG-07, RN-TU-05

### US-006 — Cancelar un turno
**Como** recepción
**Quiero** cancelar un turno con motivo
**Para** liberar el horario y dejar trazabilidad

**Criterios de aceptación:**
- [ ] CA-1: la cancelación respeta la antelación mínima configurada (RN-AG-08).
- [ ] CA-2: un turno `IN_PROGRESS` o `COMPLETED` no se puede cancelar (RN-AG-10).
- [ ] CA-3: el horario queda libre inmediatamente.
- [ ] CA-4: se registra motivo y auditoría.

**Reglas relacionadas:** RN-AG-08, RN-AG-10, RN-TU-05

### US-007 — Marcar asistencia o ausencia
**Como** recepción u odontólogo
**Quiero** marcar un turno como `CONFIRMED`, `IN_PROGRESS`, `COMPLETED` o `NO_SHOW`
**Para** que la agenda refleje la realidad del día

**Criterios de aceptación:**
- [ ] CA-1: solo se permiten transiciones válidas (RN-TU-01).
- [ ] CA-2: `COMPLETED` y `CANCELLED` son estados finales.
- [ ] CA-3: cada cambio de estado se audita.

**Reglas relacionadas:** RN-TU-01, RN-TU-05

## Épica 3: Reserva pública

### US-008 — Reservar un turno desde el enlace público
**Como** paciente
**Quiero** elegir prestación, profesional y horario y dejar mis datos
**Para** conseguir turno sin llamar

**Criterios de aceptación:**
- [ ] CA-1: el flujo funciona en mobile y no requiere instalar app ni crear cuenta.
- [ ] CA-2: solo se ofrecen horarios realmente disponibles según RN-AG-01, 02, 05 y 06.
- [ ] CA-3: se exigen nombre, DNI y al menos un contacto (RN-TU-02).
- [ ] CA-4: si el horario se ocupa durante el flujo, se informa y se ofrecen alternativas (RN-AG-11).
- [ ] CA-5: la respuesta no expone datos de otros pacientes.

**Reglas relacionadas:** RN-AG-01, RN-AG-02, RN-AG-11, RN-TU-02, RN-GL-05

### US-009 — Gestionar el turno con un código
**Como** paciente
**Quiero** consultar, cancelar o reprogramar mi turno con el código recibido
**Para** no depender de llamar al consultorio

**Criterios de aceptación:**
- [ ] CA-1: el código de gestión es único y no adivinable.
- [ ] CA-2: la cancelación respeta la antelación mínima (RN-AG-08).
- [ ] CA-3: al cancelar, el horario queda libre.

**Reglas relacionadas:** RN-AG-08, RN-AG-11

## Épica 4: Recordatorios

### US-010 — Enviar recordatorios por email
**Como** odontólogo (dueño del consultorio)
**Quiero** que el sistema envíe un recordatorio por email antes del turno
**Para** reducir ausencias

**Criterios de aceptación:**
- [ ] CA-1: el recordatorio se envía a las 24 h y a las 2 h antes del turno.
- [ ] CA-2: si el turno se cancela, no se envía.
- [ ] CA-3: el envío queda registrado (enviado, fallido, omitido).
- [ ] CA-4: el canal se resuelve por `NotificationPort`; un fallo de email no rompe la agenda.

**Reglas relacionadas:** RN-GL-04

## Épica 5: Ficha clínica

### US-011 — Consultar la ficha del paciente al abrir el turno
**Como** odontólogo
**Quiero** ver anamnesis, alergias y odontograma del paciente
**Para** atender con contexto

**Criterios de aceptación:**
- [ ] CA-1: la ficha se abre desde el turno en un clic.
- [ ] CA-2: recepción puede leerla pero no editarla (RN-CL-01).
- [ ] CA-3: toda edición registra usuario y fecha (RN-CL-03).

**Reglas relacionadas:** RN-CL-01, RN-CL-03

### US-012 — Cargar el odontograma básico
**Como** odontólogo
**Quiero** registrar la condición de cada pieza y superficie
**Para** dejar evolución clínica mínima

**Criterios de aceptación:**
- [ ] CA-1: la notación es FDI (11–85).
- [ ] CA-2: cada pieza admite una condición por superficie.
- [ ] CA-3: el odontograma se guarda por paciente, no por turno.

**Reglas relacionadas:** RN-CL-02

## Épica 6: Cobros

### US-013 — Registrar la seña cobrada
**Como** recepción
**Quiero** registrar el importe y medio de pago de la seña
**Para** dejar trazabilidad del cobro en el mostrador

**Criterios de aceptación:**
- [ ] CA-1: el importe es mayor a cero.
- [ ] CA-2: no se registra seña sobre un turno cancelado.
- [ ] CA-3: queda registrado quién y cuándo la cargó.
- [ ] CA-4: no hay pasarela de pago online en el MVP.

**Reglas relacionadas:** RN-CO-01, RN-CO-02, RN-CO-03

## Épica 7: Configuración y auditoría (odontólogo/dueño)

### US-014 — Consultar la auditoría de turnos
**Como** odontólogo (dueño del consultorio)
**Quiero** ver quién creó, movió o canceló cada turno
**Para** resolver reclamos con evidencia

**Criterios de aceptación:**
- [ ] CA-1: se puede filtrar por entidad y rango de fechas.
- [ ] CA-2: cada evento guarda actor, acción, antes y después.
- [ ] CA-3: solo el odontólogo (dueño) accede.

**Reglas relacionadas:** RN-TU-05, RN-AU-02

### US-015 — Ver ocupación por profesional y sillón
**Como** odontólogo (dueño del consultorio)
**Quiero** ver la ocupación de la agenda en un rango de fechas
**Para** detectar horas muertas

**Criterios de aceptación:**
- [ ] CA-1: porcentaje de ocupación por profesional y por sillón.
- [ ] CA-2: excluye turnos cancelados.
- [ ] CA-3: no muestra datos personales de pacientes en la exportación.

**Reglas relacionadas:** RN-GL-05

## Resumen por épica

| Épica | Historias | Estado MVP |
|---|---|---|
| Agenda del consultorio | US-001 a US-003 | Imprescindible |
| Turnos | US-004 a US-007 | Imprescindible |
| Reserva pública | US-008 a US-009 | Imprescindible |
| Recordatorios | US-010 | Post-MVP (fuera de alcance del MVP consolidado) |
| Ficha clínica | US-011 a US-012 | Post-MVP (fuera de alcance del MVP consolidado) |
| Cobros | US-013 | Post-MVP (fuera de alcance del MVP consolidado) |
| Configuración y auditoría (odontólogo/dueño) | US-014 | Imprescindible (US-015 post-MVP) |
