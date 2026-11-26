# Tasks

## 1. Setup

- [x] 1.1 Crear estructura `frontend/src/features/agenda/` y `frontend/src/features/appointments/` y verificar árbol

## 2. Lógica pura y tests

- [x] 2.1 Implementar agrupación por profesional y test (Vitest)
- [x] 2.2 Implementar filtrado de cancelados por defecto y test
- [x] 2.3 Implementar validación del formulario de creación y test
- [x] 2.4 Implementar manejo de 409 con alternativas y test

## 3. Vistas

- [x] 3.1 Vista diaria consumiendo `/api/agenda` con filtros y navegación de fechas
- [x] 3.2 Vista semanal con cambio de semana
- [x] 3.3 Huecos libres con duración
- [x] 3.4 Formulario de creación con duración derivada y manejo de 409
- [x] 3.5 Diálogos de reprogramación y cancelación con motivo

## 4. Responsive

- [x] 4.1 Estilos responsive 390/1440 y tap targets ≥ 44 px; test de ancho

## 5. Verificación

- [x] 5.1 Registrar rutas en router compartido y ejecutar `npm run build` y `npm test`