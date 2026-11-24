# turnos-odontologia — Base de Conocimiento

Base de conocimiento generada a partir de la documentación de Discovery (`docs/discovery/`) y del relevamiento de mercado (`docs/discovery/research-crudo.md`, 28 sistemas).

**Producto:** sistema web de agenda y turnos para consultorios odontológicos chicos de Argentina (1–3 sillones).
**Alcance:** MVP de agenda, turnos, reserva pública, recordatorios por email, ficha clínica mínima y registro manual de seña.
**Stack:** Spring Boot (Java 17) + Gradle + Hibernate + PostgreSQL; frontend TypeScript vanilla.

## Índice de archivos

| Archivo | Contenido |
|---|---|
| [01_vision_y_objetivos.md](01_vision_y_objetivos.md) | Propósito, objetivos por actor, alcance y fuera de alcance, métricas |
| [02_descripcion_general.md](02_descripcion_general.md) | Stack, arquitectura general, integraciones, API REST |
| [03_actores_y_roles.md](03_actores_y_roles.md) | Actores, matriz RBAC, rutas públicas, autenticación |
| [04_modelo_de_datos.md](04_modelo_de_datos.md) | Dominios, ERD, entidades, constraints, seed data |
| [05_reglas_de_negocio.md](05_reglas_de_negocio.md) | Reglas RN-* por dominio y matriz regla → test |
| [06_funcionalidades.md](06_funcionalidades.md) | 7 épicas y 15 historias de usuario con criterios |
| [07_flujos_principales.md](07_flujos_principales.md) | 8 flujos extremo a extremo, con errores y secuencia |
| [08_arquitectura_propuesta.md](08_arquitectura_propuesta.md) | Patrones, estructura de directorios, seguridad, variables de entorno |
| [09_decisiones_y_supuestos.md](09_decisiones_y_supuestos.md) | 9 decisiones (DD) y 8 supuestos (SU) |
| [10_preguntas_abiertas.md](10_preguntas_abiertas.md) | Inconsistencias (IN), preguntas priorizadas y puntos “No evidenciado” |

## Quick Start para desarrolladores

1. **Entender el dominio** → [01](01_vision_y_objetivos.md), [03](03_actores_y_roles.md)
2. **Entender los datos** → [04](04_modelo_de_datos.md)
3. **Entender las reglas** → [05](05_reglas_de_negocio.md)
4. **Entender la arquitectura** → [02](02_descripcion_general.md), [08](08_arquitectura_propuesta.md)
5. **Implementar** → [07](07_flujos_principales.md), [06](06_funcionalidades.md)
6. **Antes de codificar** → [10](10_preguntas_abiertas.md)

## Resumen ejecutivo

El producto resuelve la descoordinación de agenda de los consultorios odontológicos chicos con reglas explícitas: sin solapamiento por profesional ni por sillón, duración variable, liberación atómica al reprogramar y antelación mínima de cancelación. El Discovery sobre 28 sistemas muestra que el odontograma ya es estándar y que el hueco real está en la confiabilidad de la agenda y la transparencia de precio. La entrega implementa un único change: crear un turno sin solapamiento.

## Reglas duras del proyecto

- Datos de pacientes **siempre ficticios** (RN-GL-01).
- Sin secretos versionados (RN-GL-02).
- Sin servicios pagos en el MVP.
- Un solo change implementable en el ciclo OPSX.
- El backend no compila sin JDK 17+ instalado.

## Estado de la fase

Generada en modo silencioso (_ingest_) desde `docs/discovery/` el 2026-11-23. Insumo de la fase `roadmap`.
