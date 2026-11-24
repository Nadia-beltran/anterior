# Informe de Discovery — Software de turnos y agenda para consultorios odontológicos en Argentina

**Materia:** Desarrollo de Software — Trabajo Global de Integración
**Título del trabajo:** Del Discovery al primer Change, con Spec-Driven Development y Active Stack
**Producto:** Sistema de gestión de turnos y agenda de pacientes para consultorios odontológicos
**Integrantes:** _(completar con los 5 integrantes del grupo)_
**Fecha:** 2026-11-23
**Versión:** 1.0

---

## Resumen ejecutivo

Se investigaron **28 sistemas** de gestión odontológica y de turnos, priorizando Argentina, y se verificaron sus fuentes oficiales el **2026-11-23**. El mercado argentino está segmentado por precio y por discurso más que por funcionalidad: conviven un piso de ARS 15.000/mes, una franja media de ARS 19.900–41.999 y una franja alta de ARS 59.000–76.500.

Principales hallazgos:

1. **El odontograma ya es estándar.** Lo declaran al menos doce productos. No alcanza como diferencial.
2. **WhatsApp es el campo de batalla y también un costo oculto.** Se vende como función y se cobra como infraestructura (DentalSoft publica USD 0,026 por mensaje; DentalSaaS exige configuración adicional).
3. **Mercado Pago y ARCA son requisitos de entrada**, no extras. Obras sociales es el divisor de aguas del segmento clínica.
4. **La transparencia de precio es escasa.** Varios competidores relevantes (ClinIA, Dentalink, Reservo, AgendaPro, Doctoralia) no publican importes.
5. **Ningún jugador global tiene presencia argentina evidenciada.** Su encaje local fallaría en obras sociales, ARCA y medios de pago.

**MVP recomendado:** agenda multi-profesional y multi-sillón con duración variable, reserva pública por enlace, prevención de solapamiento por profesional *y* sillón, reprogramación/cancelación con liberación atómica del horario, recordatorios por email, ficha clínica con odontograma básico y registro manual de seña. WhatsApp y cobros online quedan fuera del MVP y se modelan como puertos reemplazables.

**Oportunidad:** el hueco no está en sumar módulos clínicos, sino en ofrecer un **motor de agenda con reglas explícitas y verificables**, transparente en precio y con una experiencia de reserva sin fricción para el paciente.

---

## A. Tabla comparativa

Ordenada por relevancia para Argentina. Cada celda indica el nivel de evidencia: **Comprobado** (el producto o su documentación lo muestra), **Afirmación comercial** (lo declara el proveedor sin demostrarlo), **No evidenciado** (no se encontró respaldo público en la fuente consultada). Fecha de consulta de todas las fuentes: **2026-11-23**.

