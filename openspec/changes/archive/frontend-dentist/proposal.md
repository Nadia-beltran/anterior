# Proposal

## Why

El odontólogo (dueño) necesita configurar el consultorio (profesionales, sillones, prestaciones, horarios) y gestionar bloqueos y auditoría. Sin esta interfaz, el RBAC y las reglas de agenda no son operables por el dueño. La agenda (C-09) y el shell (C-08) ya están listos; falta la capa de gestión.

## What Changes

- Nueva feature `frontend/src/features/admin/` y `frontend/src/features/clinical/` con pantallas de gestión.
- ABM de profesionales, sillones, prestaciones (con validación de duración 5–480 min) y horarios de trabajo.
- Gestión de bloqueos de agenda con vista previa de turnos afectados.
- Pantalla de auditoría con filtros por entidad y rango de fechas.
- Visibilidad restringida al rol `DENTIST` (dueño); recepción ve la UI sin botones de edición o no la ve.
- Nota de alcance: ficha clínica y seña están fuera del MVP consolidado; los accesos se omiten o se muestran deshabilitados, sin inventar endpoints.
- Los endpoints de catálogo/auditoría/bloqueos NO existen aún en el backend: la UI se construye contra contratos esperados y usa datos ficticios/mock en tests, sin inventar llamadas a endpoints inexistentes en producción.

## Capabilities

### New Capabilities

- `staff-dentist`: interfaz de gestión del consultorio para el odontólogo (dueño): recursos, bloqueos y auditoría.

### Modified Capabilities

(none)

## Impact

- Código afectado: `frontend/src/features/admin/`, `frontend/src/features/clinical/` y registro mínimo de rutas.
- Endpoints consumidos: ninguno de catálogo existe aún. Se consumirán cuando se implementen (futuro). La UI se diseña contra los contratos del modelo de datos (KB 04) y muestra placeholders/IDs.
- Reutiliza `shared/` de C-08. Respeta RBAC de C-03 (rol DENTIST).