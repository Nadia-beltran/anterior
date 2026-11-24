# Proposal

## Why

El repositorio hoy solo contiene documentación, knowledge base, design system y configuración de OpenSpec: no existe código ejecutable ni infraestructura de build. Sin el scaffolding del monorepo no es posible iniciar ningún change posterior (C-02 depende de C-01). Se necesita una base mínima que arranque el backend Spring Boot, compile el frontend TypeScript y provea PostgreSQL para desarrollo, con CI que valide ambos lados.

## What Changes

- Estructura de monorepo: `backend/`, `frontend/`, `docs/`, `knowledge-base/` (existente), `design-system/` (existente).
- `backend/`: proyecto Spring Boot 3.3 (Gradle wrapper, Java 17 con `--release 17`), paquete base `ar.edu.turnos`, endpoint `GET /api/health` que responde `200 OK`, Flyway inicializado en `src/main/resources/db/migration` (carpeta vacía con README/placeholder para V1 en C-02).
- `frontend/`: proyecto Vite + TypeScript vanilla, `tsconfig` estricto (`noImplicitAny`, `strict`), build emitiendo estáticos a `backend/src/main/resources/static/`.
- `.env.example` con todas las variables de `knowledge-base/08_arquitectura_propuesta.md` §Variables de entorno y sin valores reales.
- `docker-compose.yml` con PostgreSQL 15 para desarrollo local.
- CI en GitHub Actions: jobs paralelos `backend-test` y `frontend-test`.
- Verificación de `java -version >= 17` en el build; si falta, el change se bloquea y se reporta (ver `knowledge-base/10_preguntas_abiertas.md` §IN-04).
- No se agregan entidades, migraciones de dominio ni autenticación: eso corresponde a C-02 y siguientes.

## Capabilities

### New Capabilities

- `health-check`: endpoint `GET /api/health` que reporta el estado del servicio (liveness/readiness básico) y responde `200 OK` cuando el backend está operativo.

### Modified Capabilities

- (ninguna)

## Impact

- Código nuevo en `backend/` y `frontend/`; configuración en `.github/workflows/`, `docker-compose.yml`, `.env.example`.
- Dependencias nuevas: Spring Boot 3.3 (Web, Validation, Actuator opcional), Gradle 8.7 wrapper, Vite 5, TypeScript 5.
- No afecta specs existentes (no hay specs previas en el proyecto).
- Bloqueante conocido: JDK 17+ no instalado en PATH; se documenta uso de `JAVA_HOME` apuntando a `C:\Program Files\Java\jdk-26.0.2.1` y compilación con `--release 17`.