# Design

## Context

Estado actual: el repositorio no tiene código ejecutable; solo documentación, KB, design system y OpenSpec. La KB (`knowledge-base/02_descripcion_general.md`, `knowledge-base/08_arquitectura_propuesta.md`) define stack, estructura hexagonal y variables de entorno. El JDK disponible es Java 26.0.2.1 en `C:\Program Files\Java\jdk-26.0.2.1` (no en PATH); Spring Boot 3.3 soporta oficialmente Java 17/21, por lo que se compila con `--release 17`. Node 26 / npm 11 disponibles. Ver proposal.md para la motivación.

## Goals / Non-Goals

**Goals:**
- Dejar un backend Spring Boot 3.3 que arranque con `./gradlew bootRun` y responda `200` en `/api/health`.
- Dejar un frontend Vite + TypeScript estricto que compile a `backend/src/main/resources/static/`.
- Proveer PostgreSQL 15 vía docker-compose para desarrollo.
- Proveer CI con jobs paralelos `backend-test` y `frontend-test`.
- Inicializar Flyway (carpeta `db/migration` vacía, lista para V1 en C-02).

**Non-Goals:**
- No entidades de dominio, migraciones de negocio ni seed (C-02).
- No autenticación/autorización (C-03).
- No UI funcional más allá del scaffolding; no cambios visuales en esta entrega.
- No configuración de producción (HTTPS, HSTS, backups) ni despliegue.

## Decisions

1. **Build backend con Gradle wrapper (8.7) y Java 17 target.**
   - Decisión: usar `./gradlew` con `sourceCompatibility`/`targetCompatibility` 17 y `--release 17` en el compilador, ejecutando con JDK 26 local.
   - Alternativa: instalar JDK 17 global. Rechazada: no se puede instalar sin pedido; JDK 26 ya disponible y `--release 17` garantiza compatibilidad binaria.
   - Riesgo: APIs nuevas de JDK 26 no deben usarse en código; los tests de estilo/checkstyle no están incluidos en este change.

2. **Health endpoint vía Spring MVC + un controller simple.**
   - Decisión: `@RestController` en `infrastructure.web` (o `web`) con `GET /api/health` que devuelve `{ "status": "UP" }`. Sin Spring Actuator en este change para mantener dependencias mínimas; se puede agregar en C-02+.
   - Alternativa: Spring Boot Actuator `/actuator/health`. Rechazada: introduce prefijo distinto y configuración extra; el spec exige `/api/health`.

3. **Frontend emite a `backend/src/main/resources/static/`.**
   - Decisión: `vite.config.ts` con `build.outDir` apuntando a esa ruta (relativa `../backend/src/main/resources/static`), `emptyOutDir: true`. `tsconfig` con `strict: true`, `noImplicitAny: true`, `strictNullChecks: true`.
   - Alternativa: copiar estáticos en CI. Rechazada: el despliegue MVP asume estáticos servidos por Spring; build directo simplifica.

4. **docker-compose con Postgres 15.**
   - Decisión: servicio `postgres:15` con volumen nombrado, puerto 5432, variables desde `.env` (con defaults seguros solo para dev). Healthcheck con `pg_isready`.
   - No se incluye el backend en compose (solo DB) para mantener el change acotado.

5. **CI GitHub Actions.**
   - Decisión: dos jobs paralelos `backend-test` (setup JDK 17 via Temurin, `./gradlew test`, servicio Postgres 15 para tests futuros) y `frontend-test` (Node 20, `npm ci`, `npm run build`, `npm test` si existe). Cache de Gradle y npm.
   - JDK en CI: Temurin 17 (disponible en runners); local usa 26 con `--release 17`.

6. **Flyway inicializado pero sin migraciones.**
   - Decisión: dependencia Flyway + carpeta `db/migration` con `.gitkeep`/README. Spring Boot `spring.flyway.enabled=true` y `spring.jpa.hibernate.ddl-auto=validate` (sin entidades aún, validate no falla con esquema vacío en Spring Boot 3.3? Se configura `ddl-auto=none` hasta C-02 para evitar fallo; se deja `validate` comentado o se usa `none` con nota). Decisión final: `ddl-auto=none` en este change, cambiar a `validate` en C-02 cuando existan entidades.

7. **Variables de entorno.**
   - `.env.example` lista todas las variables de la KB §Variables de entorno con placeholders no sensibles (`cambiar-en-local`, etc.) y sin valores reales. `.env` en `.gitignore`.

## Risks / Trade-offs

- [JDK 26 vs Spring Boot 3.3 no soportado oficialmente] → Mitigación: `--release 17`, no usar APIs nuevas; CI usa Temurin 17 para validar.
- [Flyway con `ddl-auto=none` ahora, `validate` después] → Mitigación: documentado en application.yml con comentario; C-02 actualiza.
- [Ruta de salida del frontend acoplada al backend] → Mitigación: documentado; si se separa despliegue, ajustar outDir.
- [Sin tests de integración aún (no hay BD en tests)] → Aceptable: C-01 solo scaffolding; CI levanta Postgres para cambios futuros.

## Migration Plan

No aplica (change greenfield, sin datos existentes). Rollback: eliminar directorios `backend/`, `frontend/` y archivos de infraestructura; el repo vuelve al estado documental.

## Open Questions

- Ninguna que bloquee; las preguntas abiertas de la KB (Q-03, RN-AG-09, concurrencia, IN-01, IN-04) se resuelven en changes posteriores.

## UI Mockups

- Design system revision: 2 (aprobada, "Estudio Sonrisa").
- Decision: no (no UI) — C-01 no incluye cambios visuales; solo scaffolding de infraestructura.
- Mockups: n/a
- Approval: n/a
- Preview: n/a
- Visual verify: n/a