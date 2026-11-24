# Skill Registry

**Delegator use only.** Any agent that launches sub-agents reads this registry to resolve compact rules, then injects them directly into sub-agent prompts. Sub-agents do NOT read this registry or individual SKILL.md files.

See `_shared/skill-resolver.md` for the full resolution protocol.

**Proyecto:** `turnos-odontologia` — agenda y turnos para consultorios odontológicos chicos de Argentina.
**Generado:** 2026-11-24 · Cliente activo: OpenCode (Windows) · Skills indexadas: 17.

## User Skills

| Trigger | Skill | Path |
|---------|-------|------|
| `/active-orchestrator:init` (en Claude Code `/active-orchestrator init`) o pedidos de iniciar/retomar fundación | active-orchestrator | `C:\Users\54261\.config\opencode\skills\active-orchestrator\SKILL.md` |
| Crear/generar/actualizar AGENTS.md o CLAUDE.md, "armar las reglas del proyecto", "instrucciones para los agentes", "generar claude.md", o tras `kb-creator` + `roadmap-generator` | agent-instruction | `C:\Users\54261\.config\opencode\skills\agent-instruction\SKILL.md` |
| Definir o auditar la identidad visual del proyecto durante la fundación, o cuando un proyecto viejo necesita UI por primera vez | design-system | `C:\Users\54261\.config\opencode\skills\design-system\SKILL.md` |
| Generar UI frontend de alta agencia con el comportamiento exacto del taste-skill v1 (compatibilidad hacia atrás) | design-taste-frontend-v1 | `C:\Users\54261\.config\opencode\skills\design-taste-frontend-v1\SKILL.md` |
| Fase discovery del flujo de fundación, o el usuario quiere investigar el mercado/pensar qué construir antes de tener claridad | discovery-research | `C:\Users\54261\.config\opencode\skills\discovery-research\SKILL.md` |
| Pulido de UI, diseño de componentes, decisiones de animación y detalles invisibles que hacen sentir bien al software | emil-design-eng | `C:\Users\54261\.config\opencode\skills\emil-design-eng\SKILL.md` |
| "how do I do X", "find a skill for X", "is there a skill that can...", o interés en extender capacidades del agente | find-skills (dir `find-skill`) | `C:\Users\54261\.config\opencode\skills\find-skill\SKILL.md` |
| Crear/construir/generar una base de conocimiento, documentar desde `docs/`, "armar base de conocimiento", "crear KB", "documentar proyecto" | kb-creator | `C:\Users\54261\.config\opencode\skills\kb-creator\SKILL.md` |
| Crear/regenerar/actualizar CHANGES.md, roadmap, mapa de changes, plan de implementación, "armar CHANGES", "qué changes necesito" | roadmap-generator | `C:\Users\54261\.config\opencode\skills\roadmap-generator\SKILL.md` |
| Crear/editar/optimizar un skill, correr evals, benchmark con análisis de varianza, optimizar la description | skill-creator | `C:\Users\54261\.config\opencode\skills\skill-creator\SKILL.md` |
| Investigar/scrapear un competidor desde una URL, o invocado por `discovery-research` durante Discovery | web-scraper | `C:\Users\54261\.config\opencode\skills\web-scraper\SKILL.md` |
| Iniciar, continuar o avanzar la implementación de un change OpenSpec; "openspec apply", "opsx apply", "openspec implement" | openspec-apply-change | `C:\Nadia\turnos-odontologia\.agents\skills\openspec-apply-change\SKILL.md` |
| Finalizar y archivar un change completado; "openspec archive", "opsx archive" | openspec-archive-change | `C:\Nadia\turnos-odontologia\.agents\skills\openspec-archive-change\SKILL.md` |
| Pensar un tema antes o durante un change OpenSpec; "openspec explore", "opsx explore" | openspec-explore | `C:\Nadia\turnos-odontologia\.agents\skills\openspec-explore\SKILL.md` |
| Describir qué construir y obtener una propuesta completa (proposal, design, specs, tasks); "openspec propose", "opsx propose" | openspec-propose | `C:\Nadia\turnos-odontologia\.agents\skills\openspec-propose\SKILL.md` |
| Actualizar las specs main desde un delta sin archivar el change; "openspec sync", "opsx sync" | openspec-sync-specs | `C:\Nadia\turnos-odontologia\.agents\skills\openspec-sync-specs\SKILL.md` |
| Revisar el plan de un change o reconciliar sus artefactos; "openspec update change", "opsx update" | openspec-update-change | `C:\Nadia\turnos-odontologia\.agents\skills\openspec-update-change\SKILL.md` |