| # | Producto / Proveedor | País · Segmento | Reserva online | Recordatorios / WhatsApp | Odontograma / ficha | Cobros · MP · ARCA | Precio publicado | Fuente y fecha |
|---|---|---|---|---|---|---|---|---|
| 1 | DentalSoft / DentalSoft | Argentina · Consultorio y clínica | Comprobado (turnos online propios) | WhatsApp + email; USD 0,026/msg Meta | Comprobado (inicial y evolutivo, ortodoncia) | MP comprobado; obras sociales; ARCA no evidenciado | ARS 30.000 / 60.000 por mes | `dentalsoft.com.ar/funcionalidades` · 2026-11-23 |
| 2 | DentalHub / Closure | Argentina · Consultorio y clínica | Portal del paciente; reserva online no evidenciada | WhatsApp desde plan Clínica | Comprobado (odontograma + historia) | MP comprobado | ARS 41.999 / 94.999 por mes | `dentalhub.com.ar` · 2026-11-23 |
| 3 | OdontoSuite / OdontoSuite | Argentina · Consultorio + Círculos | Comprobado (enlace público + portal) | No evidenciado | Comprobado (piezas y superficies, periodontal) | Registro de pagos; pasarela no evidenciada | ARS 15.000 / 30.000 por mes | `odontosuite.com.ar` · 2026-11-23 |
| 4 | DentalFLOW / TrapelTech | Argentina · Consultorio | Comprobado (link propio, DNI, sin app) | Email; WhatsApp “próximamente” | Comprobado (pieza y estado, imágenes) | No evidenciado | No publicado | `dentalflow.ar` · 2026-11-23 |
| 5 | Dentatools / Dentatools | No evidenciado (landing `/ar`) · Cobro particular | Comprobado (auto-agendado por enlace) | WhatsApp 100% automático | Comprobado (odontograma interactivo) | Cobros en ARS; **no** obras sociales | ARS 76.500 por mes, usuarios ilimitados | `dentatools.co/ar/` · 2026-11-23 |
| 6 | DentalCore / Di Tullio | Argentina (La Plata) · Consultorio y clínica | Comprobado (link + confirmación WhatsApp) | WhatsApp API Meta, email y SMS | Comprobado (50+ hallazgos, periodontograma) | ARCA + obras sociales + MP | ARS 75.000 + 15.000 por usuario | `dentalcore.app` · 2026-11-23 |
| 7 | DentalSaaS / DelRioTech | Argentina · Consultorio y clínica | Comprobado desde plan Clínica | WhatsApp automático 24 h y 2 h | Comprobado (adulto/infantil, periodontograma) | MP comprobado; obras sociales; ARCA no evidenciado | ARS 59.000 / 149.000 / 349.000 | `dental.delriotech.com.ar` · 2026-11-23 |
| 8 | ClinIA / Emprinet | Argentina · Consultorio, clínica, municipios | Comprobado (turnero web/app + WhatsApp IA) | WhatsApp con IA + email | Comprobado (FDI 52 piezas, CIE-10) | ARCA + PUCO + obras sociales + HL7 FHIR | Cotización; USD 0 por usuario | `clinia.com.ar/odontologia` · 2026-11-23 |
| 9 | TurnosYa / TurnosYa | Argentina · Turnos genéricos | Comprobado (app propia) | No evidenciado | No aplica (sin capa clínica) | ARCA + Mercado Pago | Importes no capturados | `turnosya.com` · 2026-11-23 |
| 10 | DenPro / Elite Digital Services | Multi-país (ccTLD `.ar`) · Consultorio y cadenas | Comprobado | SMS; WhatsApp solo canal comercial | Comprobado (FDI) | Facturación; ARCA/MP no evidenciados | ARS 19.900 / 29.900 por mes | `denpro.ar` · 2026-11-23 |
| 11 | Doctoralia / Docplanner | España con operación AR · Profesional y clínica | Comprobado (marketplace) | No evidenciado | No evidenciado (no es software clínico) | No evidenciado | No evidenciado | `pro.doctoralia.com/ar` · 2026-11-23 |
| 12 | Reservo / Reservo | Chile con landing AR · Consultorio y clínica | Comprobado (web y Facebook) | Email; WhatsApp no evidenciado | Ficha comprobada; odontograma no evidenciado | Mercado Pago declarado | Importes no publicados | `reservo.com.ar/precios/` · 2026-11-23 |
| 13 | Dentalink / Engenis | Chile con sitio `/ar` · Consultorio a enterprise | Comprobado | WhatsApp + email; Contact Center IA USD 50/mes | Comprobado | MP/ARCA no evidenciados | Cotización | `softwaredentalink.com/ar/planes` · 2026-11-23 |
| 14 | AgendaPro / AgendaPro | Multi-país con `/ar` · Servicios y salud | Comprobado | Recordatorios declarados | No evidenciado | No evidenciado | No evidenciado | `agendapro.com/ar` · 2026-11-23 |
| 15 | OdontoSoft Millennium / GB Systems | Argentina–EE.UU. · Consultorio (escritorio) | No evidenciado | No evidenciado | Comprobado (ficha y odontograma) | No evidenciado | USD 650 pago único (1 usuario) | `odontosoft.com/prices.htm` · 2026-11-23 |
| 16 | Clinicorp / Clinicorp | Brasil · Clínica y franquicias | Comprobado | WhatsApp/SMS | Comprobado | Clinipay (BR); AR no evidenciado | R$ 111,93 por mes (promo) | `clinicorp.com/planos` · 2026-11-23 |
| 17 | Dentidesk / Dentidesk | Chile · Clínica y universidades | Comprobado (botón embebible) | Email; WhatsApp no evidenciado | Comprobado (muy granular) | Facturación chilena | No publicado | `dentidesk.com` · 2026-11-23 |
| 18 | Odentis / Odentis | México · Consultorio | Citas y calendario | No evidenciado | Comprobado (expediente) | CFDI/SAT (MX) | MXN 499 por mes | `odentis.mx/pricing/` · 2026-11-23 |
| 19 | SofDental / SofDental | Ecuador · Consultorio y clínica | Comprobado | Recordatorios declarados | Comprobado | SRI “próximamente” | USD 15 / 29 / 45 | `sofdental.com` · 2026-11-23 |
| 20 | Open Dental / Open Dental Software | EE.UU. · Consultorio | Comprobado | Email/SMS (EE.UU.) | Comprobado (tooth chart, imágenes) | No evidenciado para AR | USD 199/mes por locación | `opendental.com/site/fees.html` · 2026-11-23 |
| 21 | Curve Dental / Curve Dental | EE.UU./Canadá · Clínica | Comprobado | Comprobado | Comprobado | No evidenciado para AR | No evidenciado | `curvedental.com` · 2026-11-23 |
| 22 | Dentrix / Henry Schein One | EE.UU. · Clínica grande | Comprobado | Comprobado | Comprobado | No evidenciado para AR | No evidenciado | `dentrix.com` · 2026-11-23 |
| 23 | Clinic Cloud / Docplanner | España · Clínica multiespecialidad | Comprobado | WhatsApp, SMS y email | Módulo dental no evidenciado | Verifactu/TicketBAI (ES) | No evidenciado | `clinic-cloud.com` · 2026-11-23 |
| 24 | Nubimed / Nubimed | España · Clínica multi-especialidad | Comprobado | Comprobado | Módulo dental dentro de software general | Facturación española | No evidenciado | `nubimed.com` · 2026-11-23 |

