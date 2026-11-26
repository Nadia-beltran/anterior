# Tasks

## 1. Precondiciones y contrato

- [ ] 1.1 Verificar que C-03 y C-04 están en `main` con las firmas relevadas en `design.md` (`CreateAppointmentService.create`, `CreateAppointmentCommand`, `FindAvailableSlotsService.find`, `AvailabilityResponse`, `AppointmentExceptionHandler`) y que C-05 y C-06 están completos en `CHANGES.md`; verificación: revisión de las firmas en el código y los checkboxes de C-05/C-06 en `[x]`, sin crear lógica de agenda nueva
- [ ] 1.2 Crear la rama `feature/c07-public-channel` desde `main` actualizado, sin tocar las carpetas de otros changes; verificación: `git branch --show-current` devuelve el nombre esperado y `git status` muestra solo archivos de este change

## 2. Migración V2 y código de gestión

- [ ] 2.1 Agregar `V2__public_management_code.sql` con `management_code_hash VARCHAR(64) NULL UNIQUE` en `appointment`, sin editar V1 ni hacer backfill; verificación: Flyway aplica V2 sobre una base en V1 en Testcontainers y los turnos preexistentes conservan `NULL`
- [ ] 2.2 Incorporar el hash del código en el modelo de dominio, la entidad JPA y el mapper de `Appointment`; verificación: el test de round-trip del mapper pasa y `ddl-auto=validate` no falla al arrancar
- [ ] 2.3 Implementar el generador de 10 caracteres alfanuméricos con `SecureRandom`, el hash SHA-256 y la comparación en tiempo constante; verificación: tests unitarios cubren formato, ausencia de claro en persistencia, unicidad probabilística y uso de comparación constante
- [ ] 2.4 Verificar el aislamiento del código por origen; verificación: test de integración confirma que un turno `RECEPTION` queda con `NULL` y dos turnos `PUBLIC` no pueden compartir hash

## 3. Catálogo público y disponibilidad

- [ ] 3.1 Crear los DTOs de catálogo y los endpoints `GET /api/public/clinics/{slug}`, `/services` y `/professionals`; verificación: tests confirman `200` con datos mínimos, `404` para slug inexistente, exclusión de recursos inactivos y ausencia de credenciales de staff
- [ ] 3.2 Implementar `GET /api/public/availability` con la variante pública de `FindAvailableSlotsService` de C-04 (clínica por slug, duración de la prestación, sin identidad de staff) y ofreciendo solo horarios con profesional y algún sillón activo libre; verificación: tests cubren duración por prestación, `WorkingHours`, `ScheduleBlock`, exclusión de `CANCELLED`/`NO_SHOW`, borde abierto, horario sin sillón libre no ofrecido y rango mayor a 31 días → `400` (supuesto a validar en `design.md` §Open Questions)
- [ ] 3.3 Garantizar que la respuesta de disponibilidad siga el `AvailabilityResponse` de C-04: `timezone` y `slots` con `startAt`, `endAt`, `startLocal` y `endLocal`; verificación: test de contrato JSON valida esos campos y falla si aparece `patientId`, nombre, DNI o contacto

## 4. Reserva pública

- [ ] 4.1 Definir el DTO de reserva sin `chairId` y validar nombre, DNI y al menos un contacto; verificación: tests de validación cubren sin contacto → `422`, solo teléfono y solo email → aceptados
- [ ] 4.2 Implementar el upsert de `Patient` por `(clinicId, dni)` sin sobrescribir datos, con relectura ante violación del unique; verificación: tests confirman que un DNI existente se reutiliza siempre sin modificar nombre ni contacto aunque los datos enviados difieran, y que dos reservas concurrentes con el mismo DNI nuevo dan un solo paciente y ningún `500`
- [ ] 4.3 Implementar la selección en servidor de un sillón activo libre para el intervalo; verificación: test confirma que el sillón asignado se devuelve en la respuesta y que, si no hay sillón activo libre al confirmar (incluido el ocupado entre consulta y confirmación), la reserva responde `409` con alternativas, nunca `422`
- [ ] 4.4 Agregar el punto de entrada público de `CreateAppointmentService` que recibe `clinicId` por slug, no usa `StaffIdentityProvider` y comparte la validación de C-04, fijando `origin = PUBLIC`, `createdBy = null` y `AuditEvent` sin actor; devolver el código en claro solo en la respuesta; verificación: test de caso feliz confirma `201`, `origin = PUBLIC`, `createdBy = null`, las mismas reglas de agenda, hash persistido y que no se envía email
- [ ] 4.5 Mapear en el controller público `PROFESSIONAL_OVERLAP`/`CHAIR_OVERLAP` y `ConcurrencyConflictException` a `409` con alternativas, dejando el resto de reglas en `422` y sin modificar `AppointmentExceptionHandler` de C-04; verificación: tests de horario o sillón tomado en el medio y de regla violada confirman el código y el cuerpo, sin persistir el turno rechazado
- [ ] 4.6 Implementar el cálculo de alternativas para respuestas `409` reutilizando el cálculo de huecos de C-04: hasta 3 próximos horarios libres del mismo profesional y prestación, cada uno con sillón activo libre y forma de `AvailabilityResponse.Slot`; verificación: tests confirman 3 alternativas cuando hay al menos 3, 2 cuando solo hay 2, lista vacía cuando no hay ninguna y ninguna con datos de terceros

