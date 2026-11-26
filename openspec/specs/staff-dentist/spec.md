# staff-dentist Specification

## Purpose

Interfaz de gestión del consultorio para el odontólogo (dueño): recursos, horarios, bloqueos y auditoría, con RBAC y manejo de datos ficticios.

## Requirements

### Requirement: Visibilidad restringida al odontólogo (dueño)
La UI de gestión SHALL mostrarse solo a usuarios con rol `DENTIST`; recepción no ve botones de edición ni la pantalla de auditoría.

#### Scenario: Recepción no ve gestión
- **WHEN** un usuario con rol `RECEPTION` accede a la aplicación
- **THEN** las pantallas de gestión y auditoría no son accesibles y no se muestran botones de edición

#### Scenario: Odontólogo ve gestión
- **WHEN** un usuario con rol `DENTIST` accede a la aplicación
- **THEN** las pantallas de gestión y auditoría son accesibles

### Requirement: Validación de duración de prestación
El formulario de alta de prestación SHALL validar que la duración esté entre 5 y 480 minutos.

#### Scenario: Duración inválida
- **WHEN** se intenta crear una prestación con duración fuera de 5-480
- **THEN** se muestra un mensaje de error en texto y no se crea

### Requirement: Sillón duplicado rechazado
El alta de sillón SHALL rechazar nombres duplicados dentro del consultorio.

#### Scenario: Nombre duplicado
- **WHEN** se intenta crear un sillón con un nombre ya existente
- **THEN** se muestra un mensaje de error en texto y no se crea

### Requirement: Bloqueo con vista previa de impacto
Al crear un bloqueo, la UI SHALL listar los turnos afectados antes de confirmar.

#### Scenario: Impacto listado
- **WHEN** se crea un bloqueo que se superpone con turnos existentes
- **THEN** se muestra la lista de turnos afectados antes de confirmar

### Requirement: Auditoría filtrada
La pantalla de auditoría SHALL permitir filtrar por entidad y rango de fechas.

#### Scenario: Filtro por entidad
- **WHEN** el usuario filtra por entidad `Appointment`
- **THEN** solo se muestran eventos de esa entidad

### Requirement: Sin endpoints de catálogo inventados
La UI SHALL no llamar a endpoints inexistentes; mostrará placeholders/IDs y usará datos ficticios en tests.

#### Scenario: Placeholder sin endpoint
- **WHEN** no existe un endpoint de catálogo
- **THEN** la UI muestra un placeholder o ID, sin realizar la llamada

### Requirement: Ficha clínica y seña fuera del MVP
Los accesos a ficha clínica y seña SHALL mostrarse deshabilitados o omitidos, sin inventar endpoints.

#### Scenario: Acceso deshabilitado
- **WHEN** se renderiza la ficha de un turno
- **THEN** el botón de ficha clínica y el de registrar seña aparecen deshabilitados o no se renderizan
