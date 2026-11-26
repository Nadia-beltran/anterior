# staff-shell Specification

## Purpose

Provee el esqueleto de la aplicación web de staff: layout, navegación, guard de sesión, cliente HTTP tipado con refresh automático y manejo de ProblemDetail, formateadores compartidos y estados genéricos de carga/vacío/error.

## Requirements

### Requirement: Guard de sesión redirige sin sesión
El sistema SHALL redirigir a la vista de login cuando no exista una sesión válida (access token ausente o rechazado por el backend).

#### Scenario: Sin token redirige a login
- **WHEN** un usuario navega a una ruta protegida sin access token
- **THEN** el router redirige a la vista de login y no renderiza la vista protegida

#### Scenario: Token inválido redirige a login
- **WHEN** el backend responde `401` a `GET /api/auth/me`
- **THEN** el sistema limpia la sesión y redirige a la vista de login

### Requirement: Refresco automático de token antes de expirar
El cliente HTTP SHALL renovar el access token automáticamente antes de su expiración, usando el refresh token en cookie HttpOnly, sin interrumpir la operación en curso.

#### Scenario: Refresco antes de expirar
- **WHEN** una operación se inicia con un access token próximo a expirar (dentro del margen configurado)
- **THEN** el cliente ejecuta `POST /api/auth/refresh` primero y usa el nuevo access token en la operación

#### Scenario: Refresco fallido redirige a login
- **WHEN** el refresh falla (cookie inválida o expirada)
- **THEN** el sistema limpia la sesión y redirige a la vista de login

### Requirement: Manejo de ProblemDetail (RFC 7807)
El cliente HTTP SHALL parsear respuestas `application/problem+json` y exponer un error tipado con status, title y detail.

#### Scenario: Error de negocio se traduce a ProblemDetailError
- **WHEN** el backend responde con content-type `application/problem+json`
- **THEN** el cliente lanza un error tipado que expone `status`, `title` y `detail`

### Requirement: Formateador de fecha con zona horaria
El sistema SHALL formatear fechas en el formato `lun 24 nov, 10:30` usando la zona `America/Argentina/Buenos_Aires`.

#### Scenario: Formateo con zona Argentina
- **WHEN** se formatea un instante UTC correspondiente a `2026-11-24T13:30:00Z`
- **THEN** el resultado es `lun 24 nov, 10:30`

### Requirement: Formateador de importes
El sistema SHALL formatear importes en el formato `ARS 12.500` con separador de miles y sin decimales para valores enteros.

#### Scenario: Importe con separador de miles
- **WHEN** se formatea el número `12500`
- **THEN** el resultado es `ARS 12.500`

### Requirement: Estados genéricos de carga, vacío y error
El sistema SHALL proveer componentes reutilizables para los estados de carga, vacío y error, con texto (no solo color) y accesibles.

#### Scenario: Estado de carga visible
- **WHEN** una vista está esperando datos
- **THEN** se muestra el componente de carga con texto indicativo

#### Scenario: Estado vacío visible
- **WHEN** una consulta devuelve cero resultados
- **THEN** se muestra el componente de vacío con texto indicativo

#### Scenario: Estado de error visible
- **WHEN** una operación falla
- **THEN** se muestra el componente de error con el mensaje del ProblemDetail o un texto genérico

### Requirement: Layout con topbar y sidebar
El sistema SHALL renderizar un layout con topbar (nombre de marca) y sidebar de navegación para las rutas protegidas.

#### Scenario: Layout presente en ruta protegida
- **WHEN** un usuario autenticado accede a una ruta protegida
- **THEN** se renderiza el topbar con el nombre de marca y el sidebar con los enlaces de navegación

### Requirement: Importación de tokens de diseño
Los componentes del shell SHALL importar `design-system/tokens.css` y no usar valores de color literales.

#### Scenario: Sin colores literales
- **WHEN** se revisan los estilos de los componentes del shell
- **THEN** todos los colores provienen de variables CSS de tokens.css