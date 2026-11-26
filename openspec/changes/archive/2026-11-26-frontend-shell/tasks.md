# Tasks

## 1. Setup

- [x] 1.1 Ajustar `frontend/package.json` y `frontend/tsconfig.json` si hace falta (verificar `npm run build` y `npm test` pasan)
- [x] 1.2 Crear estructura `frontend/src/shared/` según design.md y verificar árbol de archivos

## 2. Formateadores

- [x] 2.1 Implementar `shared/formatters/date.ts` (`formatDate`) con zona `America/Argentina/Buenos_Aires` y test en Vitest
- [x] 2.2 Implementar `shared/formatters/money.ts` (`formatMoney`) y test en Vitest

## 3. Sesión y cliente HTTP

- [x] 3.1 Implementar `shared/auth/session.ts` (token en memoria, expiresAt) y test
- [x] 3.2 Implementar `shared/api/problem.ts` (`ProblemDetailError`) y test de parseo
- [x] 3.3 Implementar `shared/api/http.ts` con refresh automático y reintento, test de refresco

## 4. Router y guard

- [x] 4.1 Implementar `shared/router/router.ts` mínimo y `shared/guards/sessionGuard.ts`
- [x] 4.2 Test Vitest: guard redirige sin sesión

## 5. Layout y estados UI

- [x] 5.1 Implementar `shared/layout/layout.ts` (topbar + sidebar) importando tokens.css
- [x] 5.2 Implementar `shared/ui/states.ts` (carga, vacío, error)
- [x] 5.3 Reescribir `frontend/src/main.ts` para montar router y layout

## 6. Verificación

- [x] 6.1 Ejecutar `npm run build` y `npm test` y verificar todo verde