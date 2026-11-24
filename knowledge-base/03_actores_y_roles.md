# Actores y Roles

## Actores del sistema

| Actor | Descripción | Cómo interactúa |
|---|---|---|
| **Paciente** | Persona que necesita atención. No tiene cuenta ni contraseña en el MVP. | Enlace público de reserva; recibe emails de confirmación y recordatorio |
| **Recepción / secretaria** | Personal administrativo del consultorio. | Aplicación web autenticada: agenda, turnos, señas, pacientes |
| **Odontólogo (dueño)** | Profesional que atiende y dueño del consultorio. | Aplicación web autenticada: su agenda, ficha y odontograma; configuración, profesionales, sillones, prestaciones, bloqueos, auditoría y reportes |

**Actores del sistema (no humanos):** el planificador de recordatorios (job programado) y el puerto de mensajería.

## RBAC — Matriz de permisos

`C` = crear, `R` = leer, `U` = actualizar, `D` = eliminar. `—` = sin acceso.

| Recurso | Paciente (público) | Recepción | Odontólogo (dueño) |
|---|---|---|---|
| Disponibilidad pública | R | R | R |
| Crear turno (canal público) | C | C | C |
| Turnos del consultorio | — | C R U D | R U (solo propios) |
| Reprogramar / cancelar | — | C R U | R U (solo propios) |
| Agenda completa | — | R | R (solo propia) |
| Profesionales | — | R | C R U D |
| Sillones | — | R | C R U D |
| Prestaciones | — | R | C R U D |
| Pacientes | — | C R U | C R U D |
| Ficha clínica | — | R | C R U |
| Odontograma | — | R | C R U |
| Seña | — | C R | C R U |
| Bloqueos de agenda | — | R | C R U D |
| Auditoría | — | — | R |
| Reportes básicos | — | R | R |

**Notas de interpretación:**

- **Recepción** no puede editar ficha clínica ni odontograma: solo consultarlos; no configura el consultorio.
- **El odontólogo es el dueño del consultorio:** configura recursos, sillones, prestaciones, horarios, bloqueos y auditoría, además de la ficha clínica. Recepción no edita contenido clínico ni configura el consultorio.
- El **paciente público** solo puede crear un turno y consultar disponibilidad; no puede listar turnos de terceros.

## Rutas públicas

| Ruta | Propósito | Protección |
|---|---|---|
| `GET /api/public/clinics/{slug}` | Datos mínimos del consultorio para la pantalla de reserva | Rate limit por IP |
| `GET /api/public/services` | Prestaciones y duraciones | Rate limit por IP |
| `GET /api/public/professionals` | Profesionales visibles | Rate limit por IP |
| `GET /api/public/availability` | Horarios libres por profesional/sillón | Rate limit; no expone datos de pacientes |
| `POST /api/public/appointments` | Crear turno | Validación de reglas RN-TU; rate limit; captcha opcional si hay abuso |
| `POST /api/auth/login` | Login de staff | Rate limit |

**Datos personales en rutas públicas:** la disponibilidad devuelve solo rangos horarios, nunca nombres de pacientes. La respuesta de creación devuelve el identificador del turno y un código de gestión, no la agenda completa.

## Autenticación

- Staff: email + contraseña, hash `bcrypt`, emisión de JWT de acceso (15 min) y refresh token (7 días).
- Paciente: sin cuenta. Se identifica al reservar con DNI, nombre, teléfono y email.
- No hay login social ni OAuth en el MVP.
