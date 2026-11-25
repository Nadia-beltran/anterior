# Spec Delta

## Purpose

Autenticar al personal del consultorio y establecer su identidad, rol y clínica para las rutas de staff.

## ADDED Requirements

### Requirement: Origen y credenciales de sesión
En producción, Spring Boot SHALL servir el frontend y la API desde el mismo origen HTTPS. En desarrollo con Vite, la API SHALL permitir solicitudes CORS con credenciales únicamente desde el origen exacto configurado en `CORS_ORIGIN`. El cliente SHALL usar `credentials: 'include'` en llamadas directas desde Vite a login, refresh y logout.

#### Scenario: Origen exacto de Vite
- **WHEN** el navegador envía el preflight JSON y las solicitudes de sesión desde el origen configurado
- **THEN** la API devuelve ese origen exacto y `Access-Control-Allow-Credentials: true`, y el navegador acepta la cookie de login, la usa y reemplaza en refresh, y procesa su expiración al cerrar sesión.

#### Scenario: Origen no permitido
- **WHEN** un origen distinto por esquema, host o puerto solicita acceso CORS con credenciales, o `CORS_ORIGIN` está ausente
- **THEN** la API omite la autorización CORS para esa solicitud.

#### Scenario: Sesión en producción
- **WHEN** el frontend servido por Spring Boot llama a la API en el mismo origen HTTPS
- **THEN** login, refresh y logout funcionan sin depender de CORS y la cookie emitida lleva `HttpOnly` y `Secure`.

### Requirement: Inicio de sesión del staff
El sistema SHALL autenticar usuarios activos mediante email y contraseña validada contra su hash bcrypt. La contraseña SHALL quedar fuera de la persistencia y de los logs.

#### Scenario: Credenciales válidas
- **WHEN** un usuario activo presenta credenciales válidas en `POST /api/auth/login`
- **THEN** recibe 200 con `{accessToken, expiresIn}`, un JWT vigente por 15 minutos y un refresh opaco en cookie `HttpOnly`, `SameSite=Lax` y `Path=/api/auth`. El refresh vence a los siete días del login.

#### Scenario: Credenciales inválidas o cuenta inactiva
- **WHEN** el email es desconocido, la contraseña es incorrecta, la cuenta está inactiva o el vínculo profesional–clínica de un `DENTIST` es incoherente
- **THEN** el login responde 401 con un error genérico y omite la emisión de tokens.

### Requirement: Límite de intentos de login
El sistema SHALL contar fallos de login con límites independientes y configurables por email e IP, con valores iniciales de cinco por email y veinte por IP en quince minutos. SHALL usar la IP directa mientras no haya un proxy de confianza configurado.

#### Scenario: Límite alcanzado
- **WHEN** llega el siguiente intento tras agotar cualquiera de los cupos
- **THEN** recibe 429.

#### Scenario: Ventana recuperada
- **WHEN** expira la ventana del límite y se presenta una solicitud dentro del cupo
- **THEN** la solicitud vuelve a evaluarse según sus credenciales.

### Requirement: Renovación con rotación
El sistema SHALL almacenar el hash del refresh en PostgreSQL y consumirlo atómicamente al emitir su reemplazo junto con un nuevo JWT de acceso. El reemplazo SHALL mantener el vencimiento original.

#### Scenario: Renovación válida
- **WHEN** `POST /api/auth/refresh` recibe un refresh vigente sin consumir de una cuenta activa
- **THEN** responde 200 con `{accessToken, expiresIn}` y reemplaza la cookie de refresh.

#### Scenario: Reuso de un refresh rotado
- **WHEN** se presenta un refresh consumido
- **THEN** recibe 401 y el sucesor sigue vigente.

#### Scenario: Renovación inválida
- **WHEN** el refresh falta, expiró, fue revocado, fue consumido o pertenece a una cuenta inactiva
- **THEN** la renovación responde 401 y omite la emisión de tokens.

#### Scenario: Renovación concurrente
- **WHEN** llegan varias solicitudes de renovación simultáneas con el mismo refresh
- **THEN** como máximo una emite tokens.

### Requirement: Cierre de sesión
El sistema SHALL invalidar el refresh de la sesión presentada en `POST /api/auth/logout` y limpiar su cookie.

#### Scenario: Cierre de una sesión vigente
- **WHEN** el cliente cierra una sesión con un refresh vigente
- **THEN** el cliente recibe una indicación para borrar la cookie y un intento posterior de renovar ese refresh recibe 401.

#### Scenario: Estado HTTP y vigencia del JWT tras logout
- **WHEN** se cierra una sesión con un refresh vigente
- **THEN** la respuesta es 204 sin cuerpo y la cookie se expira con el mismo nombre, dominio y ruta usados al emitirla. El JWT ya emitido conserva su vigencia si sigue siendo válido para la cuenta.

### Requirement: Identidad y autorización del staff
El sistema SHALL exigir un JWT de acceso válido en rutas de staff, resolver la clínica a partir de la identidad autenticada y aplicar los permisos de `RECEPTION` y `DENTIST`.

#### Scenario: Contexto autenticado para turnos y agenda
- **WHEN** una solicitud supera la autenticación en una ruta de staff
- **THEN** la aplicación recibe el identificador del usuario, su clínica, su rol y para `DENTIST` el UUID persistido en `User.getProfessionalId()`. Para `RECEPTION`, el identificador profesional puede estar ausente.

#### Scenario: Consulta de identidad
- **WHEN** un usuario autenticado consulta `GET /api/auth/me`
- **THEN** recibe 200 con `{userId, role, clinicId}`.

#### Scenario: Cuenta o asociación obsoleta
- **WHEN** una solicitud protegida presenta un JWT de una cuenta inactiva, con rol o clínica distintos de los actuales, o de un `DENTIST` con vínculo profesional–clínica incoherente
- **THEN** recibe 401 genérico.

#### Scenario: Consulta de identidad sin token
- **WHEN** el cliente consulta `GET /api/auth/me` sin JWT de acceso
- **THEN** recibe 401 sin datos de identidad.

#### Scenario: Credencial de acceso inválida
- **WHEN** una solicitud a una ruta de staff omite el JWT o presenta uno vencido, alterado o de tipo incorrecto
- **THEN** recibe 401.

#### Scenario: Rol insuficiente
- **WHEN** `RECEPTION` intenta acceder a una operación reservada a `DENTIST`
- **THEN** recibe 403.

#### Scenario: Rol suficiente
- **WHEN** `DENTIST` presenta un JWT válido para una operación reservada a su rol
- **THEN** la autorización de rol permite llegar al caso de uso, que evalúa sus propias reglas de negocio.

#### Scenario: Aislamiento de clínica
- **WHEN** una solicitud autenticada aporta un identificador de clínica diferente al de su identidad
- **THEN** ese dato no amplía su alcance sobre otra clínica.

#### Scenario: Monitoreo del servicio
- **WHEN** un cliente llama a `GET /api/health` sin credenciales
- **THEN** recibe la respuesta pública prevista por la spec de health-check.