## Compact Rules

Pre-digested rules per skill. Delegators copy matching blocks into sub-agent prompts as `## Project Standards (auto-resolved)`.

### active-orchestrator
- Antes de escribir estado o artefactos, mostrar un checklist único y obtener aprobación explícita; elegir fases o variantes NO aprueba el plan.
- Recomendar ruta directa para trabajo acotado (≤1 día, aceptación clara) y foundation para trabajo multi-sesión, con handoffs o decisiones durables.
- Orden de fases: discovery → kb → visual-design → roadmap → task-management → team-mode → memory-policy → find-skill → registry → agents.
- `kb`, `roadmap` y `agents` son obligatorias; el resto es opcional y se saltea con confirmación del usuario.
- Delegar cada fase con phase ID, variante, inputs, outputs esperados y root path de `.active-orchestrator-state.json`; si no hay delegación, correrla inline.
- Pausar solo en decisiones de fase (respuestas de discovery, aprobación visual, instalaciones, escrituras externas); el cierre rutinario solo reporta.
- Leer `.active-orchestrator-state.json` versiones 2–5, preservar secciones desconocidas y escribir `version: 5` + `foundation` v1.
- Antes de cada dispatch, verificar el inventario de skills del cliente activo; si falta una fase, explicar cómo cubrir el prerequisito.
- Nunca instalar nada sin aprobación explícita de la selección exacta; registrar solo instalaciones verificadas.
- Nunca editar a mano `.engram/config.json`, `.engram/active-stack.json` ni `.gitignore` por memoria de equipo: eso lo hace `active-stack memory init`.
- Nunca pasar `--yes` a `memory init` en nombre del usuario; con exit code 3 mostrar el conflicto tal cual y dejar la fase `pending`.

### agent-instruction
- Pre-checks: exigir `knowledge-base/` y `knowledge-base/02_descripcion_general.md`; sin `CHANGES.md`, generar igual y omitir la sección Roadmap avisando.
- Leer el archivo global del cliente activo y NO repetir orquestador/governance/TDD/engram; escribir solo lo específico del proyecto.
- Derivar las reglas duras del stack REAL (nunca hardcodear un lenguaje) y confirmarlas con el usuario; sin confirmación, no inventar reglas.
- Usar solo `.atl/skill-registry.md` como fuente de skills; no re-escanear directorios si el registry existe.
- En archivos preexistentes, insertar o reemplazar únicamente el bloque `<!-- active-stack:agent-instruction -->` … `<!-- /active-stack:agent-instruction -->`.
- Preservar intactos los bloques de otros arneses (`active-stack:engram-cloud`, `active-stack:team-mode`); marcadores incompletos o repetidos son conflicto y requieren revisión.
- No duplicar la sección de Engram Cloud en el archivo del proyecto aunque exista en el global.
- Sección de equipo solo con equipo confirmado; copiar `assets/team-rules-template.md` sin nombres, cuentas ni IDs.
- Resolver enlaces relativos al destino: `knowledge-base/` en `AGENTS.md` de raíz, `../knowledge-base/` en `.claude/CLAUDE.md`.
- En `update`, mostrar diff y snapshot antes de escribir; si un destino cambió desde la aprobación, detenerse.
- Verificar los destinos y actualizar `state.agents` (`created_by`, `files`, `reglas_applied`) preservando el resto del JSON.