**Sistemas de referencia de agenda sin capa clínica** (útiles para benchmark de experiencia, no como competidores dentales): Reservio (República Checa, plan gratuito + pagos), Calendly (EE.UU., free + pagos), DentalBit (Brasil, marketplace de pacientes). Se detallan en el anexo.

> **Celdas “No evidenciado”**: significan que la fuente consultada no publica el dato. No equivalen a “no existe”. Se dejan así, sin completar por deducción, según lo exige la consigna.

---

## B. Matriz de puntuación (0 a 5)

### Nota metodológica

Cada criterio se puntúa de **0 a 5** con esta escala:

| Nota | Significado |
|---|---|
| 0 | No evidenciado públicamente |
| 1 | Mencionado sin demostración (afirmación comercial) |
| 2 | Función básica evidenciada |
| 3 | Función suficiente para el segmento |
| 4 | Función completa con detalles comprobables |
| 5 | Diferencial real del producto, comprobado |

**Tratamiento de “No evidenciado”**: se puntúa **0**. Es una decisión deliberada: el informe premia lo que puede comprobarse y penaliza la opacidad, no la ausencia real de la función. El efecto se documenta en cada sistema.

**Pesos**: Gestión de turnos y automatización 25 % · Funcionalidad odontológica clínica 20 % · Integraciones locales y WhatsApp 15 % · Administración, cobros y facturación 15 % · Experiencia del paciente 10 % · Seguridad, exportación y trazabilidad 10 % · Precio y facilidad de adopción 5 %.

### Matriz

