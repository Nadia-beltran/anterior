# Design

## Context

Ver `proposal.md` para la motivación. Hoy solo están implementados C-01 y C-02: existe `V1__init.sql` con `btree_gist`, los `EXCLUDE USING gist`, `appointment.version`, `origin` y `clinic.cancellation_hours`, pero no hay `SecurityFilterChain` (solo `spring-security-crypto`), no hay casos de uso ni controllers de appointments y el frontend es un placeholder.

Restricciones que moldearon el diseño: DD-02 (single-tenant), DD-03 (paciente sin cuenta con código), DD-06 (doble defensa ya presente en V1), RN-GL-05 (la disponibilidad no expone datos de terceros), RN-AU-05 (rate limit público) y la resolución de Q-03 que dice que el sillón es asignado, aunque el modelo de datos todavía no representa esa asignación.

La implementación depende de C-03, C-04, C-05 y C-06, que aún no existen. Este change define el contrato público y cómo se apoya en esos changes; no crea reglas de agenda propias.

## Goals / Non-Goals

**Goals:**

- Mantener la capa pública delgada: DTOs de entrada/salida y delegación a los casos de uso que C-04/C-05/C-06 deben exponer.
- Fijar un contrato HTTP estable para que C-11 pueda construir la reserva móvil sin negociar cambios de forma implícita.
- Garantizar que la disponibilidad pública no filtre información de pacientes y que el código de gestión sea imposible de adivinar en la práctica.
- Aplicar rate limit por IP a todas las rutas públicas, sin abrir rutas de staff.

**Non-Goals:**

- No implementar UI (C-11), envío de emails (C-12), pagos ni notificaciones.
- No redefinir `AgendaPolicy`, `CancellationPolicy` ni la transacción de reprogramación.
- No resolver definitivamente Q-03 (asignación fija profesional-sillón); solo evitamos que el cliente elija sillón.
- No editar la `SecurityFilterChain`: es zona de C-03, con otro responsable.
- No corregir la documentación inconsistente de la KB dentro de este change: se registra acá y se propone un follow-up.

## Decisions

1. **Ruta canónica de disponibilidad.** Se adopta `GET /api/public/availability?serviceId=&professionalId=&from=&to=` (la de `CHANGES.md` y `03_actores_y_roles.md`). `02_descripcion_general.md §API REST` publica `GET /api/public/clinics/{slug}/availability`: es una inconsistencia documental y queda registrada aquí. Alternativa rechazada: implementar ambas rutas, porque crearía dos contratos para C-11. La corrección de la KB se propone como change de documentación separado.

2. **Reutilización estricta de casos de uso.** Los controllers públicos convierten DTO→comando y delegan en `CreateAppointmentService` (C-04), el servicio de cálculo de huecos (C-04), `CancelAppointmentService` (C-05) y `RescheduleAppointmentService` (C-06). Se espera que esos changes expongan APIs invocables con `patientId`, `serviceId`, `professionalId`, `chairId` y `startAt` ya resueltos, y que el mapeo de excepciones a `409/422` esté en la capa web compartida. Alternativa rechazada: duplicar reglas RN-AG en el canal público (violaría el scope y DD-06). Si las firmas reales difieren, se ajustan los adaptadores públicos, no las reglas.

3. **Sillón elegido por el servidor.** El DTO público no acepta `chairId`; el servidor selecciona un sillón activo libre para el intervalo usando la misma consulta/política que usa el canal de staff, y devuelve el sillón asignado en la respuesta. La disponibilidad solo ofrece horarios con profesional y algún sillón activo libre; si el sillón se ocupa entre la consulta y la confirmación, la reserva responde `409` con alternativas, nunca `422`. Las alternativas son hasta 3 próximos horarios libres del mismo profesional y prestación, cada uno con sillón activo libre. Alternativa rechazada: confiar en un `chairId` del cliente, porque con Q-03 resuelta como "asignado" permitiría reservar un sillón incorrecto. Si Q-03 se modela finalmente con una relación fija profesional-sillón, cambia solo el selector; el contrato público y el spec no cambian.