## 5. Autogestión con código

- [ ] 5.1 Implementar la búsqueda de turno por hash del código con comparación en tiempo constante; verificación: test confirma `200` con los datos propios y `404` con `ProblemDetail` para un código inválido
- [ ] 5.2 Implementar `POST /api/public/appointments/{managementCode}/cancel` reutilizando C-05; verificación: tests cubren cancelar con menos de `cancellationHours` → `422` y el horario sigue ocupado, borde exacto → aceptado, liberación del horario y `AuditEvent` con actor nulo
- [ ] 5.3 Implementar `POST /api/public/appointments/{managementCode}/reschedule` reutilizando C-06; verificación: tests cubren liberación atómica del horario anterior, destino ocupado → `409` con el original intacto, código estable y `AuditEvent` con antes/después
- [ ] 5.4 Restringir los DTOs de autogestión a los datos del turno consultado; verificación: test falla si la respuesta incluye agenda completa o datos de otros pacientes

## 6. Seguridad, rate limit y errores

- [ ] 6.1 Verificar como precondición que C-03 provee `permitAll` para `/api/public/**` en su `SecurityFilterChain` (C-07 NO edita la cadena ni la zona de seguridad); verificación: tests confirman que una ruta pública sin token responde según su resultado funcional y `GET /api/appointments` sin token responde `401`
- [ ] 6.2 Agregar el filtro de rate limit por IP para todas las rutas públicas, incluidas las de autogestión; verificación: test confirma `429` con cabecera `Retry-After` y `ProblemDetail` al superar el límite
- [ ] 6.3 Unificar el manejo de `ProblemDetail` para `400`, `404`, `409`, `422` y `429` sin exponer datos de terceros, con `alternatives` en el `409`; verificación: tests de cada código validan `application/problem+json`, el campo `alternatives` con forma de `AvailabilityResponse.Slot` y mensajes sin DNI, contactos ni códigos ajenos
- [ ] 6.4 Parametrizar los límites del rate limit con valores por defecto; verificación: el perfil `test` arranca sin configuración adicional y un test lee los valores efectivos

## 7. Verificación integral

- [ ] 7.1 Ejecutar la suite completa con `./gradlew test` usando el JDK configurado; verificación: BUILD SUCCESSFUL con los tests de integración Testcontainers incluidos
- [ ] 7.2 Hacer un smoke test con datos ficticios: `GET /api/health`, catálogo, disponibilidad, reserva, consulta/cancelación/reprogramación por código y una IP limitada; verificación: respuestas `200/201/404/409/422/429` coherentes con el spec y sin datos reales
- [ ] 7.3 Registrar la evidencia en la ficha de C-07 de `CHANGES.md`, con el mismo formato que C-01 (`- **Evidencia**: ...`): qué se implementó, comandos ejecutados, resultados de tests y decisiones o preguntas abiertas; verificación: la ficha `[C-07]` de `CHANGES.md` contiene la línea de evidencia, sin crear `knowledge-base/entrega/C-07.md`

## Workflow follow-up

- Actualizar el checkbox de C-07 en `CHANGES.md` solo cuando la verificación técnica esté completa.
- No commitear, pushear ni abrir PR sin autorización explícita; la rama y el PR se crean según la convención del equipo.
- Archivar el change con `openspec archive` después de la revisión, sin duplicar reglas de agenda en el archivado.
