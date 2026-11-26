# Design

## Context

Zona permitida: `frontend/src/features/admin/` y `frontend/src/features/clinical/`, más registro mínimo de rutas. Reutiliza `shared/` de C-08. No existen endpoints de catálogo/auditoría/bloqueos; la UI se diseña contra los contratos del modelo de datos (KB 04) y usa datos ficticios en tests. RBAC por rol (C-03): solo `DENTIST` ve gestión.

## Goals / Non-Goals

**Goals:**
- Pantallas de gestión (profesionales, sillones, prestaciones, horarios) con validaciones.
- Gestión de bloqueos con vista previa de impacto.
- Pantalla de auditoría con filtros.
- Visibilidad por rol.
- Accesos a ficha/seña deshabilitados (fuera del MVP).

**Non-Goals:**
- No inventar endpoints backend; mostrar placeholders/IDs.
- No implementar ficha clínica ni seña (post-MVP).
- No tests con backend real.

## Decisions

### Renderizado
DOM imperativo, reutilizando layout de C-08. Componentes como funciones.

### Estado
Estado local con store mínimo. Datos de catálogo se mantienen en memoria (mock) hasta que existan endpoints.

### Validaciones
- Duración de prestación: 5–480 (validación client-side, espejo del CHECK del modelo).
- Sillón duplicado: comparación case-insensitive por nombre dentro del consultorio.

### RBAC
Leer rol desde `GET /api/auth/me` (ya en session). Si rol !== `DENTIST`, ocultar rutas y botones de gestión.

### Tests
Vitest con jsdom y datos ficticios. Se testean funciones puras de validación y filtrado.

## Risks / Trade-offs

- [Sin backend] → la UI es demostrativa; se conectará cuando existan los endpoints.
- [Datos en memoria] → se pierden al recargar; aceptable para MVP frontend.

## Migration Plan

No aplica.

## Open Questions

Ninguna.