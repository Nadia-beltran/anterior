# Proposal

## Why

C-02 ya aporta usuarios, roles y clínicas persistidos. C-03 establece cómo se autentica el personal y cómo se autoriza el acceso a las rutas que usarán los siguientes cambios, incluido C-04.

## What Changes

- Incorporar login de staff por email y contraseña con verificación bcrypt. Usar coste 12 al generar hashes y limitar intentos por IP y email.
- Emitir JWT de acceso de 15 minutos y un refresh de 7 días en cookie `HttpOnly`. Incorporar rotación, cierre de sesión y consulta de identidad autenticada.
- Habilitar autorización base y resolución de clínica para los dos roles autenticados de staff, `RECEPTION` y `DENTIST`, según la KB 03 y C-02. El paciente es el tercer actor y usa el canal público. Mantener `GET /api/health` público.
- Entregar a C-04 el principal autenticado con usuario, clínica, rol y profesional asociado, junto con la semántica de 401 y 403. Nadia implementará en C-04 las reglas de acceso a turnos y agenda usando ese [contrato](design.md#contrato-de-autenticación-para-c-04).

## Capabilities

### New Capabilities

- `staff-authentication` — autenticación, renovación, cierre de sesión, identidad y autorización base del staff.

### Modified Capabilities

## Impact

- API nueva bajo `/api/auth`. Seguridad web y de métodos en el backend, reutilizando `UserRepository`, `User` y `Role` de C-02.
- Posible migración Flyway para sesiones de renovación, según el diseño aprobado.
- Pruebas JUnit y Testcontainers PostgreSQL. Los endpoints de negocio y la UI quedan para sus fichas.

## Approval

Melanie aprobó la implementación de C-03 en `melanie/c-03-auth-jwt`. El [diseño](design.md#decisiones-aprobadas-por-melanie) registra el contrato aprobado.
