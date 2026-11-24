# health-check Specification

## Purpose

Permite verificar que el backend está operativo y disponible para recibir tráfico, exponiendo un endpoint de salud simple y estable para monitoreo y diagnóstico.

## Requirements

### Requirement: Health endpoint reports service status

The system SHALL expose `GET /api/health` returning HTTP 200 with a JSON body that indicates the service status when the backend is running.

#### Scenario: Healthy service responds 200

- **WHEN** a client sends `GET /api/health` to a running backend
- **THEN** the response status is 200 and the body contains a status field with value `UP`

### Requirement: Health endpoint is unauthenticated

The system SHALL allow unauthenticated access to `GET /api/health`.

#### Scenario: No token required

- **WHEN** a client sends `GET /api/health` without credentials
- **THEN** the response status is 200 (not 401 or 403)
