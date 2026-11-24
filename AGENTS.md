# turnos-odontologia — Instrucciones para Agentes

> Este archivo (y su copia `CLAUDE.md`) es lo PRIMERO que todo agente lee al entrar al repo.
> Generado a partir de `knowledge-base/` y `CHANGES.md`. No editar a mano sin re-sincronizar ambos archivos.

---

## Stack Tecnológico

| Capa | Tecnología | Versión mínima | Notas |
|------|------------|----------------|-------|
| Lenguaje backend | Java (LTS) | 17 | No instalado en la máquina al momento de la fundación |
| Framework backend | Spring Boot | 3.3 | Web, Validation, Data JPA, Security |
| Build | Gradle (wrapper) | 8.7 | `./gradlew` evita instalar Gradle global |
| Persistencia | Hibernate / JPA | Incluido en Spring Boot | Entidades y repositorios |
| Base de datos | PostgreSQL | 15 | Producción y tests con Testcontainers |
| Migraciones | Flyway | 10 | Versionado del esquema en `db/migration` |
| Frontend | TypeScript | 5.x | Vanilla, sin framework |
| Bundler frontend | Vite | 5.x | Solo para desarrollo y build estático |
| Tests backend | JUnit 5 + Testcontainers | — | Cobertura por escenario de spec |
| Tests frontend | Vitest | 1.x | Lógica de UI y validaciones |
| Empaquetado | JAR ejecutable + estáticos | — | El backend sirve el frontend compilado |

Detalle completo: [knowledge-base/02_descripcion_general.md](knowledge-base/02_descripcion_general.md)

---

## Base de Conocimiento

La fuente de verdad del dominio vive en `knowledge-base/`. **Leé el archivo relevante ANTES de implementar.**

| Archivo | Cuándo leerlo |
|---------|---------------|
| [01_vision_y_objetivos.md](knowledge-base/01_vision_y_objetivos.md) | Entender propósito y alcance |
| [02_descripcion_general.md](knowledge-base/02_descripcion_general.md) | Stack, arquitectura, integraciones, API REST |
| [03_actores_y_roles.md](knowledge-base/03_actores_y_roles.md) | Auth, RBAC, permisos |
| [04_modelo_de_datos.md](knowledge-base/04_modelo_de_datos.md) | Entidades, ERD, migraciones |
| [05_reglas_de_negocio.md](knowledge-base/05_reglas_de_negocio.md) | Reglas codificadas (RN-XX) |
| [06_funcionalidades.md](knowledge-base/06_funcionalidades.md) | Historias de usuario por épica |
| [07_flujos_principales.md](knowledge-base/07_flujos_principales.md) | Flujos E2E |
| [08_arquitectura_propuesta.md](knowledge-base/08_arquitectura_propuesta.md) | Patrones, estructura, env vars |
| [09_decisiones_y_supuestos.md](knowledge-base/09_decisiones_y_supuestos.md) | 9 decisiones (DD) y 8 supuestos (SU) |
| [10_preguntas_abiertas.md](knowledge-base/10_preguntas_abiertas.md) | ⚠️ Inconsistencias a resolver ANTES de codear |

> ⚠️ Resolver las preguntas de prioridad **Alta** de `10_preguntas_abiertas.md` antes de arrancar el primer change: sillón compartido vs. asignado (Q-03), sobreturnos (RN-AG-09), concurrencia (optimista/pesimista/ambos), autorización del grupo de 5 (IN-01) e instalación del JDK (IN-04).

---

## Skills Disponibles

Fuente de verdad: [.atl/skill-registry.md](.atl/skill-registry.md) (generado por `skill-registry`). Las compact rules de cada skill las resuelve el orquestador en runtime desde ese archivo; esta tabla solo mapea skill→rol.

| Agente | Rol | Skills que carga |
|--------|-----|------------------|
| **Backend Core** | Modelos, auth, recursos, agenda, migraciones | `java-springboot`, `springboot-tdd`, `spring-boot-security-jwt`, `postgresql-table-design`, `database-migrations`, `openspec-apply-change`, `openspec-update-change` |
| **Backend Aux** | Auditoría, pacientes, turnos, reportes, notificaciones, clínica | `spring-boot-crud-patterns`, `spring-boot-rest-api-standards`, `spring-boot-test-patterns`, `openspec-apply-change` |
| **Frontend** | TypeScript vanilla, UI, accesibilidad | `typescript-advanced-types`, `accessibility`, `webapp-testing`, `design-taste-frontend-v1`, `emil-design-eng`, `design-system` |
| **Fundación** | Contexto e instrucciones del proyecto | `active-orchestrator`, `kb-creator`, `roadmap-generator`, `agent-instruction`, `skill-creator`, `find-skills`, `discovery-research`, `web-scraper`, `skill-registry` |
| **Verificación** | PRs y cierre de changes | `code-review`, `openspec-archive-change`, `openspec-sync-specs` |

Cargá la skill correspondiente al contexto ANTES de escribir código.

> Los compact rules de cada skill los resuelve el orquestador desde `.atl/skill-registry.md` (generado por `skill-registry`; versionado en el repo para el equipo). Esta tabla solo mapea skill→rol.

### Skills recomendadas (no instaladas aún)

El `find-skill` de la fundación las recomendó; requieren aprobación explícita antes de instalar (`npx skills add <owner/repo@skill> -g`):

