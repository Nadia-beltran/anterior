# Tasks

## 1. Identidad de staff desacoplada (sin JWT)

- [x] 1.1 Definir el DTO inmutable `AuthenticatedStaff` y el puerto `StaffIdentityProvider` en `application.port`, con una implementación de prueba ficticia en tests; verificar que compila y que un test unitario entrega `userId`, `role`, `clinicId` y `professionalId` sin depender de Spring Security.
- [x] 1.2 Crear el adapter de `infrastructure.web` que construye `AuthenticatedStaff` desde el principal disponible en `SecurityContextHolder` sin emitir ni validar tokens; verificar con un test que un principal de prueba se mapea al DTO y que, sin principal, el adapter no entrega identidad.

## 2. `AgendaPolicy` pura (RED → GREEN → TRIANGULATE → REFACTOR)

- [x] 2.1 Escribir tests unitarios RED para RN-AG-01 (solapamiento de profesional) y verificar que fallan antes de existir la política; implementar la regla y verificar GREEN con el test.
- [x] 2.2 Escribir el test RED de RN-AG-02 (solapamiento de sillón con profesional distinto) y verificar que falla; implementar y verificar GREEN.
- [x] 2.3 Escribir el test RED de RN-AG-03 (borde abierto: `nuevoStart == existenteEnd` y `nuevoEnd > existenteStart`) y verificar que falla; ajustar la comparación a `nuevoStart < existenteEnd && nuevoEnd > existenteStart` y verificar GREEN.
- [x] 2.4 Escribir tests RED de RN-AG-04 (duración derivada), RN-AG-05 (dentro de `WorkingHours`, incluido `endAt` que excede el cierre) y RN-TU-03 (turno en el pasado, con `Instant` inyectado); implementar y verificar GREEN.
- [x] 2.5 Escribir el test RED de RN-AG-06 (superposición con `ScheduleBlock` de profesional o sillón); implementar y verificar GREEN.
- [x] 2.6 Triangulate la política con combinaciones de prestaciones de distinta duración y turnos inactivos (`COMPLETED`/`CANCELLED`), verificar que las reglas devuelven el código estable correcto y refactorizar sin cambiar el comportamiento.

## 3. Puertos y persistencia de consultas de agenda

- [x] 3.1 Ampliar `AppointmentRepository` con búsqueda de turnos activos que se solapan con un intervalo y con búsqueda por rango y filtros opcionales; verificar que compila.
- [x] 3.2 Implementar las consultas en `AppointmentJpaRepository` y `AppointmentRepositoryAdapter`, siempre filtrando por `clinicId` de la identidad; verificar con tests de integración Testcontainers que no se filtran turnos de otra clínica y que se usan los índices existentes.
- [x] 3.3 Escribir tests de integración RED que comprueben que `no_overlap_professional` y `no_overlap_chair` rechazan insertos superpuestos y que aceptan el borde abierto; verificar que fallan antes del cambio y que pasan con el esquema actual de `V1__init.sql` (sin migración nueva).
- [x] 3.4 Verificar con un test de integración que el predicado de estados activos excluye solo `SCHEDULED`, `CONFIRMED` e `IN_PROGRESS`; verificar GREEN y confirmar que no se edita ninguna migración aplicada.

## 4. `CreateAppointmentService` transaccional

- [x] 4.1 Escribir el test de integración RED que verifica `endAt = startAt + service.durationMinutes`, `status = SCHEDULED`, `origin = RECEPTION` y `createdBy` del actor; implementar el caso de uso con `@Transactional` en `application` y verificar GREEN.
- [x] 4.2 Agregar el test RED de atomicidad: turno y `AuditEvent(CREATE)` se persisten juntos con el mismo `clinicId` y `actorId`; implementar la escritura de auditoría en el caso de uso y verificar GREEN.
- [x] 4.3 Agregar el test RED de reversión: ante un rechazo por regla de negocio o por conflicto no queda turno ni evento de auditoría; verificar GREEN.
- [x] 4.4 Agregar el test RED de concurrencia con dos reservas simultáneas sobre Testcontainers PostgreSQL real, esperando exactamente una confirmación y un `409`; verificar que la doble defensa (política + `EXCLUDE`) produce el resultado y que no se usan mocks de base.
- [x] 4.5 Triangulate el caso de uso con un `DENTIST` que envía un `professionalId` ajeno al de su identidad, esperando `422` y sin persistencia; verificar que el `clinicId` nunca se toma del cuerpo.

## 5. API de creación y errores RFC 7807

- [x] 5.1 Crear los DTOs/records de entrada y salida de `POST /api/appointments` con Bean Validation y sin exponer entidades JPA; verificar que un test de validación `RED` falla con campos obligatorios ausentes y pasa con el DTO implementado (`400`).
- [x] 5.2 Implementar el controller delgado que delega en `CreateAppointmentService` y devuelve `201` con el DTO de salida; verificar con test de integración que la respuesta no incluye entidades JPA ni datos de terceros.
- [x] 5.3 Implementar `@ControllerAdvice` que convierte reglas de negocio en `422`, conflicto de concurrencia/`EXCLUDE`/`ObjectOptimisticLockingFailureException` en `409` y contrato inválido en `400`, todos como `ProblemDetail` con código estable; verificar cada caso con tests que comprueban `Content-Type: application/problem+json`.
- [x] 5.4 Verificar con un test que los mensajes de error no contienen nombres, DNI ni contactos de pacientes ni profesionales (RN-GL-05), y que las rutas sin identidad de staff responden `401` según el contrato de C-03.

## 6. Consultas de agenda y disponibilidad

- [x] 6.1 Implementar `GET /api/appointments?from=&to=&professionalId=&chairId=` con DTO de salida y rango por defecto de hoy a 7 días en `clinic.timezone`; verificar con tests de integración que los filtros se combinan y que el tenant sale de la identidad.
- [x] 6.2 Implementar el caso de uso y el endpoint `GET /api/agenda`, agrupando por profesional y mostrando horarios en la zona horaria de la clínica; verificar con test que la agrupación y el desplazamiento son correctos.
- [x] 6.3 Implementar el caso de uso reutilizable de huecos libres y `GET /api/appointments/availability`, restando turnos activos y `ScheduleBlock` de `WorkingHours`; verificar con tests que el intervalo ocupado y el bloqueado no aparecen y que la respuesta no incluye datos de pacientes.
- [x] 6.4 Verificar que un `DENTIST` con `professionalId` propio ve solo su agenda y que un profesional ajeno queda fuera del resultado; verificar GREEN con test de integración.

## 7. Integración futura con C-03 y cierre

- [x] 7.1 Documentar en el handoff el adapter que debe reemplazarse cuando C-03 esté mergeado (mapeo de `userId`, `role`, `clinicId` de `/api/auth/me` y `professionalId` de `User.getProfessionalId()`), sin implementar JWT ni endpoints de auth; verificar que el cambio no modifica los casos de uso.
- [x] 7.2 Ejecutar `./gradlew test` completo (solo con autorización del usuario) y verificar que todos los tests unitarios y de Testcontainers pasan, sin migraciones nuevas ni tests rojos.
- [x] 7.3 Actualizar `CHANGES.md` con el resultado de C-04 y la evidencia de los comandos ejecutados, respetando gobernanza CRITICO y sin commitear sin pedido explícito.

## Workflow follow-up

- Revisar el diff con el equipo y obtener aprobación de gobernanza CRITICO antes de iniciar `apply`.
- Archivar el change tras la verificación y sincronizar el delta spec con `openspec/specs/`.