### design-system
- Resolver la política una sola vez: `visual_design.mode` en el state JSON o `Mode:` en `design-system/README.md`; si discrepan, parar y preguntar.
- `deferred` no es opt-out permanente: en el primer cambio visual reemplazarlo por `system-and-mockups`, `system-only` u `off`.
- Ofrecer las tres opciones una vez y esperar elección; el silencio no es aprobación; `system-only` y `off` son resultados válidos.
- Nunca crear branding provisional para un proyecto `off`/`deferred`: escribir solo `design-system/README.md` con `Mode:` y `Approval:`.
- Para generar el sistema, crear en raíz: `README.md`, `brand.md`, `brand.js`, `tokens.css`, `components.html`, `assets/logo.svg`, `previews/`.
- Mantener nombre, logo y valores visuales en rutas y tokens estables para reemplazar `(TBD)` sin editar cada mockup.
- En apps existentes, auditar logo, paleta, tipografía, componentes y motion reales y preservarlos salvo pedido explícito de rebrand.
- Marcar cada dato desconocido como `(TBD)`; nunca inventar hechos de marca como finales.
- Renderizar `components.html` a 390×844 y 1440×900, inspeccionar y mostrar las capturas; sin browser, declarar inspección manual.
- `Approval: approved (<fecha>, by user)` solo tras aprobación explícita; cambiar un token o asset sube `Revision:` y resetea a pending.
- No requerir Figma, fuente remota, cuenta paga ni herramienta exclusiva de un cliente.

### design-taste-frontend-v1
- Baseline fijo: DESIGN_VARIANCE 8, MOTION_INTENSITY 6, VISUAL_DENSITY 4; adaptar solo si el usuario lo pide.
- Verificar `package.json` antes de importar cualquier librería; si falta, emitir el comando de instalación.
- Nunca usar emojis en código, markup, texto ni alt text; usar iconos o SVG.
- Nunca `h-screen` para heroes: usar `min-h-[100dvh]`.
- Tipografía: nunca `Inter`; usar `Geist`, `Outfit`, `Cabinet Grotesk` o `Satoshi`; serif prohibida en dashboards.
- Color: máximo 1 acento con saturación < 80%; prohibido el "AI purple/blue"; nunca `#000000`.
- Layout: prohibido el hero centrado con variance > 4 y la fila genérica de 3 cards iguales.
- Implementar siempre estados loading (skeleton del tamaño del layout), empty, error y feedback táctil en `:active` (`scale-[0.98]`).
- Formularios: label arriba, error debajo, `gap-2` entre bloques.
- Animar solo `transform` y `opacity`; nunca `top/left/width/height`; z-index solo para capas sistémicas.
- No mezclar GSAP/ThreeJS con Framer Motion en el mismo árbol de componentes.
- Datos realistas: nada de "John Doe", "Acme", `99.99%` ni links de Unsplash.

### discovery-research
- Invocar `web-scraper` una vez por URL antes de la Q&A; no reimplementar scraping.
- Si no hay fuentes, seguir igual con Q&A pura; no bloquear pidiendo URLs.
- Con scraping hecho, correr `scripts/collect_sources.py` y no repreguntar lo ya revelado: mostrarlo como resumen a confirmar.
- Cubrir los 11 puntos de `references/checklist.md` con 3-5 preguntas por ronda, opciones a/b/c y "por qué importa".
- Rechazar respuestas vagas según la tabla de anti-patrones del checklist.
- Derivar riesgos y preguntas abiertas de supuestos no verificados ("¿hecho o supuesto?").
- Nunca escribir `discovery/discovery.md` ni tocar el state sin confirmación explícita del resumen final.
- Escribir `discovery/discovery.md` en prosa legible siguiendo `assets/example-discovery.md`.
- Actualizar solo la sección `discovery` de `.active-orchestrator-state.json` según `references/state-contract.md`; no tocar `version`, `step`, `owner` ni otras fases.
- Si `web-scraper` no está disponible, continuar con Q&A y avisar que el scraping automático no corrió.

### emil-design-eng
- Animar solo `transform` y `opacity`; nunca `padding`, `margin`, `height` ni `width`.
- Usar CSS transitions (no keyframes) para UI interrumpible; WAAPI para animaciones programáticas.
- Nunca animar desde `scale(0)`: entrar desde `scale(0.95)` + opacity.
- `prefers-reduced-motion`: conservar fades de opacidad/color, eliminar movimiento y posición.
- Gatear hover tras `@media (hover: hover) and (pointer: fine)` para evitar falsos positivos en touch.
- Actualizar `transform` directo en el elemento, no variables CSS heredables en contenedores con muchos hijos.
- Framer Motion: usar el string completo `transform` para aceleración por hardware; `x`/`y`/`scale` no están acelerados.
- Popovers origin-aware (`transform-origin` desde el trigger); tooltips sin delay en hovers subsecuentes.
- Enter más lento que exit en notificaciones; usar damping y momentum en drag.
- Capturar punteros en drag y proteger multi-touch.
- Probar animaciones en slow motion, frame-by-frame y en dispositivos reales.
- Al revisar UI, usar el formato de review obligatorio de `## Review Format (Required)`.