| # | Sistema | Turnos (25 %) | Clínica (20 %) | Integr. (15 %) | Admin. (15 %) | Paciente (10 %) | Seguridad (10 %) | Precio (5 %) | **Total** |
|---|---|---|---|---|---|---|---|---|---|
| 1 | ClinIA | 5 | 5 | 5 | 5 | 4 | 5 | 1 | **4,70** |
| 2 | DentalCore | 5 | 5 | 4 | 5 | 3 | 4 | 2 | **4,40** |
| 3 | DentalSoft | 5 | 5 | 4 | 4 | 4 | 3 | 3 | **4,30** |
| 4 | DentalSaaS | 5 | 5 | 4 | 4 | 2 | 4 | 2 | **4,15** |
| 5 | DentalHub | 4 | 4 | 4 | 4 | 3 | 3 | 4 | **3,80** |
| 6 | Dentatools | 4 | 4 | 3 | 3 | 3 | 3 | 3 | **3,45** |
| 7 | Open Dental | 4 | 5 | 1 | 3 | 3 | 4 | 3 | **3,45** |
| 8 | Dentidesk | 4 | 5 | 1 | 3 | 3 | 4 | 2 | **3,40** |
| 9 | Clinic Cloud | 4 | 3 | 2 | 4 | 4 | 4 | 2 | **3,40** |
| 10 | DenPro | 4 | 4 | 1 | 3 | 3 | 4 | 5 | **3,35** |
| 11 | Clinicorp | 4 | 4 | 1 | 4 | 3 | 3 | 4 | **3,35** |
| 12 | Curve Dental | 4 | 4 | 1 | 3 | 4 | 4 | 2 | **3,30** |
| 13 | Dentrix | 4 | 5 | 1 | 4 | 4 | 4 | 1 | **3,60** |
| 14 | Dentalink | 4 | 4 | 2 | 2 | 3 | 4 | 2 | **3,20** |
| 15 | Nubimed | 4 | 3 | 1 | 3 | 3 | 4 | 2 | **3,00** |
| 16 | DentalFLOW | 4 | 3 | 1 | 1 | 5 | 4 | 3 | **2,95** |
| 17 | OdontoSuite | 3 | 4 | 1 | 3 | 3 | 2 | 5 | **2,90** |
| 18 | Reservo | 3 | 2 | 3 | 3 | 3 | 2 | 2 | **2,65** |
| 19 | SofDental | 3 | 4 | 1 | 2 | 2 | 2 | 4 | **2,60** |
| 20 | Odentis | 3 | 3 | 1 | 3 | 2 | 2 | 4 | **2,55** |
| 21 | TurnosYa | 3 | 0 | 4 | 3 | 3 | 1 | 2 | **2,30** |
| 22 | AgendaPro | 4 | 0 | 1 | 1 | 3 | 2 | 2 | **1,90** |
| 23 | Reservio | 3 | 0 | 1 | 1 | 3 | 2 | 4 | **1,75** |
| 24 | OdontoSoft Millennium | 2 | 4 | 0 | 1 | 0 | 1 | 3 | **1,70** |
| 25 | Calendly | 3 | 0 | 0 | 1 | 3 | 3 | 4 | **1,70** |
| 26 | Doctoralia | 3 | 0 | 0 | 0 | 4 | 3 | 3 | **1,60** |
| 27 | DentalBit | 1 | 0 | 0 | 0 | 4 | 1 | 5 | **1,00** |

> **Eaglesoft** quedó sin puntuar: el sitio oficial no respondió en dos intentos (2026-11-23) y no hay evidencia recuperable.

### Ranking restringido a Argentina