4. **Código de gestión.** Se genera con `java.security.SecureRandom` sobre el alfabeto `[A-Za-z0-9]`, con 10 caracteres (≈59 bits de entropía). Se persiste solo `SHA-256` del código en hexadecimal; la comparación usa `MessageDigest.isEqual` sobre los hashes. El código en claro se devuelve una sola vez en el `201` y no se rota al reprogramar. Alternativas rechazadas: secuencial o UUID predecible; guardar el código en claro; HMAC con una clave nueva (requiere un secreto adicional que el MVP no prevé; queda como evolución futura si la entropía baja). Trade-off asumido: si el paciente pierde el código no hay recuperación, coherente con DD-03 (sin cuenta ni historial).

5. **Migración V2 aislada.** `V2__public_management_code.sql` agrega `management_code_hash VARCHAR(64) NULL UNIQUE` a `appointment`. No se modifica V1 y no se hace backfill: los turnos preexistentes quedan con `NULL` y solo los de `origin = PUBLIC` lo completan al crearse. PostgreSQL permite múltiples `NULL` en una columna única, así que no hace falta índice parcial. La entidad JPA y el mapper de `Appointment` deben incorporar el campo para que `ddl-auto=validate` siga siendo válido. Alternativas rechazadas: editar V1 (regla dura) y `NOT NULL` con backfill (contradice la decisión del usuario).

6. **Paciente por DNI sin sobreescritura.** El caso de uso busca `Patient` por `(clinicId, dni)`; si existe, lo reutiliza siempre, sin tocar nombre ni contactos, incluso si los datos enviados difieren: no hay validación de compatibilidad porque esa regla no está en la knowledge base y contradice la reutilización incondicional. Si no existe, lo crea en la misma transacción de la reserva. Ante violación del unique `(clinic_id, dni)` por dos reservas concurrentes con el mismo DNI nuevo, se reintenta la lectura y se continúa con el paciente ganador, nunca devolviendo `500`. Alternativas rechazadas: crear un paciente por reserva (rompe RN-PA-01) y sobrescribir los datos existentes (riesgo de apropiación de datos ajenos).

7. **Rate limit en memoria por IP.** Un filtro/interceptor aplica una ventana fija por `RemoteAddr` a todo `/api/public/**`, incluidas las rutas de autogestión, con `429`, `Retry-After` y `ProblemDetail`. Los límites se leen de propiedades con valores por defecto. Se coordina con C-03 para compartir el mismo contrato de error y evitar dos filtros con precedencia conflictiva en `/api/auth/login`. No se confía en `X-Forwarded-For` salvo configuración explícita de proxy de confianza. Alternativas rechazadas: Redis u otro almacén compartido (dependencia externa, fuera del MVP) y no limitar (rompe RN-AU-05).

8. **Seguridad y forma de las respuestas (precondición de C-03).** La cadena de seguridad de C-03 debe declarar `permitAll` únicamente para `/api/public/**`; las rutas de staff siguen exigiendo JWT. **C-07 no edita la `SecurityFilterChain` ni la zona de seguridad**: es precondición de otro responsable. Si la precondición no está presente al iniciar Apply, se detiene el trabajo y se reporta, sin parchear la configuración desde este change. Los controllers usan records, nunca entidades JPA, y reutilizan el manejo de `ProblemDetail` para `400/404/409/422/429`. `Instant`/`timestamptz` se mantienen en el dominio y se muestran en la zona de la clínica. No se loguean DNI, teléfonos ni códigos de gestión.

9. **Disponibilidad acotada.** El cálculo de huecos se reutiliza de C-04 y el DTO de salida contiene solo `startAt`/`endAt`, únicamente para horarios con profesional y algún sillón activo libre. El rango `from`/`to` se limita a 31 días para evitar cómputos costosos; un rango mayor responde `400`. Este límite **no está en las reglas de negocio de la KB**: se mantiene como supuesto a validar (ver Open Questions). La exclusión de nombres se hace en el límite del DTO, no solo en el controller.

