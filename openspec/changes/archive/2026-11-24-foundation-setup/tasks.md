# Tasks

## 1. Precondiciones y verificación de entorno

- [x] 1.1 Verificar `java -version >= 17` (JDK 26 en `C:\Program Files\Java\jdk-26.0.2.1`) y documentar en README que el build usa `JAVA_HOME` apuntando a esa ruta con `--release 17`; si falta, bloquear el change y reportar (IN-04).
- [x] 1.2 Verificar Node.js >= 20 y npm disponibles; documentar versiones mínimas en README.

## 2. Backend (Spring Boot 3.3 + Gradle)

- [x] 2.1 Crear `backend/` con Gradle wrapper 8.7 (`gradlew`, `gradlew.bat`, `gradle/wrapper/*`), `settings.gradle` (rootProject.name = 'turnos') y `build.gradle` con dependencias Web, Validation, Data JPA, Flyway, PostgreSQL driver, Testcontainers (test), JUnit 5.
- [x] 2.2 Crear `TurnosApplication.java` en `ar.edu.turnos` y `application.yml` con perfil `dev` por defecto, datasource desde env, Flyway habilitado, `ddl-auto=none`, zona horaria `America/Argentina/Buenos_Aires`.
- [x] 2.3 Crear controller `HealthController` con `GET /api/health` devolviendo `{ "status": "UP" }` y test unitario que verifica 200 + body.
- [x] 2.4 Crear carpeta `backend/src/main/resources/db/migration/` con `.gitkeep` y README indicando que V1 se agrega en C-02.
- [x] 2.5 Configurar `.gitignore` para `backend/build/`, `.gradle/`, `*.class`.
- [x] 2.6 Verificar `./gradlew bootRun` arranca y `curl http://localhost:8080/api/health` responde 200 (ejecución manual documentada).

## 3. Frontend (Vite + TypeScript estricto)

- [x] 3.1 Crear `frontend/` con `package.json`, `tsconfig.json` (strict, noImplicitAny, strictNullChecks), `vite.config.ts` con outDir `../backend/src/main/resources/static` y emptyOutDir true.
- [x] 3.2 Crear `src/main.ts` mínimo (placeholder) y `index.html` básico que importe tokens del design system si aplica.
- [x] 3.3 Verificar `npm install` y `npm run build` compilan sin errores de tipos y emiten estáticos en la ruta configurada.
- [x] 3.4 Configurar `.gitignore` para `frontend/node_modules/`, `frontend/dist/`.

## 4. Infraestructura y CI

- [x] 4.1 Crear `docker-compose.yml` con servicio PostgreSQL 15 (volumen nombrado, healthcheck `pg_isready`, puerto 5432) y `.env` no versionado.
- [x] 4.2 Crear `.env.example` con todas las variables de `knowledge-base/08_arquitectura_propuesta.md` §Variables de entorno y placeholders no sensibles (sin valores reales).
- [x] 4.3 Crear `.github/workflows/ci.yml` con jobs paralelos `backend-test` (Temurin 17, Gradle cache, `./gradlew test`, servicio Postgres 15) y `frontend-test` (Node 20, npm cache, `npm ci`, `npm run build`).
- [x] 4.4 Verificar que el workflow YAML es válido (acción manual o `actionlint` si disponible) y que los jobs no dependen entre sí.

## 5. Documentación y cierre

- [x] 5.1 Actualizar README.md del proyecto con instrucciones de arranque (backend, frontend, docker-compose) y notas de JDK.
- [x] 5.2 Registrar en CHANGES.md que C-01 pasa a `[x]` con evidencia (comando y resultado) una vez verificado.
- [x] 5.3 Confirmar que no se commitearon secretos (`.env` ignorado) y que el diff no incluye artefactos de build.

## Workflow follow-up

- Archivar el change tras la revisión del equipo.
- Verificar el resultado archivado.