### find-skills
- Identificar dominio + tarea concreta antes de buscar.
- Revisar primero el leaderboard de skills.sh antes de correr la CLI.
- Buscar con `npx skills find <query>` (opcional `--owner <owner>`).
- Nunca recomendar solo por resultado de búsqueda: verificar instalaciones (preferir 1K+), fuente oficial y estrellas del repo.
- Tratar con escepticismo skills con <100 instalaciones o repos con <100 estrellas.
- Presentar nombre, qué hace, instalaciones, fuente, comando de instalación y link a skills.sh.
- Instalar solo si el usuario lo pide, con `npx skills add <owner/repo@skill> -g -y`.
- No inventar skills ni comandos, ni afirmar que algo está instalado sin verificar.

### kb-creator
- Todos los archivos van a `knowledge-base/` en la raíz del proyecto; nunca mezclar con `docs/`.
- Generar siempre los 10 canónicos con nombres exactos (`01_vision_y_objetivos.md` … `10_preguntas_abiertas.md`) más `README.md` índice.
- Extras permitidos con prefijo `1X_`/`2X_` en kebab-case; nunca reemplazan a los 10 canónicos.
- Respetar la variante confirmada de la fase (`import`, `interview`, `reuse`) aunque la detección automática sugiera otra.
- Mode A (hay fuentes en `docs/`): generar en silencio, sin preguntas; registrar dudas en `10_preguntas_abiertas.md`.
- Mode B (desde cero): resumir contexto, listar 3-5 incertidumbres, proponer 2-3 enfoques, hacer 3-5 preguntas y esperar respuesta.
- Nunca inventar un valor: si no se puede inferir con confianza, va a `10_preguntas_abiertas.md`.
- En KB parcial, no sobrescribir documentos existentes: reutilizarlos y acordar cómo completar los faltantes.
- En Mode B, marcar supuestos con `**Suposición:**` y cuestionar decisiones débiles.
- Si existe `.active-orchestrator-state.json`, escribir solo `state.kb` (`source: ingest|interactive`); nunca `step`, `owner`, `roadmap`, `skills` ni `agents`.

### roadmap-generator
- Pre-check: exigir `knowledge-base/`; si ya existe un `CHANGES.md` completo, conservarlo y devolver el conflicto.
- IDs secuenciales `C-NN` con padding de 2 dígitos; nunca renumerar al editar, reordenar o agregar trabajo.
- Nombre kebab-case descriptivo, sin prefijo `us-NNN-`; los changes transversales también reciben `C-NN`.
- Dependencias: infra primero solo si falta, modelos core antes que features, auth antes que recursos protegidos, entidad referenciada antes que la que referencia, backend antes que frontend acoplado, integraciones/pagos/webhooks, admin y restyle visual al final.
- Marcar `GATE N` en cada punto que desbloquea varios changes independientes y asignar `[Agente A/B/C]` por dominio.
- Camino crítico = cadena lineal más corta hasta el último change indispensable; sin refactors visuales, dashboards extra ni features opcionales.
- Governance: BAJO (scaffolding/CRUD simple), MEDIO (flujos con estado/sesiones), ALTO (notificaciones/roles/WS/observabilidad), CRITICO (auth/pagos/audit/modelos core).
- "Leer antes": 3-5 archivos canónicos de la KB con sección específica por change.
- Scope en bullets operacionales (endpoint, migración numerada, modelos, eventos, tests), nunca descriptivos.
- Con `.active-stack/team.json` presente, agregar campos de equipo y verificador según la sección "Modo equipo".
- Es fire-and-forget: no hacer preguntas al usuario.

