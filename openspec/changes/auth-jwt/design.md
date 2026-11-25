# Design

## Context

C-02 ya ofrece `UserRepository.findByEmail` y usuarios con rol, clínica, profesional asociado y estado activo. El backend tiene Spring Security Crypto y el seed dev genera hashes bcrypt con el coste por defecto. La aplicación aún carece de filtro JWT y persistencia de sesiones de renovación. La spec de salud exige acceso público a `GET /api/health`.

## Goals / Non-Goals

- Centralizar autenticación HTTP y autorización de métodos en Spring Security. Los casos de uso en `application` administran login y sesión. Los controllers exponen DTOs.
- Entregar un principal reutilizable por los cambios de negocio. C-04 aplicará la restricción de turnos propios de RN-AU-03. El límite de rutas públicas de reserva de RN-AU-05 se abordará con esas rutas.

## Decisions

- Verificar los hashes bcrypt existentes con su coste codificado. Configurar coste 12 para los hashes nuevos, incluido el seed dev, y mantener compatibilidad con los usuarios de C-02.
- Resolver el principal y el alcance de clínica a partir de un JWT validado. Usar `@PreAuthorize` para permisos de rol y conservar un caso de prueba explícito para la ruta pública de salud.
- Guardar el access token en memoria del cliente y transportar el refresh mediante cookie. Configurar la clave de firma fuera del repositorio.

- **Roles confirmados por Melanie.** C-03 autentica a `RECEPTION` y `DENTIST`, según la KB 03 y el enum de C-02. El paciente es el tercer actor del dominio y usa el canal público.

## Decisiones aprobadas por Melanie

### Renovación

- **Documentación.** C-03 exige rotación, vigencia de siete días y cookie `HttpOnly`. La KB 08 identifica el JWT como token de acceso.
- Refresh opaco aleatorio, hash en PostgreSQL y rotación atómica. Mantener el vencimiento de siete días desde login. El reuso devuelve 401 y el sucesor sigue vigente.

### Cierre y cambios de cuenta

- **Documentación.** C-03 exige invalidar el refresh en logout y emitir access JWT de 15 minutos. La KB 05 exige JWT válido para staff y permisos según rol.
- Logout invalida el refresh, expira la cookie y devuelve 204. El JWT conserva su vencimiento de hasta 15 minutos. En cada solicitud protegida, verificar cuenta activa y comparar rol y clínica actuales con el JWT. Rechazar con 401 si quedó obsoleto.

### Origen y CORS confirmados

- **Producción.** Spring Boot sirve el frontend y la API en el mismo origen sobre HTTPS, conforme a la KB 08. El cliente usa rutas relativas y la cookie de refresh se emite con `HttpOnly` y `Secure`.
- **Desarrollo con Vite.** Cuando Vite llama directamente a la API, C-03 configura CORS con credenciales únicamente para el origen exacto de `CORS_ORIGIN` (esquema, host y puerto). El ejemplo de la KB es `http://localhost:5173`. Aplicar la misma política al preflight y a la solicitud real. Si falta la configuración, denegar el acceso con credenciales entre orígenes.
- **Cliente.** En llamadas directas desde Vite, usar `credentials: 'include'` en login, refresh y logout. Así el navegador puede aceptar la cookie de login, enviarla y reemplazarla en refresh y enviar y procesar su borrado en logout. Para desarrollo local por HTTP, usar el mismo hostname en Vite y la API (por ejemplo, `localhost` en ambos) y reservar la excepción a `Secure` al perfil de desarrollo local.

### Cookie y API

- **Documentación.** C-03 define login, refresh, logout y me. La KB 07 indica access token en memoria y encabezado `Authorization: Bearer` para solicitudes de staff.
- Usar `HttpOnly`, `SameSite=Lax`, `Path=/api/auth`, `Secure` en producción y validación exacta del origen. Login y refresh devuelven `{accessToken, expiresIn}` con vigencia en segundos, `/me` devuelve `{userId, role, clinicId}` y logout devuelve 204.

### Límite de login

- **Documentación.** C-03 exige una ventana por IP y email en login. RN-AU-05 aborda además las rutas públicas de reserva.
- Límites independientes y configurables de cinco fallos por email y veinte por IP cada quince minutos. Cuando se agota un cupo, el siguiente intento devuelve 429. Usar la IP directa mientras no haya un proxy de confianza configurado.

