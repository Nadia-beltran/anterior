# Preguntas Abiertas

## Inconsistencias detectadas

### IN-01 — Tamaño del grupo: 5 integrantes vs. máximo 3 del documento
**Documento del trabajo dice:** "Individual o en grupo de hasta 3 integrantes".
**El grupo definió:** 5 integrantes.
**Impacto:** la entrega podría quedar fuera de consigna y perder puntos por organización.
**Resolución propuesta:** confirmar por escrito con el docente; si no lo autoriza, dividir en dos grupos o reducir a 3.

### IN-02 — Seña online vs. restricción de no usar servicios pagos
**Discovery dice:** caso de uso "cobro de seña online" marcado como necesario.
**Restricciones dicen:** sin servicios pagos y sin Mercado Pago.
**Impacto:** el MVP no podría cumplir un caso de uso que él mismo declaró necesario.
**Resolución propuesta (confirmada):** la seña se registra manualmente en recepción; el cobro online queda post-MVP (DD-05).

### IN-03 — WhatsApp como integración vs. servicio pago de Meta
**Discovery dice:** WhatsApp Business API entre las integraciones del MVP.
**Restricción dice:** sin servicios pagos.
**Impacto:** no se puede enviar WhatsApp real.
**Resolución propuesta (confirmada):** `NotificationPort` con adaptador simulado; email es el canal activo (DD-04).

### IN-04 — Stack Spring Boot vs. entorno sin JDK
**Documento/knowledge-base dice:** backend Spring Boot con Gradle.
**Entorno dice:** `java`, `javac` y `gradle` no están instalados.
**Impacto:** el change no compila ni corre tests hasta instalar JDK 17+.
**Resolución propuesta:** instalar JDK 17 (o 21) antes de la fase Apply; usar Gradle wrapper.

### IN-05 — MVP amplio vs. un único change
**Discovery dice:** seis casos de uso imprescindibles.
**Documento del trabajo dice:** un solo change completo.
**Impacto:** confundir "alcance del producto" con "alcance de la entrega".
**Resolución propuesta:** el MVP describe el producto; la entrega implementa un change: crear turno sin solapamiento (DD-08).

### IN-06 — Ranking del Discovery vs. alcance del MVP
**Informe dice:** ClinIA lidera la matriz por trazabilidad regulatoria (ReNaPDiS, PUCO, ARCA).
**MVP dice:** esas funciones quedan fuera de alcance.
**Impacto:** el producto nuevo no compite en el eje donde el líder es fuerte.
**Resolución propuesta:** competir por confiabilidad de agenda y transparencia, no por cumplimiento regulatorio; asumirlo explícitamente en la reflexión.

## Preguntas abiertas (priorizadas)

| Prioridad | Pregunta | Bloquea | Decisor |
|---|---|---|---|
| Alta | ¿El sillón es un recurso compartido o asignado a un profesional? (Q-03) | Modelo de datos y Propose | Product Owner |
| Alta | ¿El MVP permite sobreturnos o los bloquea? (RN-AG-09) | Reglas de agenda | Product Owner |
| Alta | ¿Cómo se resuelve la concurrencia: bloqueo optimista, pesimista o ambos? | Implementación del change | Equipo técnico |
| Alta | ¿El grupo de 5 está autorizado? (IN-01) | Entrega | Docente |
| Alta | ¿Quién instala el JDK y en qué máquina? (IN-04) | Apply | Equipo técnico |
| Media | ¿Qué se hace con un turno cuando el paciente no asiste: se marca, se cobra o se libera? | Flujo de estados | Product Owner |
| Media | ¿La seña es obligatoria para confirmar un turno o solo registro contable? | Reglas de cobro | Product Owner |
| Media | ¿La reserva pública exige DNI o admite extranjeros sin DNI? | Validación de pacientes | Product Owner |
| Media | ¿La cancelación con menos de 24 h se bloquea o se permite con penalidad? | RN-AG-08 | Product Owner |
| Media | ¿Qué datos mínimos exige la ficha clínica sin caer en historia clínica completa? | Modelo clínico | Odontólogo responsable |
| Media | ¿Se conservan turnos cancelados para reportes? ¿Por cuánto tiempo? | Modelo y auditoría | Product Owner |
| Baja | ¿El recordatorio de 24 h y 2 h es fijo o configurable? | Job de recordatorios | Odontólogo (dueño) |
| Baja | ¿Hace falta exportar datos de pacientes (CSV/PDF)? | Post-MVP | Product Owner |
| Baja | ¿El sistema debe manejar feriados nacionales automáticamente? | Bloqueos | Odontólogo (dueño) |
| Baja | ¿Cómo se resuelve la Etapa 7 (Engram) sin el CLI instalado? | Entrega | Docente / equipo |

## Puntos “No evidenciado” del Discovery a resolver

Estos datos quedaron sin respaldo público en la investigación y deben verificarse antes de cerrar el informe (ver `docs/discovery/informe-discovery.md`).