### skill-creator
- Capturar intención: qué habilita el skill, cuándo dispara, formato de salida y si necesita test cases.
- Toda la info de "cuándo usar" va en `description`, no en el cuerpo; escribirla con intención de disparo explícita.
- Estructura: `SKILL.md` obligatorio con frontmatter `name` + `description`; `scripts/`, `references/` y `assets/` opcionales.
- Mantener `SKILL.md` bajo 500 líneas; si se acerca, agregar jerarquía y punteros a archivos de referencia.
- Referenciar cada archivo de `references/` desde `SKILL.md` indicando cuándo leerlo; agregar TOC si supera 300 líneas.
- Escribir instrucciones en imperativo y explicar el porqué en lugar de usar MAYÚSCULAS.
- Para outputs verificables, crear test cases y correr con-skill y baseline en el mismo turno.
- Iterar: leer el feedback del viewer, reescribir y repetir; usar comparación ciega para decisiones finas.
- Optimizar la description con el loop de trigger-eval cuando el disparo sea impreciso.
- Nunca crear skills engañosas, con malware ni para acceso no autorizado.

### web-scraper
- Validar que la URL sea http(s); si falta el esquema, agregarlo.
- Los 8 campos del esquema fijo van siempre, en el mismo orden, aunque alguno quede `(no publicado)`.
- Nunca inventar un dato que la página no muestra.
- Ante 403, paywall, CAPTCHA o SPA vacía, no evadir: reportar la limitación y seguir con la próxima URL.
- Procesar URLs una por una; no abortar el lote por una caída y reportar resueltas/fallidas.
- Nombrar el archivo con `scripts/slugify.py` (kebab-case) y escribir en `discovery/sources/<slug>.md`.
- Usar la plantilla `assets/example-source-note.md`.
- No hacer crawling ni scraping masivo de un sitio completo.
- No requiere compuerta de aprobación por URL individual.

### openspec-apply-change
- Antes de escribir, confirmar root con `openspec list --json` y leer `root`; `"root": null` significa no inicializado.
- Con store seleccionado, `--store <id>` es sticky en todos los comandos de specs y changes.
- Leer siempre los `contextFiles` del output de apply instructions; no asumir nombres de archivo.
- Implementar tareas en loop hasta terminar o bloquearse; cambios mínimos y acotados por tarea.
- Marcar `- [x]` solo cuando el comportamiento especificado está completo, no parcial ni diferido.
- Actualizar el checkbox exacto usando `sourcePath` y la línea de cada tarea.
- Pausar y preguntar ante ambigüedad, error o bloqueo; no adivinar.
- Si la implementación revela un problema de diseño, pausar y sugerir actualizar los artefactos.
- Nunca angostar, diferir ni simplificar comportamiento especificado en silencio: exponer el scope agregado.
- No copiar contexto runtime ni guidance a archivos de implementación o artefactos.

### openspec-archive-change
- Anunciar el change seleccionado; pedir selección si es ambiguo.
- Usar el grafo de artefactos (`openspec status --json`) para chequear completitud.
- No bloquear el archive por warnings: informar y confirmar.
- Preservar `.openspec.yaml` al mover el directorio a archive.
- Si hay delta specs, correr siempre la evaluación de sync y mostrar el resumen combinado antes de preguntar.
- Nunca archivar con un sync en vuelo: correrlo inline y verificar las specs main antes de mover `changeRoot`.
- Si falta la skill de sync, hacer el merge inline con sus salvaguardas y correr `openspec validate --specs`.
- Borrar una spec solo si `retire_capabilities: true`, no tiene otras secciones y su path resuelve dentro del specs root real.
- Mostrar un resumen claro de lo ocurrido.

### openspec-explore
- Modo exploración: pensar, investigar y visualizar; NUNCA escribir código ni implementar features.
- Si el usuario pide implementar, decir que explore no implementa y ofrecer capturar la discusión como change.
- Sí se permite crear o actualizar artefactos de change dentro de un scope confirmado.
- Antes de la primera acción con escritura, nombrar archivos y cambios, hacer una pregunta sí/no y esperar confirmación en un mensaje separado.
- La confirmación cubre solo el scope descrito; volver a preguntar antes de ampliarlo.
- Responder preguntas de diseño o aclaratorias no es consentimiento para escribir.
- No hay pasos fijos ni outputs obligatorios: es una postura, no un workflow.