| Puesto | Sistema | Total | Por qué está arriba |
|---|---|---|---|
| 1 | ClinIA | 4,70 | Único con trazabilidad regulatoria argentina verificable (ReNaPDiS 248, PUCO, ARCA, HL7 FHIR) |
| 2 | DentalCore | 4,40 | Mayor profundidad clínica y origen profesional verificable |
| 3 | DentalSoft | 4,30 | Paquete completo del segmento medio, con precio publicado |
| 4 | DentalSaaS | 4,15 | Planes explícitos y detección de solapamientos declarada |
| 5 | DentalHub | 3,80 | Mejor relación precio/prestación del segmento medio |
| 6 | Dentatools | 3,45 | Precio único con usuarios ilimitados |
| 7 | DenPro | 3,35 | Entrada baja, pero cumplimiento europeo en vez de argentino |
| 8 | Dentalink | 3,20 | Madurez regional, sin integración local de cobros evidenciada |
| 9 | DentalFLOW | 2,95 | Mejor reserva del mercado, pero sin WhatsApp ni cobros |
| 10 | OdontoSuite | 2,90 | Cuña institucional (Círculos) con producto sobrio |

La matriz no mide calidad de software: mide **cobertura comprobable** de los criterios ponderados. Un producto puede ser excelente y quedar bajo por no publicar evidencia (caso ClinIA en precio, caso DentalFLOW en cobros).

---

## C. Análisis competitivo

### C.1 Funcionalidades que ya son estándar de mercado

- Agenda con vista diaria y semanal, multi-profesional.
- Reserva online por enlace o portal.
- Recordatorios automatizados (email y, en Argentina, WhatsApp).
- Ficha clínica electrónica con odontograma por pieza.
- Presupuestos y registro de pagos.
- Roles y permisos básicos.
- Multi-sillón como concepto (aunque no siempre con reglas explícitas).

**Consecuencia:** ninguna de estas funciones, por sí sola, justifica un producto nuevo.

### C.2 Funcionalidades diferenciadoras reales

| Diferencial | Quién lo tiene comprobado | Por qué es difícil de copiar |
|---|---|---|
| Integración PUCO + obras sociales + ARCA | ClinIA, DentalCore (parcial) | Requiere habilitaciones y conocimiento regulatorio |
| WhatsApp con IA que agenda y reprograma | ClinIA; DentalCore y DentalSaaS con IA administrativa | Costo por mensaje, aprobación de Meta y calidad conversacional |
| Precio por usuario ilimitado | Dentatools, ClinIA (USD 0/usuario) | Rompe el modelo de ingresos del resto |
| Canal Círculos Odontológicos | OdontoSuite | Relación institucional, no feature |
| Reserva sin app ni cuenta del paciente | DentalFLOW | Simplicidad de UX y decisiones de producto |
| Profundidad clínica (CDSS, alertas) | DentalCore | Años de contenido clínico validado |

### C.3 Vacíos frecuentes del mercado argentino

1. **Motor de agenda con reglas explícitas.** Varios declaran “detección de solapamientos”, pero ninguno publica el conjunto completo de reglas (por profesional *y* sillón, duración variable, bordes, reprogramación atómica) como garantía verificable.
2. **Transparencia de precio.** ClinIA, Dentalink, Reservo, AgendaPro y Doctoralia no publican importes.
3. **Costo real de WhatsApp.** El abono no incluye el costo por conversación; el consultorio lo descubre después.
4. **Experiencia de recepción.** La mayoría optimiza la reserva del paciente, no el trabajo diario de la secretaria.
5. **Exportación y salida de datos.** Poco documentada públicamente en los productos argentinos.
6. **Onboarding sin demo comercial.** Predomina “escribinos por WhatsApp”, lo que frena la evaluación autoservicio.

### C.4 Oportunidades de innovación

- **Reglas de agenda como contrato:** especificar y testear el comportamiento del motor (solapamiento, bordes, reprogramación) y mostrarlo como garantía del producto.
- **Precio claro y costo total visible**, incluido el mensaje de WhatsApp.
- **Modo recepción primero:** pantalla pensada para el mostrador, no para el paciente.
- **Puertos de integración:** email hoy, WhatsApp mañana, sin reescribir el dominio.
- **Canal Círculos y municipios:** poco disputado y con demanda institucional comprobada.
- **Datos ficticios por diseño en demo y tests**, como práctica de privacidad desde el inicio.

