# Visión y Objetivos

## Propósito del sistema

**Un consultorio odontológico chico no debería perder turnos por coordinar su agenda con WhatsApp y una planilla.**

`turnos-odontologia` es un sistema web de agenda y turnos para consultorios odontológicos de Argentina de uno a tres sillones. Su núcleo es un motor de agenda con reglas explícitas —sin solapamientos por profesional ni por sillón, duración variable por prestación y liberación atómica del horario al reprogramar— acompañado de una reserva pública simple para el paciente, recordatorios por email y una ficha clínica mínima con odontograma.

El producto nace de un Discovery de mercado sobre 28 sistemas (ver `docs/discovery/informe-discovery.md`). La conclusión que lo orienta: el odontograma ya es estándar y no diferencia; el hueco está en la **confiabilidad de la agenda** y en la **transparencia**, no en sumar módulos clínicos.

## Objetivos por actor

| Actor | Objetivo principal | Objetivos secundarios |
|---|---|---|
| Paciente | Reservar un turno sin llamar | Ver disponibilidad real, reprogramar o cancelar, recibir confirmación |
| Recepción / secretaria | Coordinar la agenda del día sin errores | Mover turnos sin dejar huecos, registrar señas, ver llegadas |
| Odontólogo (dueño) | Atender con contexto y configurar el consultorio | Ver su agenda y la ficha/odontograma del paciente; definir profesionales, sillones, prestaciones y duraciones; ver reportes básicos |

## Alcance v0.1 (MVP)

- Agenda diaria y semanal, multi-profesional y multi-sillón.
- Duración variable por prestación.
- Reserva pública por enlace, mobile-first, sin app ni cuenta obligatoria.
- Prevención de solapamiento por profesional **y** por sillón.
- Reprogramación y cancelación con liberación atómica del horario anterior.
- Antelación mínima de cancelación configurable (24 h por defecto).
- Auditoría de cambios de turno.
- Roles y permisos: paciente (sin cuenta), recepción, odontólogo (dueño del consultorio).

## Fuera de alcance (explícito)

- Recordatorios por email transaccional y puerto de mensajería desacoplado (post-MVP).
- Ficha clínica con odontograma básico (post-MVP).
- Registro manual de seña en recepción (post-MVP).
- Reportes de ocupación (post-MVP).
- Cobro online de seña con pasarela (Mercado Pago u otra).
- WhatsApp Business API real.
- Facturación electrónica ARCA y liquidación de obras sociales/prepagas.
- Lista de espera automática.
- Multi-sucursal.
- Campañas de recuperación de pacientes.
- App móvil nativa.
- Periodontograma completo, imágenes/radiografías y firma digital.
- Historia clínica completa con receta electrónica o ReNaPDiS.
- Multi-tenant: esta versión asume **una instalación por consultorio**.

## Métricas de éxito

| Métrica | Objetivo MVP |
|---|---|
| Doble reserva del mismo profesional/sillón | 0 en pruebas de concurrencia |
| Turnos creados por el canal público | ≥ 30 % del total en piloto |
| Ausencias sin aviso | Reducción medible contra línea base del consultorio |
| Tiempo de reserva del paciente | ≤ 60 segundos en mobile |
| Cambios de turno auditados | 100 % de las reprogramaciones y cancelaciones |

## Referencias

- Discovery estructurado: `docs/discovery/discovery.md`
- Informe de mercado A–D: `docs/discovery/informe-discovery.md`