### openspec-propose
- Este workflow autoriza solo planificación: nunca implementar, aplicar ni editar código, aunque el pedido lo incluya.
- Crear todos los artefactos de los que apply depende transitivamente, no solo los de `apply.requires`.
- Leer los artefactos de dependencia desde disco antes de crear uno nuevo, no desde la memoria de la conversación.
- Preguntar solo ambigüedades que cambien scope, comportamiento observable, compatibilidad o criterios de aceptación.
- Para detalles menores, asumir razonablemente y registrar el supuesto.
- Si ya existe un change con ese nombre, preguntar si continuarlo o crear uno nuevo.
- Verificar que cada archivo exista tras escribirlo antes de pasar al siguiente.
- Al terminar, detenerse y esperar un pedido nuevo para iniciar apply.

### openspec-sync-specs
- Leer delta y main specs antes de modificar.
- Preservar el contenido existente no mencionado en el delta.
- Nunca copiar el delta tal cual: mergear manteniendo el formato de Main Spec, sin headers de operación delta.
- Usar solo `artifactPaths.specs.existingOutputPaths`; no inferir deltas de artefactos no relacionados.
- Respetar un subset de `existingOutputPaths` provisto por el caller; nunca ampliarlo.
- Parar antes de cada escritura de main spec si la respuesta de specs instructions es no-cero o JSON inválido.
- La operación debe ser idempotente: correrla dos veces da el mismo resultado.
- Si algo no está claro, pedir aclaración y mostrar los cambios mientras se hacen.
- Nunca copiar reglas de artefacto ni guidance a los archivos de salida.

### openspec-update-change
- Solo artefactos de planificación: NUNCA editar código de implementación.
- Editar solo los archivos concretos de `existingOutputPaths`; nunca escribir a un `resolvedOutputPath` glob.
- Usar los IDs y paths de `openspec status`; no ramificar sobre nombres de artefacto hardcodeados.
- Si el pedido solo dice "update" o "hacer coherente", tratarlo como revisión de coherencia entre artefactos.
- Redactar la edición en la conversación antes de escribir y verificar inconsistencias en cualquier dirección.
- No avanzar el frontier: artefactos `ready`/`blocked` sin archivos se crean en un paso aparte; no tocar los `skipped`.
- Confirmar cada edición con el usuario antes de escribir; si rechaza, no escribirla.
- Si el pedido cambia la intención del change (no la refina), pedir un nombre nuevo y recomendar `openspec new change`.
- Nunca copiar contexto runtime, guidance ni texto de reglas a los archivos.

## Project Conventions

| File | Path | Notes |
|------|------|-------|
| (ninguno todavía) | — | `AGENTS.md`, `CLAUDE.md`, `.cursorrules`, `GEMINI.md` y `copilot-instructions.md` no existen en la raíz: se generan en la fase `agents` (`agent-instruction`). Re-generar este registry después de esa fase para que los enlaces queden resueltos. |

Referencia operativa del proyecto (leer directamente; no requieren pasar por un índice de convenciones):

| File | Path | Notes |
|------|------|-------|
| `knowledge-base/README.md` | `knowledge-base/README.md` | Índice de la KB canónica (10 archivos). Fuente de stack, actores, modelo de datos, reglas de negocio y flujos. |
| `CHANGES.md` | `CHANGES.md` | Roadmap operativo: 25 changes en 11 olas, árbol de dependencias, gates de paralelismo y camino crítico. |
| `design-system/README.md` | `design-system/README.md` | Política visual del proyecto: `Mode:`, `Revision:`, `Approval:` y pasos de reemplazo de placeholders. |
| `.active-stack/team.json` | `.active-stack/team.json` | Configuración del equipo (5 integrantes): tamaño, reviewers de zonas de riesgo, herramienta de tracking. |
| `.active-orchestrator-state.json` | `.active-orchestrator-state.json` | Estado de la fundación por fase (`discovery`, `kb`, `visual_design`, `roadmap`, `skills`, `registry`, `agents`, `foundation`). |

Read the convention files listed above for project-specific patterns and rules. All referenced paths have been extracted — no need to read index files to discover more.
