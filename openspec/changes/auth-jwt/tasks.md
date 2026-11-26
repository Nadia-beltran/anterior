# Tasks

## 1. Revisión previa

- [x] 1.1 Resolver las decisiones pendientes del diseño y reflejar los acuerdos en los escenarios, el contrato HTTP y el contrato que consume C-04. Verificar la aprobación explícita de Melanie para iniciar la implementación crítica de C-03.

## 2. Autenticación y autorización

- [x] 2.1 Agregar el caso de uso de login y la emisión de JWT de acceso. Verificar login válido, credenciales inválidas, cuenta inactiva, vigencia de 15 minutos y compatibilidad con los hashes bcrypt de C-02.
- [x] 2.2 Configurar la cadena de seguridad, el principal con clínica y rol y la autorización de métodos. Verificar 401 para acceso ausente, alterado o expirado, 403 por rol, aislamiento de clínica, respuesta segura de `/api/auth/me` y acceso público a `/api/health`.
- [x] 2.3 Vincular el principal al `professionalId` persistido de C-02. Verificar el UUID de un `DENTIST` mediante PostgreSQL Testcontainers, un `RECEPTION` sin asociación y el tratamiento aprobado de asociaciones entre clínicas.

## 3. Sesiones de renovación

- [x] 3.1 Incorporar la persistencia aprobada para sesiones y su migración versionada si corresponde. Verificar el despliegue sobre V1 y la rotación concurrente con PostgreSQL Testcontainers.
- [x] 3.2 Implementar refresh y logout según la política aprobada. Verificar rotación, rechazo de refresh inválido o consumido, revocación al cerrar sesión y atributos y borrado de la cookie.
- [ ] 3.3 Configurar CORS para el origen exacto de `CORS_ORIGIN` en desarrollo e integrar `credentials: 'include'` en las llamadas directas de Vite a login, refresh y logout. Verificar preflight y encabezados para un origen permitido y uno distinto, el ciclo de la cookie en el navegador y la sesión bajo el mismo origen HTTPS en producción.
  > Evidencia parcial (2026-11-26): `JwtAndCorsTest` cubre preflight y origen exacto en `dev`; `ProdSameOriginCorsIntegrationTest` cubre POST y GET same-origin detrás de un proxy TLS sin `X-Forwarded-Proto` en `prod`; `frontend/src/auth.ts` usa `credentials: 'include'`. Sigue pendiente el ciclo real de cookies en navegador con Vite y la sesión HTTPS del mismo origen en producción.

## 4. Límite de login

- [x] 4.1 Aplicar la política aprobada por IP y email y documentar sus parámetros. Verificar 429 al superar el límite y recuperación al vencer la ventana.
