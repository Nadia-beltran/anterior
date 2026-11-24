# Discovery — Sistema de turnos y agenda para consultorios odontológicos

**Proyecto:** `turnos-odontologia`
**Fecha:** 2026-11-23
**Fase:** Discovery (discovery-research)
**Insumo:** `docs/discovery/research-crudo.md` (28 sistemas relevados, fuentes con fecha)
**Entregable de mercado:** `docs/discovery/informe-discovery.md` (secciones A–D + verificación de fuentes)

---

## 1. Problema que resuelve

Los consultorios odontológicos chicos de Argentina (uno a tres sillones, dueño que además atiende) coordinan sus turnos por WhatsApp, teléfono y planillas. Ese esquema produce cuatro pérdidas concretas: turnos superpuestos entre profesional y sillón, ausencias sin aviso, horas muertas que nadie recupera y pacientes que no vuelven porque nadie los contacta.

El producto no intenta reemplazar un sistema clínico completo: resuelve **agenda y turnos** con reglas verificables, y suma una ficha clínica mínima con odontograma para que el turno tenga contexto.

## 2. Usuarios y roles

| Rol | Verbo principal | Qué necesita |
|---|---|---|
| Paciente | Reservar | Pedir, confirmar, reprogramar o cancelar un turno sin llamar |
| Recepción / secretaria | Coordinar | Ver la agenda del día, registrar llegadas, cobrar señas, mover turnos |
| Odontólogo | Atender | Ver su agenda, consultar la ficha y el odontograma del paciente |
| Administrador | Configurar | Definir profesionales, sillones, prestaciones, duraciones y reportes |

## 3. Casos de uso principales

1. **Como paciente**, quiero reservar un turno online eligiendo profesional, prestación y horario, para no tener que llamar y no pisar otro turno.
2. **Como recepción**, quiero reprogramar o cancelar un turno liberando el horario anterior en la misma operación, para no dejar huecos ni duplicados.
3. **Como administrador**, quiero que el sistema impida solapamientos por profesional y por sillón, para que la agenda sea confiable.
4. **Como odontólogo**, quiero ver la ficha y el odontograma del paciente al abrir el turno, para atender con contexto.
5. **Como recepción**, quiero registrar la seña cobrada en el mostrador, para dejar trazabilidad del pago.
6. **Como sistema**, quiero enviar recordatorios por email antes del turno, para reducir ausencias.

## 4. Competidores y soluciones existentes

Se relevaron 28 sistemas con fuentes oficiales y fecha de consulta. El detalle completo, la tabla comparativa y la matriz de puntuación están en `docs/discovery/informe-discovery.md`.

Síntesis del mercado argentino:

| Producto | Precio publicado | Posición |
|---|---|---|
| ClinIA (OdontoClinIA) | Cotización; USD 0 por usuario | Trazabilidad regulatoria (ReNaPDiS 248, PUCO, ARCA, HL7 FHIR) |
| DentalCore | ARS 75.000/mes + ARS 15.000 por usuario | Profundidad clínica (50 hallazgos por cara, 19 módulos) |
| DentalSoft | ARS 30.000–60.000/mes | Paquete completo del segmento medio |
| DentalSaaS | ARS 59.000–349.000/mes | Planes explícitos por volumen; WhatsApp como add-on |
| DentalHub | ARS 41.999–94.999/mes | Precio agresivo de lanzamiento |
| Dentatools | ARS 76.500/mes, usuarios ilimitados | Cobro particular, sin obras sociales |
| DenPro | ARS 19.900–29.900/mes | Entrada baja, cumplimiento europeo (RGPD) |
| OdontoSuite | ARS 15.000–30.000/mes | Cuña en Círculos Odontológicos |
| DentalFLOW | No publicado | Mejor experiencia de reserva mobile-first |

**Hallazgo central:** el odontograma dejó de ser diferencial (lo declaran casi todos). El campo de batalla está en WhatsApp, cobros en pesos, obras sociales y transparencia de precio.

**Hueco detectado:** ningún competidor argentino ofrece un motor de agenda con reglas de negocio explícitas y verificables (solapamiento por profesional *y* sillón, duración variable, liberación atómica al reprogramar) presentado como garantía del producto.

## 5. Funcionalidades necesarias (MVP)

- Agenda con vista diaria y semanal, multi-profesional y multi-sillón.
- Duración variable por prestación (sin bloques fijos).
- Reserva pública por enlace, orientada a mobile, sin app para el paciente.
- Prevención de solapamiento por profesional y por sillón.
- Reprogramación y cancelación con liberación atómica del horario anterior.
- Antelación mínima configurable para cancelar (24 h por defecto).
- Recordatorios automáticos por email transaccional.
- Ficha clínica con odontograma básico.
- Registro **manual** de seña en recepción/administración.
- Roles y permisos: paciente, recepción, odontólogo, administrador.
- Auditoría de cambios de turno (quién movió qué y cuándo).

