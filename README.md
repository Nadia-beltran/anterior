# Turnos Odontología

Sistema web de agenda y turnos para consultorios odontológicos chicos (1–3 sillones), Argentina.

## Stack

- Backend: Spring Boot 3.3 (Java 17, Gradle 8.7, PostgreSQL 15, Flyway 10)
- Frontend: TypeScript 5 + Vite 5 (estáticos servidos por Spring Boot)

## Requisitos previos

- JDK 17+ para compilar (target `--release 17`). Localmente se usa JDK 26.0.2.1 en `C:\Program Files\Java\jdk-26.0.2.1` con `--release 17`.
  - Nota: Gradle 8.7 soporta ejecución sobre JDK 17–22. Si solo tenés JDK 26, descargá un JDK 17/21 (p. ej. Temurin) y usalo como `JAVA_HOME` para correr Gradle; el bytecode sigue siendo Java 17.
  - Antes de compilar/ejecutar, setear:
    ```powershell
    $env:JAVA_HOME = "C:\Program Files\Java\jdk-26.0.2.1"
    $env:PATH = "$env:JAVA_HOME\bin;$env:PATH"
    ```
- Node.js >= 20 y npm.
- Docker (para PostgreSQL 15).

## Arranque

### Base de datos

```bash
docker compose up -d
```

### Backend

Definí `JWT_SECRET` en el entorno con al menos 32 bytes aleatorios codificados en Base64.
En C-03 el JWT de acceso vence a los **15 minutos (900 segundos)**. `JWT_ACCESS_TTL` todavía no es configurable.

```bash
cd backend
./gradlew bootRun
```

Health check: `curl http://localhost:8080/api/health` → `{"status":"UP"}`.

### Frontend

```bash
cd frontend
npm install
npm run build
```

Los estáticos se emiten a `backend/src/main/resources/static/`.

Para ejecutar Vite por separado en desarrollo, definí `VITE_API_ORIGIN` en la terminal que ejecuta `npm run dev` desde `frontend/`. Por ejemplo, en PowerShell:

```powershell
cd frontend
$env:VITE_API_ORIGIN = 'http://localhost:8080'
npm run dev
```

Definí `CORS_ORIGIN=http://localhost:5173` en el entorno del backend. Usá el mismo hostname en ambos orígenes para el flujo de cookies por HTTP local. El `.env.example` de la raíz sirve como referencia.

## CI

GitHub Actions ejecuta `backend-test` y `frontend-test` en paralelo (ver `.github/workflows/ci.yml`).

## Notas

- No buildear ni commitear sin pedido explícito.
- `.env` no se versiona; usar `.env.example` como plantilla.
- Migraciones Flyway: `backend/src/main/resources/db/migration/` (V1 en change C-02).