---

## D. Recomendación final

### D.1 Cinco competidores prioritarios para analizar mediante demo

| Prioridad | Competidor | Qué mirar en la demo |
|---|---|---|
| 1 | **ClinIA** | Cómo resuelve turnos por profesional/especialidad/sillón y la validación con PUCO |
| 2 | **DentalCore** | Confirmación/cancelación con un toque y liberación automática del horario |
| 3 | **DentalSoft** | Vista de agenda multi-profesional y multi-sucursal; flujo de recepción |
| 4 | **DentalSaaS** | Configuración de solapamientos, bloqueos y planes por volumen |
| 5 | **Dentatools** | Auto-agendado por enlace y precio único con usuarios ilimitados |

### D.2 Tres productos de referencia para experiencia de usuario

| Producto | Qué tomar |
|---|---|
| **DentalFLOW** | Reserva mobile-first con DNI, sin app ni cuenta; claridad del flujo |
| **OdontoSuite** | Sobriedad visual y navegación de agenda/odontograma |
| **Doctoralia** | Descubrimiento y confianza del paciente en el momento de elegir |

### D.3 MVP sugerido

**Imprescindibles**

1. Agenda diaria/semanal multi-profesional y multi-sillón.
2. Duración variable por prestación.
3. Reserva pública por enlace (mobile, sin app).
4. Prevención de solapamiento por profesional **y** por sillón.
5. Reprogramación y cancelación con liberación atómica del horario.
6. Antelación mínima de cancelación configurable (24 h por defecto).
7. Recordatorios por email transaccional.
8. Ficha clínica con odontograma básico.
9. Registro manual de seña en recepción.
10. Roles: paciente, recepción, odontólogo, administrador.
11. Auditoría de cambios de turno.

**Diferenciadores**

1. Puerto de mensajería con WhatsApp desacoplado (adaptador simulado en MVP).
2. Reglas de agenda publicadas y cubiertas por tests automatizados.
3. Panel de ocupación por profesional y sillón.
4. Garantía de “cero doble reserva” bajo concurrencia.

**Para etapas posteriores**

1. Cobro online de seña con pasarela.
2. WhatsApp Business API real.
3. Facturación ARCA y liquidación de obras sociales/prepagas.
4. Lista de espera automática.
5. Multi-sucursal.
6. Campañas de recuperación de pacientes.
7. App móvil nativa.
8. Clínica avanzada: periodontograma completo, imágenes, firma digital.

> **Alcance del change OPSX:** de todo el MVP se implementará **un solo change**, recomendado: *“Crear un turno evitando solapamientos por profesional y por sillón”*. El resto del MVP queda en el roadmap.

---

## Verificación de fuentes

La consigna exige que el grupo abra y compruebe **personalmente al menos 5 fuentes**, anotando si lo que afirma este informe está realmente en esa URL. **Esta sección debe completarse antes de la entrega**: el informe no se considera cerrado hasta que el grupo registre el resultado.

| # | Fuente | Afirmación del informe | Qué comprobar | Resultado (completar) |
|---|---|---|---|---|
| 1 | `dentalsoft.com.ar/funcionalidades` | Precio ARS 30.000/60.000 y costo WhatsApp USD 0,026/msg | Ver importes vigentes y la mención a la tarifa de Meta | _Pendiente_ |
| 2 | `dentalhub.com.ar` | ARS 41.999/94.999 con 50 % de descuento de lanzamiento | Ver si el descuento sigue vigente y el precio de lista | _Pendiente_ |
| 3 | `dentalcore.app` | Odontograma con 50+ hallazgos y facturación ARCA | Ver módulos clínicos y la integración ARCA | _Pendiente_ |
| 4 | `dental.delriotech.com.ar` | ARS 59.000/149.000/349.000 y WhatsApp “requiere configuración adicional” | Ver planes y la aclaración sobre WhatsApp | _Pendiente_ |
| 5 | `clinia.com.ar/odontologia` | ReNaPDiS 248, PUCO, HL7 FHIR | Ver la mención regulatoria y su alcance declarado | _Pendiente_ |
| 6 | `dentatools.co/ar/` | ARS 76.500, usuarios ilimitados, sin obras sociales | Ver precio, alcance de usuarios y exclusión de obras sociales | _Pendiente_ |