## 6. Funcionalidades opcionales / etapas posteriores

- Lista de espera automática.
- Multi-sucursal.
- Facturación electrónica ARCA y liquidación de obras sociales/prepagas.
- Campañas de recuperación de pacientes inactivos.
- App móvil nativa.
- Clínica avanzada: periodontograma completo, imágenes/radiografías, firma digital.
- Cobro online de seña con pasarela (Mercado Pago u otra).

## 7. Reglas de negocio

1. **Sin solapamiento:** un profesional y un sillón no pueden tener dos turnos superpuestos en el tiempo.
2. **Duración variable:** cada prestación define su duración; el sistema no fuerza bloques fijos.
3. **Antelación mínima de cancelación:** configurable, 24 h por defecto.
4. **Reprogramación atómica:** al mover un turno, el horario anterior queda libre en la misma transacción.
5. **No se cancela un turno ya iniciado.**
6. **Borde válido:** un turno que empieza exactamente cuando termina otro **no** es solapamiento.
7. **Seña:** se registra manualmente el importe cobrado; no hay pasarela online en el MVP.
8. **Datos de pacientes:** los ejemplos, tests y capturas usan datos ficticios; nunca datos reales.

## 8. Integraciones

| Integración | MVP | Notas |
|---|---|---|
| Email transaccional | Sí | Canal activo de recordatorios y confirmaciones |
| WhatsApp Business API | No activa | Se modela como **puerto/abstracción** con adaptador simulado; el servicio real es pago por conversación |
| Mercado Pago | No | Cobro online queda post-MVP; la seña se registra manualmente |
| AFIP/ARCA | No | Post-MVP |
| Obras sociales / prepagas | No | Post-MVP |
| Google Calendar | No | No seleccionada para el MVP |

## 9. Restricciones

- **Un solo change implementable** en el ciclo OPSX.
- **Sin servicios pagos** (ni WhatsApp real, ni hosting pagos, ni pasarelas).
- **Solo datos ficticios** en ejemplos, tests y capturas.
- **Plazo corto**: obliga a un alcance de change chico y verificable.
- **Stack**: frontend TypeScript vanilla; backend Spring Boot (API REST, Gradle, Hibernate, PostgreSQL). Requiere JDK 17+ (no instalado hoy).
- **Grupo de 5 integrantes** (el documento del trabajo fija un máximo de 3; se confirmó continuar con 5).

## 10. Riesgos

| Riesgo | Impacto | Mitigación propuesta |
|---|---|---|
| **Corrección de la agenda** (riesgo principal elegido) | Turnos duplicados o perdidos; pérdida de confianza | Reglas explícitas, restricciones en base de datos y tests de borde (turno que empieza al terminar otro) |
| Alcance del MVP mayor que el plazo | Entrega incompleta | Un único change: crear turno sin solapamiento; el resto queda en el roadmap |
| WhatsApp pago y con aprobaciones | Recordatorios no funcionan en producción | Puerto de mensajería con adaptador email + simulado |
| Datos sensibles de salud | Incumplimiento de Ley 25.326 / 26.529 | Datos ficticios, control de acceso por rol, auditoría, sin datos reales en el repo |
| Adopción por parte de la secretaria | Baja utilización | Flujo de recepción simple; no pedir app al paciente |
| Spring Boot sin JDK instalado | El change no compila | Instalar JDK 17+ antes de Apply |

## 11. Preguntas abiertas

1. ¿La reserva pública exige cuenta del paciente o alcanza con DNI y teléfono (modelo DentalFLOW)?
2. ¿Cómo se define la grilla de disponibilidad: horario del consultorio menos bloqueos, o disponibilidad por profesional?
3. ¿Un sillón puede quedar asignado a un profesional fijo o es un recurso compartido?
4. ¿Qué pasa si dos solicitudes de reserva llegan al mismo tiempo para el mismo horario? (control de concurrencia)
5. ¿El MVP permite sobreturnos o los bloquea por completo?
6. ¿Qué se hace con un turno cuando el paciente no asiste (no-show): se marca, se cobra, se libera?
7. ¿La seña es obligatoria para reservar o solo un registro contable?
8. ¿Qué datos mínimos exige la ficha clínica del MVP sin caer en historia clínica completa?
9. ¿El informe de Discovery requiere el PDF generado por el grupo o alcanza el Markdown versionado?
10. ¿Cómo se resuelve la Etapa 7 (Engram) si el CLI no está instalado en esta máquina?

---

## Trazabilidad

- Investigación de mercado: `docs/discovery/research-crudo.md` (28 sistemas, 40 fuentes, consulta 2026-11-23).
- Informe A–D: `docs/discovery/informe-discovery.md`.
- Fase registrada en `.active-orchestrator-state.json` → `discovery`.