10. **Estrategia de pruebas.** Tests unitarios puros para mappers y selección de sillón; tests de integración con Testcontainers PostgreSQL para V2, unicidad del hash, upsert concurrente por DNI, reserva con conflicto, alternativas del `409` y autogestión. Sin mocks de base de datos y solo datos ficticios (RN-GL-01). Cada requisito del delta spec tiene al menos un escenario cubierto, con caso feliz, error de negocio y borde.

## Risks / Trade-offs

- [C-03/C-04/C-05/C-06 no están implementados] → no iniciar Apply antes de la ola 6; acordar en revisión las firmas de los casos de uso; si cambian, ajustar solo los adaptadores públicos.
- [Q-03 sin modelo de asignación fija] → selección de sillón en servidor; el spec permanece estable si luego aparece una relación profesional-sillón.
- [Rate limit en memoria] → válido para una sola instancia; documentar como limitación del MVP y migrar a un almacén compartido si se escala.
- [Cabeceras de IP falsificables] → usar `RemoteAddr`; solo considerar `X-Forwarded-For` con proxy de confianza configurado.
- [Código hasheado irrecuperable] → entregado una sola vez y sin email; es el trade-off aceptado de DD-03.
- [Sin backfill del código] → aplicar V2 antes de habilitar tráfico público; los turnos anteriores los gestiona el staff.
- [Upsert concurrente por DNI] → manejo explícito de la violación de unique con relectura y test dedicado.
- [Mapeo de conflictos] → reutilizar el handler de C-04 para `ObjectOptimisticLockingFailureException` y violaciones de `EXCLUDE`, evitando `500` en el canal público.
- [Límite de 31 días sin respaldo en la KB] → tratarlo como supuesto técnico; si el negocio lo rechaza, ajustar el validador y el spec, sin cambiar el resto del contrato.
- [Inconsistencia de la KB] → la ruta canónica la fija el spec; la corrección de `02_descripcion_general.md` queda como follow-up de documentación.

## Migration Plan

1. Confirmar que C-03, C-04, C-05 y C-06 están cerrados y sus contratos son los esperados, incluido el `permitAll` de C-03 para `/api/public/**` (C-07 no modifica esa cadena).
2. Crear la rama `feature/c07-public-channel` desde `main` actualizado; sin tocar carpetas de otros changes.
3. Aplicar V2 sobre una base en V1 (dev y Testcontainers), verificar `ddl-auto=validate` y los tests de unicidad. En dev se puede revertir dropeando la columna; en producción cualquier corrección va en una nueva migración versionada.
4. Desplegar con los valores por defecto del rate limit y verificar que `GET /api/health` y las rutas de staff conservan su comportamiento.
5. Entregar el contrato a C-11; la interfaz pública se implementa en ese change, no acá.

## Open Questions

- ¿Dónde se modelará finalmente la asignación fija profesional-sillón de Q-03? No bloquea C-07 porque el paciente no envía `chairId`; solo cambiaría el selector interno.
- ¿Se confirma el límite de 31 días para consultar disponibilidad? No está en `knowledge-base/05_reglas_de_negocio.md`; se mantiene como supuesto técnico (rango mayor → `400`) hasta que el negocio lo valide o lo reemplace por otro criterio.
- ¿Habrá proxy inverso que requiera confiar en `X-Forwarded-For`? Depende del despliegue; hoy se usa `RemoteAddr`.
- ¿Se corrige `02_descripcion_general.md` en un change de documentación separado? Recomendación: sí, para que la KB vuelva a ser única fuente de verdad.

## UI Mockups

- Design system revision: n/a (no hay cambios visuales).
- Decision: no (no UI).
- Mockups: n/a.
- Approval: n/a.
- Preview: n/a.
- Visual verify: n/a.