## Contrato de autenticación para C-04

Melanie es responsable de C-03. Nadia consume este contrato desde C-04, donde se implementan las reglas de turnos y agenda.

### Origen verificado de `professionalId`

- C-02 guarda la asociación en `app_user.professional_id`. `UserJpaEntity` lee la columna y `UserMapper.toDomain` la copia a `User.getProfessionalId()`. El adaptador aplica ese mapeo al buscar por email o por ID. El seed dev asigna al usuario `DENTIST` el ID del profesional persistido.
- V1 exige que todo `DENTIST` tenga un `professional_id` y que el profesional exista. La FK referencia solo `professional(id)`, por lo que V1 permite asociar un profesional de otra clínica. `RECEPTION` puede tener la columna nula.
- Para construir el principal `DENTIST`, validar que el profesional asociado pertenezca a la misma clínica. Ante una asociación ausente o incoherente, devolver 401 genérico. Para `RECEPTION`, el principal puede carecer del ID profesional.

### Interfaz para Nadia

- Las rutas de staff de turnos y agenda usan `Authorization: Bearer <accessToken>`. C-03 entrega a los casos de uso un principal con `userId` y `clinicId` de tipo UUID, `role` del enum de C-02 y `professionalId` de tipo UUID obligatorio para `DENTIST`. C-03 verifica la clínica contra el usuario autenticado para evitar usar un JWT con alcance de clínica desactualizado. El principal es el contrato de integración, independientemente de cómo se representen internamente los claims o el JSON de `/me`.
- C-03 devuelve 401 ante credenciales ausentes o inválidas y 403 cuando el rol autenticado carece del permiso de la operación. C-04 usa la clínica del principal como límite de consulta y operación, y verifica en sus casos de uso que `DENTIST` opere solo sobre turnos de su `professionalId` conforme a RN-AU-03. El identificador profesional recibido en una consulta o en el cuerpo nunca amplía ese alcance.
- Si la cuenta se desactiva o su rol o clínica difieren del JWT, la siguiente solicitud devuelve 401. Tras logout, un JWT válido conserva su vigencia hasta expirar.
- Las reglas del refresh, la cookie y el límite de login se resuelven en C-03. C-04 consume el principal autenticado y los resultados 401/403.

## Criterios de aceptación

- **Login.** Con credenciales válidas, 200 con `accessToken` y `expiresIn: 900` y el refresh solo en cookie. Con un `DENTIST` cuya asociación cruza clínicas, 401 sin emitir credenciales. Verificar bcrypt coste 12 para hashes nuevos y compatibilidad con los existentes.
- **Refresh.** Una renovación conserva el vencimiento original. Reusar el refresh consumido devuelve 401 y el sucesor sigue siendo utilizable.
- **Logout.** Devuelve 204 y expira la cookie. El refresh invalidado devuelve 401 y el access token conserva su vigencia si la cuenta y sus atributos siguen vigentes.
- **Me.** Con un JWT válido, 200 con `userId`, `role` y `clinicId` de la identidad autenticada. Aplicar en la siguiente solicitud los cambios de estado y rol según la política aprobada.
- **Permisos.** Verificar con usuarios ficticios de dos clínicas que se entrega a cada caso de uso la clínica del principal. Para `DENTIST` con vínculo válido, verificar que el UUID coincide con el almacenado en C-02 aunque la solicitud incluya otro profesional. Ante un vínculo incoherente, verificar que la solicitud termina sin invocar el caso de uso.

## Risks / Trade-offs

- Dos renovaciones simultáneas pueden intentar consumir la misma sesión. Verificar el resultado con PostgreSQL real y una prueba de concurrencia.
- El cambio de coste bcrypt puede afectar al seed dev. Cubrir el login con un hash anterior de C-02 y con uno nuevo.
- La política de cookie depende del origen de despliegue. Verificar los atributos de emisión y borrado y la protección de las operaciones de sesión tras acordar el entorno.

## Migration Plan

Agregar una migración Flyway versionada y probarla sobre una base con V1. Una reversión de la aplicación puede conservar la tabla aditiva.