| Skill | Installs | Para qué |
|-------|----------|----------|
| `github/awesome-copilot@java-springboot` | 22.3K | Patrones Spring Boot Java para todo el backend |
| `affaan-m/ecc@springboot-tdd` | 13.4K | TDD con Spring Boot (Strict TDD activo) |
| `giuseppe-trisciuoglio/developer-kit@spring-boot-security-jwt` | 4.4K | JWT, filtros y RBAC (C-03) |
| `wshobson/agents@postgresql-table-design` | 29.4K | Tablas y constraints (C-02, C-09) |
| `github/awesome-copilot@postgresql-optimization` | 17.3K | Índices y consultas (C-12, C-25) |
| `affaan-m/ecc@database-migrations` | 14.1K | Migraciones Flyway (C-02 a C-18) |
| `wshobson/agents@typescript-advanced-types` | 102K | Tipos estrictos en el frontend |
| `addyosmani/web-quality-skills@accessibility` | 73.9K | Accesibilidad (C-19 a C-24) |
| `anthropics/skills@webapp-testing` | 213.4K | Pruebas de la app servida por Spring Boot |
| `mattpocock/skills@code-review` | 930.4K | Revisión de PRs del modo equipo |

---

## Roadmap de Changes

El plan de implementación completo está en [CHANGES.md](CHANGES.md). Resumen:

- **Total**: 25 changes en 11 fases.
- **Camino crítico** (7): `C-01 → C-02 → C-03 → C-04 → C-05 → C-07 → C-09`.
- **Change de la entrega OPSX**: `C-09` (`appointment-core`), con doble defensa: `AgendaPolicy` en dominio + `EXCLUDE USING gist` en PostgreSQL.
- **Primer change**: `C-01` (`foundation-setup`).
- **Bloqueante conocido**: sin JDK 17+ instalado, `C-01` no puede completarse (ver `knowledge-base/10_preguntas_abiertas.md` §IN-04).

**Antes de iniciar un item**: leé [CHANGES.md](CHANGES.md), identificá las dependencias del change y los archivos de "Leer antes".

---

## Reglas Duras

> Reglas **globales** ya definidas en el archivo global de instrucciones del cliente activo (orquestador, governance, TDD, engram, Strict TDD, design-mockups): el proyecto las **hereda**, no se repiten acá.

Acá van: (a) las reglas específicas de este proyecto, derivadas de su stack (Java/Spring Boot + PostgreSQL + TypeScript) y **confirmadas con el usuario**; y (b) las reglas universales que el global no cubre (no buildear/commitear sin pedido, commits sin co-autoría IA, una rama por ficha). Son contrato; romperlas es un defecto. Formato `NUNCA X → hacer Y`:

- NUNCA buildear ni commitear sin pedido explícito del usuario → el usuario corre los comandos y revisa el diff.
- NUNCA incluir co-autoría de IA en los commits → Conventional Commits sin `Co-Authored-By`.
- NUNCA mergear a `main` sin PR revisado → una rama por ficha, PR chico.
- NUNCA dos agentes en la misma rama o carpeta → rama `<id>-slug` por ficha.
- NUNCA exponer entidades JPA en controllers → DTOs/records.
- NUNCA lógica de negocio en controllers → casos de uso en `application`.
- NUNCA `@Transactional` en controllers ni repositorios → en el caso de uso.
- NUNCA migración Flyway editada después de aplicada → nueva migración versionada.
- NUNCA `ddl-auto=update` → `validate` + Flyway.
- NUNCA `java.util.Date`/`Calendar` → `java.time` con zona `America/Argentina/Buenos_Aires`.
- NUNCA `timestamp without time zone` para horarios de turno → `timestamptz`.
- NUNCA confiar solo en la validación de aplicación para el solapamiento → mantener los `EXCLUDE USING gist`.
- NUNCA `any` en TypeScript ni colores literales en componentes → tipos estrictos y tokens de `design-system/tokens.css`.
- NUNCA datos reales en seeds, fixtures, capturas ni tests → datos ficticios (RN-GL-01).
- NUNCA mocks de base de datos en tests ni commitear con tests rojos → Testcontainers PostgreSQL real y toda RN con test.

---

## Flujo de Trabajo

```
1. Leer la KB relevante (knowledge-base/)        → entender el dominio
2. Identificar el change en CHANGES.md            → respetar dependencias
3. Acordar alcance y criterios de aceptación
4. Implementar y verificar respetando las reglas del proyecto
5. Registrar la evidencia y actualizar el estado en CHANGES.md
```

Aplicar TODAS las reglas duras en cada paso. Ante conflicto entre la KB y este archivo, las reglas duras prevalecen.

<!-- active-stack:team-mode -->
## Reglas de equipo

Proyecto de equipo: la configuración vive en `.active-stack/team.json`.

- Al iniciar la sesión, si existe `.active-stack/team.json`, usá la skill `active-delivery` para identificar a la persona y mostrar «qué me toca». Detalle en las `references/` de esa skill.
- Una rama y un worktree por ficha: `<id>-slug`. Nunca dos agentes en la misma rama o carpeta.
- Nada directo a `main`. PR chicos. Commit, push y PR solo con autorización de la persona.
- No inventes nombres ni cuentas de integrantes: lo que falte queda pendiente hasta que el equipo lo complete.

**Si la skill `active-delivery` no está disponible en este cliente**, aplicá la misma convención a mano:

1. Una rama por ficha (`<id>-slug`) creada desde la rama principal actualizada.
2. Todo cambio entra por pull request; sin push a `main` ni force-push.
3. Al terminar, dejá el handoff en `knowledge-base/entrega/<id>.md`: qué se hizo, cómo se verificó, qué sigue y qué decisiones quedan abiertas.

<!-- /active-stack:team-mode -->