**Instrucción de registro:** para cada fuente, anotar (a) qué afirmaba el informe, (b) qué se encontró realmente, (c) si hubo corrección y cuál. Si una afirmación no se sostiene, corregirla en el cuerpo del informe y dejar constancia aquí (se usa en la reflexión escrita).

### Verificaciones adicionales sugeridas

- Vigencia del registro **ReNaPDiS N.º 248** en el listado oficial del Ministerio de Salud.
- Estado de la inscripción ReNaPDiS de DentalCore (el sitio la declara “en trámite”).
- Precio real de AgendaPro Argentina y si tiene módulo dental.
- Precio de Doctoralia Argentina por profesional.
- Planes de Reservo Argentina en pesos.

---

## Referencias

Todas consultadas el **2026-11-23**.

### Argentina

1. DentalSoft — https://www.dentalsoft.com.ar/funcionalidades
2. DentalHub — https://dentalhub.com.ar/
3. OdontoSuite — https://odontosuite.com.ar/
4. DentalFLOW — https://dentalflow.ar/
5. Dentatools Argentina — https://dentatools.co/ar/
6. DentalCore — https://dentalcore.app/
7. DentalSaaS (DelRioTech) — https://dental.delriotech.com.ar/
8. ClinIA Odontología — https://www.clinia.com.ar/odontologia
9. TurnosYa — https://www.turnosya.com/

### Latinoamérica

10. DenPro Argentina — https://www.denpro.ar/
11. Reservo Argentina — https://reservo.com.ar/precios/
12. Dentalink Argentina — https://www.softwaredentalink.com/ar/planes
13. AgendaPro Argentina — https://www.agendapro.com/ar
14. Clinicorp — https://www.clinicorp.com/planos
15. Dentidesk — https://www.dentidesk.com/dentidesk/feature
16. Odentis — https://odentis.mx/pricing/
17. SofDental — https://www.sofdental.com/
18. DentalBit — https://www.dentalbit.com.br/
19. OdontoSoft Millennium — http://odontosoft.com/prices.htm

### Internacional (referencia)

20. Open Dental — https://www.opendental.com/site/fees.html
21. Curve Dental — https://www.curvedental.com/
22. Dentrix — https://www.dentrix.com/
23. Clinic Cloud — https://clinic-cloud.com/
24. Nubimed — https://www.nubimed.com/planes-precios
25. Reservio — https://www.reservio.com/pricing
26. Calendly — https://calendly.com/pricing
27. Doctoralia Pro Argentina — https://pro.doctoralia.com/ar
28. Eaglesoft — https://www.eaglesoft.net/ (sin respuesta el 2026-11-23)

---

## Anexo — Cobertura y descartes

- **Sistemas relevados:** 28.
- **Sistemas puntuados:** 27 (Eaglesoft sin evidencia recuperable).
- **Descartados del comparativo por no ser software de gestión:** **Dentaltix** (depósito dental online: vende insumos, no software).
- **Marcados como referencia no clínica:** DentalBit (marketplace de pacientes), Reservio y Calendly (turnos genéricos), Doctoralia (marketplace de agenda).
- **Limitación técnica del relevamiento:** el buscador integrado devolvió error de pago durante la sesión; el descubrimiento se hizo con el endpoint HTML de DuckDuckGo y la verificación con acceso directo a cada sitio oficial. Algunos sitios son aplicaciones JavaScript y no exponen precios en el HTML servido: en esos casos el precio quedó como “No evidenciado”.
- **Detalle crudo, perfiles por sistema y 40 fuentes:** `docs/discovery/research-crudo.md`.