| # | Dato no evidenciado | Fuente a verificar | Impacto |
|---|---|---|---|
| NE-01 | Precio de AgendaPro Argentina y si tiene módulo dental | `agendapro.com/ar` | Cambia la competitividad de la franja baja |
| NE-02 | Precio de Doctoralia Argentina por profesional | `pro.doctoralia.com/ar/precio` | Define costo de adquisición del canal |
| NE-03 | Planes de Reservo Argentina en pesos | `reservo.com.ar/precios/` | Presión de precio en la franja 15–30k |
| NE-04 | Tarifa de Dentalink AR y alcance del Contact Center IA | `softwaredentalink.com/ar/planes` | Fija techo de precio del mercado |
| NE-05 | Precio de lista de DentalHub y OdontoSuite (descuentos de lanzamiento) | `dentalhub.com.ar/precios`, `odontosuite.com.ar` | Distorsiona la comparación de precios |
| NE-06 | Existencia de distribuidor argentino de Eaglesoft | `eaglesoft.net` (sin respuesta) | Única fila del informe sin evidencia |
| NE-07 | Vigencia del ReNaPDiS N.º 248 de ClinIA | Listado oficial del Ministerio de Salud | Sostiene el diferencial regulatorio |
| NE-08 | Estado de la inscripción ReNaPDiS de DentalCore (“en trámite”) | Sitio de DentalCore + listado oficial | Afecta su posición regulatoria |

## Decisiones pendientes fuera de la fundación

| Tema | Cuándo se decide |
|---|---|
| Pasarela de pago | Post-MVP |
| Proveedor de WhatsApp | Al activar el canal |
| Estrategia de despliegue (hosting) | Antes de Apply |
| Política de retención de datos clínicos | Antes de producción |
| Plan de pruebas con usuarios reales (datos ficticios) | Después del change |

---

## Resoluciones (2026-11-24)

Las siguientes preguntas abiertas quedaron resueltas por decision del equipo/product owner. Las respuestas son contrato para los changes que dependen de ellas.

### Prioridad Alta

| Pregunta | Resolucion |
|---|---|
| Q-03 - El sillon es recurso compartido o asignado? | **Asignado**: cada profesional tiene sillon(es) fijo(s); la disponibilidad se valida por profesional. |
| RN-AG-09 - El MVP permite sobreturnos? | **Bloquear**: no se permite solapamiento; un turno que empieza cuando termina otro si se acepta (borde abierto, RN-AG-03). |
| Concurrencia ante dos reservas simultaneas | **Optimista + constraint DB** (doble defensa, DD-06): bloqueo optimista (version) en la aplicacion y EXCLUDE USING gist en Postgres. |
| IN-01 - El grupo de 5 esta autorizado? | **Si, se continua con 5 integrantes** (m1...m5 segun .active-stack/team.json). |
| IN-04 - Quien instala el JDK y Docker? | **JDK 26 y Docker instalados** en la maquina de desarrollo. El build usa --release 17; los tests de integracion corren con Testcontainers sobre Docker. |

### Prioridad Media

| Pregunta | Resolucion |
|---|---|
| Turno cuando el paciente no asiste | **Marcar NO_SHOW y no liberar** el horario (alineado con C-05). |
| La sena es obligatoria? | **Solo registro contable** (no obligatoria para confirmar; alineado con DD-05). |
| Reserva publica: exige DNI? | **Solo DNI** (validacion argentina; extranjeros sin DNI quedan fuera del MVP). |
| Cancelacion con menos de 24 h | **Bloquear** (alineado con RN-AG-08). |
| Datos minimos de la ficha clinica | **Solo datos basicos** (nombre, DNI, contacto); la parte clinica queda post-MVP. |
| Se conservan turnos cancelados? | **Si, conservar** para auditoria/reportes. |

### Prioridad Baja

| Pregunta | Resolucion |
|---|---|
| Recordatorio de 24 h y 2 h | **Fijo** (no configurable en el MVP). |
| Exportar datos de pacientes (CSV/PDF) | **No en MVP** (post-MVP). |
| Feriados nacionales automaticos | **No, manual**: se cargan como bloqueos de agenda. |
| Etapa 7 (Engram) sin CLI | **Omitir en esta entrega**: se documenta como limitacion. |

### Inconsistencias ya confirmadas (sin cambios)

- IN-02 (sena online vs. sin servicios pagos): confirmada - sena manual en recepcion; cobro online post-MVP (DD-05).
- IN-03 (WhatsApp vs. servicio pago): confirmada - NotificationPort con adaptador simulado; email es el canal activo (DD-04).
- IN-05 (MVP amplio vs. un solo change): confirmada - la entrega implementa un unico change (C-04); el MVP describe el producto.
- IN-06 (ranking del Discovery): confirmada - se compite por confiabilidad de agenda y transparencia.

### Datos no evidenciados del Discovery (NE-01...NE-08)

Quedan como **pendientes de verificacion** (precios de competidores, vigencia ReNaPDiS, distribuidor Eaglesoft). No bloquean la implementacion del MVP; se resuelven al cerrar el informe de discovery.
