# Investigación de mercado — software de gestión y turnos para odontología

**Fecha de relevamiento:** 2026-11-23
**Alcance:** sistemas de gestión de consultorios/clínicas odontológicas y sistemas de turnos/reserva online, con prioridad Argentina → LatAm → internacional.
**Uso previsto:** insumo crudo para el informe de Discovery de un producto nuevo de turnos odontológicos en Argentina.

---

## Cómo leer este documento

**Reglas de evidencia aplicadas**

1. Todo dato proviene de una página oficial consultada el 2026-11-23. No se completaron campos por inferencia.
2. Cuando un dato no está publicado en la fuente consultada, se escribe **No evidenciado**. Esto no significa que la función no exista: significa que no pudo comprobarse en la fuente.
3. Se distingue **funcionalidad comprobada** (producto, documentación, demo o página funcional oficial) de **afirmación comercial** (cantidad de clientes, porcentajes de mejora, "líder del mercado"), que se reproduce como claim del proveedor, no como hecho verificado.
4. Los precios se transcriben en la moneda publicada y con la modalidad indicada (mensual, anual, pago único). Varios proveedores no publican precio ("cotización"): se indica así.
5. **Limitación técnica del relevamiento:** el buscador integrado devolvió error 402 (pago requerido) durante toda la sesión. El descubrimiento se hizo con el endpoint HTML de DuckDuckGo y la verificación, con acceso directo a cada sitio oficial. Algunos sitios son aplicaciones JavaScript y no exponen precios en el HTML servido (AgendaPro, Reservo, Doctoralia, Curve, Dentrix, Reservio, Calendly): en esos casos el precio queda como **No evidenciado** y el sistema se marca para verificación manual.

**Abreviaturas**
`s/d` = sin dato publicado · `ARS` = peso argentino · `MXN` = peso mexicano · `R$` = real brasileño · `USD` = dólar estadounidense

---

## 1. Resumen ejecutivo (hallazgos que se sostienen con la evidencia relevada)

- **El mercado argentino ya está segmentado por precio y por discurso**, no por funcionalidad: conviven un piso de ARS 15.000/mes (OdontoSuite, precio de lanzamiento), una franja de ARS 19.900–41.999 (DenPro, DentalSoft, DentalHub) y una franja de ARS 59.000–76.500 (DentalSaaS, DentalCore, Dentatools).
- **El odontograma dejó de ser diferencial**: lo declaran DentalSoft, DentalHub, OdontoSuite, DentalFLOW, Dentatools, DentalSaaS, DentalCore, DenPro, ClinIA, Dentidesk, Clinicorp y Odentis. El diferencial se corrió a **recordatorios por WhatsApp, cobros en pesos y facturación**.
- **Mercado Pago y ARCA (ex AFIP) son requisitos de entrada en Argentina**, no extras: aparecen explícitos en DentalSoft, DentalHub, TurnosYa, DentalCore, DentalSaaS y ClinIA.
- **WhatsApp es el campo de batalla real.** Hay tres niveles: recordatorio automatizado (DentalSoft, DentalHub, Dentatools, DentalSaaS, DentalCore), asistente de IA que agenda solo (ClinIA, DentalCore/Sani, DentalSaaS add-on) y promesa futura (DentalFLOW lo declara "próximamente").
- **El costo por mensaje es un dato económicamente relevante y poco transparente**: DentalSoft publica USD 0,026 por mensaje (tarifa Meta); DentalSaaS advierte que el WhatsApp "requiere configuración adicional"; DentalCore usa la API oficial de Meta con el número de la clínica.
- **Las obras sociales son el divisor de aguas del segmento.** DentalSoft, DentalSaaS, DentalCore y ClinIA las gestionan (con liquidación y, en ClinIA, validación por API de PUCO); Dentatools declara explícitamente que **no** gestiona obras sociales ni prepagas y se posiciona en cobros particulares.
- **Los Círculos Odontológicos son un canal institucional activo**, no un residuo histórico: OdontoSuite construyó su propuesta alrededor del Círculo Odontológico de Esquel, con una cuenta por asociado.
- **Los jugadores regionales entran por país, no por región.** Dentalink (Chile) tiene sitio `/ar` y cotización local; Clinicorp (Brasil) y Dentidesk (Chile) no muestran operación argentina; DenPro resuelve el problema con un ccTLD por país (`.ar`, `.cl`, `.co`, `.mx`, `.com.br`, `.es`…).
- **Ningún jugador global (Open Dental, Dentrix, Curve, Eaglesoft) tiene presencia argentina evidenciada.** Su encaje local fallaría en obras sociales, ARCA y medios de pago, además del idioma.

---

## 2. Tabla comparativa (ordenada por relevancia argentina)

| Producto | Proveedor | País | URL oficial | Segmento | ¿Opera en Argentina? (evidencia) | Reserva online | Recordatorios / WhatsApp | Odontograma / ficha clínica | Cobros / Mercado Pago | Precio publicado (moneda) | Fuente y fecha |
|---|---|---|---|---|---|---|---|---|---|---|---|
| DentalSoft | DentalSoft (La Plata y Rosario) | Argentina | https://www.dentalsoft.com.ar/ | Consultorio y clínica | Sí: sitio `.com.ar`, WhatsApp +54 9 341, obras sociales y DNI argentinos | Sí, turnos online propios | WhatsApp + email; costo Meta USD 0,026/msg | Sí: odontograma inicial y evolutivo, ortodoncia, consentimientos | Sí: links MercadoPago, caja, cuenta corriente | ARS 30.000/mes Gestión; ARS 60.000/mes Pro; plan Gratis 3 meses (50 turnos/mes) | dentalsoft.com.ar/funcionalidades (2026-11-23) |
| DentalHub | Closure | Argentina | https://dentalhub.com.ar/ | Consultorio y clínica | Sí: "para consultorios y clínicas de Argentina", +54 9 11 | No evidenciado (agenda online + portal del paciente) | WhatsApp automático y recordatorios (plan Clínica) | Sí: odontograma digital e historia clínica | Sí: links de pago con Mercado Pago | ARS 41.999/mes Profesional (lista 83.998); ARS 94.999/mes Clínica (lista 189.998); prueba 7 días | dentalhub.com.ar (2026-11-23) |
| OdontoSuite | OdontoSuite (con Círculo Odontológico de Esquel) | Argentina | https://odontosuite.com.ar/ | Consultorio individual + Círculos | Sí: +54 9 2945, convenio con Círculo de Esquel | Consultas online + portal del paciente (autogestión según configuración) | No evidenciado | Sí: odontograma y registro periodontal por pieza y cara | Cobros y saldos (pasarela no evidenciada) | ARS 15.000/mes lanzamiento (lista 30.000); institucional por cotización | odontosuite.com.ar (2026-11-23) |
| DentalFLOW | TrapelTech (Choele Choel, Río Negro) | Argentina | https://dentalflow.ar/ | Consultorio | Sí: empresa y mercado declarados argentinos | Sí: link propio, reserva con DNI sin app | Email; WhatsApp declarado "próximamente" | Sí: odontograma por pieza, notas de evolución, imágenes | No evidenciado (señas y pagos "próximamente") | No publicado: precio por tamaño de consultorio, vía WhatsApp | dentalflow.ar (2026-11-23) |
| Dentatools | Dentatools | No evidenciado (dominio `.co`, landing `/ar`) | https://dentatools.co/ar/ | Consultorio de cobro particular | Sí: landing Argentina, precios en ARS, factura C | Sí: auto-agendado por enlace | WhatsApp automático (100% automático) | Sí: odontograma interactivo con historial por pieza | Cobros en ARS y presupuestos; **no** gestiona obras sociales ni prepagas | ARS 76.500/mes IVA incluido, usuarios ilimitados | dentatools.co/ar/ (2026-11-23) |
| DentalCore | DentalCore (Od. Alfredo Di Tullio, MN 40.973; La Plata) | Argentina | https://dentalcore.app/ | Consultorio y clínica | Sí: CUIT argentino, ARCA, Ley 26.529, páginas por país LatAm | Sí: link de turno con confirmación por WhatsApp | WhatsApp (API oficial de Meta), email y SMS a 48 y 24 h | Sí: odontograma (+50 hallazgos por cara), periodontograma, 19 módulos clínicos | Sí: factura electrónica ARCA, obras sociales y prepagas, Mercado Pago | ARS 75.000/mes con 2 usuarios + ARS 15.000 por usuario extra; prueba 7 días | dentalcore.app (2026-11-23) |
| DentalSaaS | DelRioTech SAS (Santiago del Estero) | Argentina | https://dental.delriotech.com.ar/ | Consultorio y clínica | Sí: "hecho en Santiago del Estero", obras sociales argentinas precargadas | Sí (auto-agendamiento desde plan Clínica) | WhatsApp automático 24 h y 2 h antes; requiere configuración adicional | Sí: odontograma, periodontograma, fichas por especialidad | Sí: cobros online con MercadoPago | ARS 59.000 / 149.000 / 349.000 por mes según plan | dental.delriotech.com.ar (2026-11-23) |
| ClinIA (OdontoClinIA) | Emprinet | Argentina | https://www.clinia.com.ar/odontologia | Consultorio, clínica, municipios y hospitales | Sí: ReNaPDiS 248, PUCO, ARCA, SUMAR+, PAMI | Sí: turnero web/app + reserva por WhatsApp con IA | WhatsApp con asistente de IA + recordatorios por WhatsApp y email | Sí: odontograma FDI de 52 piezas versionado, CIE-10, HL7 FHIR | Sí: facturación ARCA y obras sociales vía PUCO; caja en ARS/USD/EUR | Cotización por institución; costo por usuario USD 0 | clinia.com.ar/odontologia (2026-11-23) |
| TurnosYa | TurnosYa | Argentina | https://www.turnosya.com/ | Turnos genéricos con módulos | Sí: integración ARCA y Mercado Pago, app propia | Sí: app propia para el negocio (iOS/Android) | No evidenciado | No evidenciado | Sí: ARCA y Mercado Pago (señas y turnos completos) | No evidenciado (sección Planes sin importes en el HTML) | turnosya.com (2026-11-23) |
| DenPro | Elite Digital Services, LLC (marca EU; soporte +34) | Multi-país con ccTLD `.ar` | https://www.denpro.ar/ | Consultorio, multisede y cadenas | Sí: dominio `.ar` y precios en ARS; residencia de datos en UE | Sí: reserva online de pacientes | SMS; WhatsApp solo como canal de contacto comercial | Sí: odontograma FDI, historia clínica, recetas | Facturación (integración local no evidenciada) | ARS 19.900/mes Basic; ARS 29.900/mes Team; prueba 30 días | denpro.ar (2026-11-23) |
| Doctoralia | Doctoralia Internet S.L. (grupo Docplanner) | España, con operación AR | https://pro.doctoralia.com/ar | Profesional individual y clínica | Sí: portal `doctoraliar.com` y precios en español rioplatense | Sí: reserva online en el marketplace | No evidenciado en la home | No evidenciado (no es software clínico) | No evidenciado | No evidenciado (página `/ar/precio` existe, importes no capturados) | pro.doctoralia.com/ar (2026-11-23) |
| Reservo | Reservo | Chile, con landing AR | https://reservo.com.ar/ | Consultorio y clínica | Sí: landing "para consultorios argentinos", cobro en pesos | Sí: módulo de reserva web y en Facebook | Emails de confirmación; WhatsApp no evidenciado | Sí: ficha electrónica personalizable, recetas | Sí: Mercado Pago declarado en la landing AR | No evidenciado (la página de precios lista módulos sin importes) | reservo.com.ar/precios (2026-11-23) |
| Dentalink | Engenis SpA (Santiago) | Chile | https://www.softwaredentalink.com/ar | Consultorio, clínica y enterprise | Sí: sitio `/ar`, cotización con +54, casos en Argentina | Sí | WhatsApp y email (módulo de comunicaciones) | Sí: ficha clínica y odontograma | No evidenciado para Mercado Pago | Cotización; Contact Center IA USD 50/mes para consultorio unipersonal | softwaredentalink.com/ar/planes (2026-11-23) |
| AgendaPro | AgendaPro | Multi-país con sitio `/ar` | https://www.agendapro.com/ar | Turnos y gestión por rubro | Sí: sitio argentino, precios en ARS | Sí | Sí (recordatorios automáticos) | No evidenciado (no es software dental específico) | No evidenciado | No evidenciado (página de planes no accesible vía fetch) | agendapro.com/ar (2026-11-23) |
| OdontoSoft Millennium | GB Systems (Buenos Aires, desde 1995) | Argentina / EE.UU. | https://www.odontosoft.com/ | Consultorio, software de escritorio | Sí: proveedor radicado en Buenos Aires, versión español | No evidenciado | No evidenciado | Sí: ficha clínica y odontograma (producto de escritorio) | No evidenciado | USD 650 un usuario; USD 880–1.500 multiusuario; pago único | odontosoft.com/prices.htm (2026-11-23) |
| Clinicorp | Clinicorp | Brasil | https://www.clinicorp.com/ | Clínica y franquicias | No evidenciado | Sí | WhatsApp/SMS (módulo de comunicación) | Sí: ficha y odontograma | No evidenciado para Argentina | R$ 111,93/mes Standard (promo; lista 159,90) | clinicorp.com/planos (2026-11-23) |
| Dentidesk | Dentidesk (Providencia, Santiago) | Chile | https://www.dentidesk.com/ | Clínica dental y universidades | No evidenciado | Sí: botón de agendamiento online embebible | Email (confirmación 1 día antes); WhatsApp no evidenciado | Sí: odontograma, periodoncia, ortodoncia, endodoncia | No evidenciado para Mercado Pago | No evidenciado (licencia por clínica) | dentidesk.com/dentidesk/feature (2026-11-23) |
| Odentis | Odentis | México | https://odentis.mx/pricing/ | Consultorio | No evidenciado | Sí (citas y calendario) | No evidenciado | Sí: expediente clínico | Facturación CFDI/SAT (MX); Mercado Pago no evidenciado | MXN 499/mes Básico (399 anual); prueba 14 días | odentis.mx/pricing/ (2026-11-23) |
| SofDental | SofDental | Ecuador | https://www.sofdental.com/ | Consultorio y clínica | No evidenciado | Sí | Sí (recordatorios) | Sí: ficha y odontograma | Facturación SRI "próximamente"; Mercado Pago no evidenciado | USD 15 / 29 / 45 por mes | sofdental.com (2026-11-23) |
| DentalBit | DS Desenvolvimento de Software (CNPJ 26.244.342/0001-40) | Brasil | https://www.dentalbit.com.br/ | **Marketplace/directorio de pacientes** | No evidenciado | Sí, pero del lado del paciente (busca y agenda) | No evidenciado | No evidenciado (no es software clínico) | No evidenciado | No aplica (no publica plan para profesionales) | dentalbit.com.br (2026-11-23) |
| Nubimed | Nubimed (Barcelona) | España | https://www.nubimed.com/ | Clínica multiespecialidad con módulo dental | No evidenciado | Sí | Sí (recordatorios) | Sí (módulo dental dentro de software clínico general) | Facturación española; Mercado Pago no evidenciado | No evidenciado (página de precios sin importes capturados) | nubimed.com/planes-precios (2026-11-23) |
| Open Dental | Open Dental Software (Salem, Oregón) | EE.UU. | https://www.opendental.com/ | Consultorio (on-premise y nube) | No evidenciado | Sí (módulo de paciente) | Email/SMS (EE.UU.) | Sí: graphical tooth chart, imágenes, e-prescribe | No evidenciado para AR | USD 199/mes por locación (EE.UU., 12 meses); otras tarifas por país | opendental.com/site/fees.html (2026-11-23) |
| Curve Dental | Curve Dental | EE.UU./Canadá | https://www.curvedental.com/ | Clínica | No evidenciado | Sí (patient engagement) | Sí | Sí: charting, imaging, ePrescribe | No evidenciado para AR | No evidenciado | curvedental.com (2026-11-23) |
| Dentrix | Henry Schein One | EE.UU. | https://www.dentrix.com/ | Clínica (grande) | No evidenciado | Sí (patient experience) | Sí | Sí: charting, imaging, IA clínica | No evidenciado para AR | No evidenciado | dentrix.com (2026-11-23) |
| Eaglesoft | Patterson Dental | EE.UU. | https://www.eaglesoft.net/ | Clínica | No evidenciado | No evidenciado | No evidenciado | No evidenciado | No evidenciado | No evidenciado | **Sitio inaccesible** (error de transporte, 2 intentos, 2026-11-23) |
| Clinic Cloud | Doctoralia España (grupo Docplanner) | España | https://clinic-cloud.com/ | Clínica multiespecialidad | No evidenciado | Sí (integración Doctoralia) | WhatsApp, SMS y email con recordatorios y confirmaciones | Historia clínica con IA (Noa); módulo dental no evidenciado | Facturación Verifactu/TicketBAI (España) | No evidenciado (página `/tarifas` no capturada) | clinic-cloud.com (2026-11-23) |
| Reservio | Reservio (grupo ABUGO) | República Checa | https://www.reservio.com/ | Turnos genéricos multi-rubro | No evidenciado | Sí: web, link y app | SMS y email automáticos | No: sin ficha clínica ni odontograma | Pagos online (pasarela no evidenciada para AR) | Plan gratuito + planes pagos (importes no capturados) | reservio.com (2026-11-23) |
| Calendly | Calendly | EE.UU. | https://calendly.com/pricing | Turnos genéricos | No evidenciado | Sí | Sí (recordatorios y notificaciones) | No: sin ficha clínica ni odontograma | Payments (no AR) | Plan gratuito + planes pagos (importes no capturados) | calendly.com/pricing (2026-11-23) |

---

## 3. Perfiles por sistema

### 3.1 Dentro de Argentina

#### 1) DentalSoft
- **Producto, proveedor y país:** software odontológico en la nube de DentalSoft, con oficinas declaradas en La Plata (Buenos Aires) y Rosario (Santa Fe); sitio `.com.ar` y WhatsApp +54 9 341 782-3053.
- **Segmento y operación:** consultorios y clínicas argentinas; contempla obras sociales con cobertura por porcentaje o importe fijo, pacientes identificados por DNI y cobros en pesos.
- **Agenda y reserva:** agenda multi-profesional y multi-sucursal, sincronización con Google Calendar, turnos online desde la web de la clínica y portal del paciente para ver y cancelar turnos.
- **Recordatorios:** WhatsApp y email automáticos; el costo de WhatsApp se traslada según tarifa de Meta (USD 0,026 por mensaje), dato publicado en el sitio.
- **Ficha y odontograma:** odontograma digital interactivo con versión inicial y evolutiva, historial de cambios y PDF; ortodoncia con plan y aparatología; imágenes, escaneos 3D, consentimientos con firma y recetas digitales.
- **Cobros e integraciones:** links de pago y señas con MercadoPago registrados en caja, cuenta corriente, presupuestos por link, liquidación de obras sociales, inventario y asistente virtual con IA por WhatsApp.
- **Comercial y tracción:** Gratis 3 meses (50 turnos/mes), Gestión ARS 30.000/mes, Pro ARS 60.000/mes; demo autoservicio sin tarjeta. Adopción: testimonios en el sitio, sin cifra pública de clientes.
- **Fortalezas / límites:** el paquete más completo del segmento medio argentino (obras sociales + MercadoPago + WhatsApp + IA en un solo producto); límite: el costo variable de WhatsApp y funciones atadas al plan.
- **Fuente:** https://www.dentalsoft.com.ar/funcionalidades (2026-11-23)

#### 2) DentalHub
- **Producto, proveedor y país:** DentalHub, software en la nube desarrollado por Closure (agencia argentina); contacto +54 9 11 4195-7491.
- **Segmento y operación:** consultorios y clínicas de Argentina, con planes que separan un profesional (Profesional) de equipos (Clínica).
- **Agenda y reserva:** agenda online con bloqueo de horarios y vista semanal; reserva online no está declarada como módulo propio, sí el portal del paciente.
- **Recordatorios:** recordatorios automáticos y mensajería con WhatsApp incluidas desde el plan Clínica; en Profesional quedan fuera.
- **Ficha y odontograma:** odontograma digital vinculado a tratamientos y presupuestos, historia clínica con notas y documentos.
- **Cobros e integraciones:** links de pago con Mercado Pago, control de saldos, presupuestos y facturación; IA para tareas administrativas.
- **Comercial y tracción:** ARS 41.999/mes Profesional (lista 83.998) y ARS 94.999/mes Clínica (lista 189.998), IVA incluido, 7 días de prueba; declara +150 clínicas y +1.200 pacientes gestionados (afirmación comercial).
- **Fortalezas / límites:** precio agresivo con descuento de lanzamiento y propuesta "menos administración"; límite: mensajería y automatizaciones quedan en el plan caro, y el descuento del 50% es temporal.
- **Fuente:** https://dentalhub.com.ar/ (2026-11-23)

#### 3) OdontoSuite
- **Producto, proveedor y país:** OdontoSuite, plataforma argentina de gestión odontológica; WhatsApp +54 9 2945 41-2517 (Patagonia).
- **Segmento y operación:** consultorio individual y, como diferencial, **Círculos Odontológicos**: cada asociado recibe su propia cuenta y el Círculo obtiene un panel institucional de producción.
- **Agenda y reserva:** vistas día/semana/mes, lista de espera para recuperar huecos, enlace público de consultas y portal del paciente con autogestión según configuración.
- **Recordatorios:** no evidenciados en el sitio (ni WhatsApp ni email declarados como módulo).
- **Ficha y odontograma:** odontograma con piezas y superficies, registro periodontal, prácticas por fecha/pieza/cara, documentos, consentimientos y accesos por rol.
- **Cobros e integraciones:** registro de prácticas, pagos y saldos, cuenta del paciente y circuito de remitos para el Círculo; pasarela de pago no evidenciada.
- **Comercial y tracción:** ARS 15.000/mes con 50% de descuento de lanzamiento (lista ARS 30.000); institucional por cotización. Declara **22 odontólogos registrados** y convenio con el Círculo Odontológico de Esquel (dato verificable y de escala real).
- **Fortalezas / límites:** producto sobrio, con demo navegable real y una cuña institucional poco explotada por la competencia; límite: escala mínima y ausencia de recordatorios publicados, justo la función que el mercado usa para vender.
- **Fuente:** https://odontosuite.com.ar/ (2026-11-23)

#### 4) DentalFLOW
- **Producto, proveedor y país:** DentalFLOW, producto de TrapelTech, con base en Choele Choel, Río Negro; WhatsApp +54 9 298 436-6202.
- **Segmento y operación:** consultorio odontológico argentino, de un profesional a clínica con varias sedes; discurso explícito de "hecho para la odontología argentina" (sobreturno, obras sociales, vocabulario local).
- **Agenda y reserva:** reserva online 24/7 por enlace propio, solo con DNI (sin app ni cuenta del paciente), cancelación y reprogramación autónoma; agenda en tiempo real con control de doble reserva a nivel de base.
- **Recordatorios:** **hoy por email**; WhatsApp figura como "próximamente", igual que obras sociales, señas y facturación.
- **Ficha y odontograma:** ficha con odontograma por pieza (sano, caries, obturado, corona), notas de evolución con opción privada, radiografías y fotos.
- **Cobros e integraciones:** no evidenciados; solo valor orientativo del tratamiento al reservar y reportes de ingresos por profesional.
- **Comercial y tracción:** precio no publicado (por cantidad de profesionales y sedes, vía WhatsApp), prueba gratuita sin tarjeta, sin permanencia, migración desde Excel incluida.
- **Fortalezas / límites:** la mejor experiencia de reserva del grupo (mobile-first, sin fricción para el paciente) y postura de seguridad explícita (Ley 25.326, aislamiento por consultorio, auditoría de accesos); límite: le faltan exactamente las tres funciones que el resto ya vende (WhatsApp, obras sociales, cobros).
- **Fuente:** https://dentalflow.ar/ (2026-11-23)

#### 5) Dentatools
- **Producto, proveedor y país:** Dentatools, con landing específica para Argentina (`/ar`) y aplicación en `app.dentatools.co`; país del proveedor **no evidenciado** en el sitio, aunque opera comercialmente en Argentina con precios en pesos y factura C.
- **Segmento y operación:** consultorios de **cobro particular** en CABA, GBA e interior; declara no gestionar autorizaciones ni liquidaciones de obras sociales ni prepagas.
- **Agenda y reserva:** agenda compartida por consultorio y **auto-agendado** por enlace: el paciente elige un turno disponible y la agenda se bloquea sola.
- **Recordatorios:** WhatsApp 100% automático incluido, sin costo por mensaje declarado.
- **Ficha y odontograma:** historia clínica con anamnesis, antecedentes, alergias, evolución fechada y odontograma interactivo con historial por pieza; fotos, radiografías y documentos.
- **Cobros e integraciones:** cobros en pesos, presupuestos en PDF, ingresos/egresos, cuentas por cobrar y liquidación de doctores; roles y permisos.
- **Comercial y tracción:** **ARS 76.500/mes IVA incluido, usuarios ilimitados, sin precio por asiento**; sin tarjeta para registrarse y sin permanencia. No publica cantidad de clientes.
- **Fortalezas / límites:** el precio único con usuarios ilimitados es la propuesta más simple de comparar del mercado y ataca el dolor del costo por profesional; límite: dejar afuera obras sociales lo saca del segmento de clínicas con cobertura.
- **Fuente:** https://dentatools.co/ar/ (2026-11-23)

#### 6) DentalCore
- **Producto, proveedor y país:** DentalCore, creado por el odontólogo Alfredo Di Tullio (MN 40.973) con CTO Ignacio Naveilhan; base en La Plata, CUIT argentino y páginas comerciales para 8 países LatAm.
- **Segmento y operación:** consultorio unipersonal y clínicas de hasta 100 usuarios; se posiciona como "sistema de información en salud con soporte a la decisión clínica (CDSS)", no solo agenda.
- **Agenda y reserva:** agenda con recordatorios a 48 y 24 h, confirmación/cancelación con un toque y liberación automática del horario; link de turno en WhatsApp.
- **Recordatorios:** WhatsApp por **API oficial de Meta con el número de la clínica**, más email y SMS; incluye 10 SMS/mes y USD 0,35 por SMS extra.
- **Ficha y odontograma:** odontograma con más de 50 hallazgos por cara o pieza, periodontograma, 19 módulos clínicos con flujo por especialidad y 14 motores de alerta (alergias, medicación, contraindicaciones).
- **Cobros e integraciones:** factura electrónica ARCA desde el cobro, obras sociales y prepagas, Mercado Pago/tarjeta/transferencia, exportación en PDF y **HL7 FHIR**; receta electrónica con inscripción en ReNaPDiS **en trámite**.
- **Comercial, seguridad y tracción:** ARS 75.000/mes con 2 usuarios + ARS 15.000 por usuario extra, prueba de 7 días, sin permanencia; base de datos aislada por clínica, auditoría de accesos, Ley 26.529 (historia clínica y consentimiento). Fundador con matrícula y publicaciones verificables; sin cifra pública de clientes.
- **Fortalezas / límites:** el producto con mayor profundidad clínica y la historia de origen más creíble del grupo; límite: complejidad de implementación y dependencia de la figura del fundador.
- **Fuente:** https://dentalcore.app/ (2026-11-23)

#### 7) DentalSaaS
- **Producto, proveedor y país:** DentalSaaS, de DelRioTech SAS, Santiago del Estero, Argentina; WhatsApp +54 9 385 689-7929.
- **Segmento y operación:** consultorio (1 odontólogo + 1 secretaria) hasta clínica de alto volumen; catálogo nacional de obras sociales precargado para Argentina.
- **Agenda y reserva:** agenda diaria/semanal/mensual por profesional, bloqueo de feriados y vacaciones, detección de solapamientos; auto-agendamiento disponible desde el plan Clínica.
- **Recordatorios:** WhatsApp automático 24 h y 2 h antes, con **mensajes ilimitados**; el servicio **requiere configuración adicional** (propia o asistida por DelRioTech) y el costo se consulta aparte.
- **Ficha y odontograma:** historia clínica con odontograma interactivo adulto e infantil, periodontograma y fichas por disciplina (ortodoncia, periodoncia, endodoncia, implantología, prótesis, cirugía).
- **Cobros e integraciones:** caja, cobros online con MercadoPago, obras sociales con planilla mensual, liquidación de profesionales, laboratorios, stock, white label y auditoría completa de acciones.
- **Comercial y tracción:** ARS 59.000/mes Consultorio (300 pacientes, 300 turnos), ARS 149.000/mes Clínica (5 odontólogos, 1.000 pacientes), ARS 349.000/mes Pro (ilimitado); sin permanencia; add-on de asistente de IA por WhatsApp. Sin cifra pública de clientes.
- **Fortalezas / límites:** la arquitectura de planes más explícita (límites de pacientes, turnos y GB) y facturación con add-ons claros; límite: el WhatsApp, que es el corazón del producto, no está incluido de hecho en el precio.
- **Fuente:** https://dental.delriotech.com.ar/ (2026-11-23)

#### 8) ClinIA (OdontoClinIA)
- **Producto, proveedor y país:** ClinIA, desarrollado por Emprinet (Argentina, WhatsApp +54 9 358 508-3283); módulo odontológico OdontoClinIA.
- **Segmento y operación:** consultorios, clínicas PyME, servicios de odontología municipales y hospitalarios, cadenas; cada cliente recibe instancia con subdominio propio.
- **Agenda y reserva:** turnos por profesional, especialidad o sillón; turnero web y app para pacientes; reserva por WhatsApp con asistente de IA que valida contra la agenda real y reprograma.
- **Recordatorios:** WhatsApp y email automáticos, con confirmación, cancelación y reprogramación por el mismo canal.
- **Ficha y odontograma:** odontograma **FDI de 52 piezas versionado** (permanente, mixta y temporaria), caries por cara, endodoncia por conducto, plan de tratamiento con importe estimado, diagnósticos CIE-10 y asistente de IA sobre la historia.
- **Cobros e integraciones:** validación de cobertura por **API de PUCO**, facturación electrónica ARCA, circuito de obras sociales y prepagas, caja en ARS/USD/EUR, **receta electrónica HL7 FHIR** con recetario inscripto en **ReNaPDiS N.º 248** (alcance limitado al recetario, aclara el propio sitio).
- **Comercial, seguridad y tracción:** cotización por institución, **costo por usuario USD 0**, migración sin costo, backups cada 10 minutos, soporte 24/7 declarado. Tracción: identificación ReNaPDiS verificable y módulos PAMI y SUMAR+ (canal público, no privado).
- **Fortalezas / límites:** el único del relevamiento con trazabilidad regulatoria argentina verificable (ReNaPDiS) y encaje en el sector público; límite: no publica precio, lo que alarga la comparación y favorece a los competidores transparentes.
- **Fuente:** https://www.clinia.com.ar/odontologia (2026-11-23)

#### 9) TurnosYa
- **Producto, proveedor y país:** TurnosYa, aplicación argentina de turnos con app propia para iOS y Android; sitio en español rioplatense.
- **Segmento y operación:** negocios que venden turnos, no es software dental específico: no declara odontograma ni historia clínica.
- **Agenda y reserva:** agenda y reserva desde la app del negocio; el paciente pide turno desde la app; solicitud de versión TEST por iOS/Android.
- **Recordatorios:** no evidenciados en el sitio.
- **Ficha y odontograma:** no evidenciados.
- **Cobros e integraciones:** **ARCA** (facturación desde la plataforma) y **Mercado Pago** (señas y turnos completos), más cupones de descuento.
- **Comercial y tracción:** planes publicados como sección pero sin importes en el HTML servido; no publica cantidad de clientes.
- **Fortalezas / límites:** prueba de que ARCA + Mercado Pago + cupones ya es un combo disponible incluso en herramientas genéricas de turnos, lo que fija el piso de expectativa del usuario; límite: sin capa clínica no compite en el núcleo odontológico.
- **Fuente:** https://www.turnosya.com/ (2026-11-23)

#### 10) DenPro
- **Producto, proveedor y país:** DenPro, marca registrada de Elite Digital Services, LLC (EUTM 019320299), con operación multi-país por ccTLD (`.ar`, `.cl`, `.co`, `.mx`, `.com.br`, `.es`, `.py`…) y soporte telefónico +34.
- **Segmento y operación:** consultorio individual, multisede, cadenas y escuelas/universidades; el sitio `.ar` está en español rioplatense y publica precios en pesos.
- **Agenda y reserva:** calendario de turnos por odontólogo y recepción, sala de espera inteligente, lista de espera y **reserva online de pacientes**.
- **Recordatorios:** **SMS** para pacientes (módulo propio); WhatsApp aparece solo como canal comercial, no como módulo clínico.
- **Ficha y odontograma:** historia clínica electrónica, odontograma **FDI** estructurado, recetas, documentos y exportaciones de seguros.
- **Cobros e integraciones:** facturación y gestión de inventario en el plan Team; integración con ARCA/Mercado Pago **no evidenciada** en el sitio `.ar`.
- **Comercial, seguridad y tracción:** ARS 19.900/mes Basic (1 usuario) y ARS 29.900/mes Team (usuarios ilimitados), 30 días de prueba sin tarjeta, 15% off anual; AES-256, datacenters ISO 27001 en la UE, RGPD. Declara +50 consultorios (afirmación comercial).
- **Fortalezas / límites:** precio de entrada bajo con usuarios ilimitados en Team y una operación multi-país ya montada; límite: su cumplimiento está construido para RGPD europeo, no para Ley 26.529/ARCA, y el recordatorio es SMS, no WhatsApp.
- **Fuente:** https://www.denpro.ar/ (2026-11-23)

#### 11) Doctoralia (Doctoralia Pro Argentina)
- **Producto, proveedor y país:** Doctoralia Internet S.L. (grupo Docplanner), con operación argentina en `doctoraliar.com` y panel profesional en `pro.doctoralia.com/ar`.
- **Segmento y operación:** profesional individual y clínica; su producto es visibilidad + agenda + reputación, no historia clínica odontológica.
- **Agenda y reserva:** agendamiento online dentro del marketplace, con confirmación del paciente (declara que más del 30% confirma por sí mismo).
- **Recordatorios:** no evidenciados en la home argentina.
- **Ficha y odontograma:** no evidenciados; el sitio no ofrece módulo clínico dental.
- **Cobros e integraciones:** no evidenciados.
- **Comercial y tracción:** página de precios (`/ar/precio`) existe pero los importes no se capturaron; declara 4,8 de valoración en Capterra/GetApp y cumplimiento GDPR con AWS.
- **Fortalezas / límites:** la marca de mayor reconocimiento del paciente final y el mejor canal de adquisición; límite: no resuelve gestión clínica, obras sociales ni cobros, por lo que convive con un software de gestión en lugar de reemplazarlo.
- **Fuente:** https://pro.doctoralia.com/ar (2026-11-23)

#### 12) Reservo
- **Producto, proveedor y país:** Reservo, software médico con landing argentina (`reservo.com.ar`) y ventas con teléfono chileno (+56 44 221 2380).
- **Segmento y operación:** consultorios y clínicas; la landing AR declara turnero online, ficha clínica electrónica, **Mercado Pago** y cobro en pesos argentinos.
- **Agenda y reserva:** módulo de reserva en el sitio web y en Facebook, con correos de confirmación.
- **Recordatorios:** emails de confirmación; WhatsApp no evidenciado.
- **Ficha y odontograma:** ficha electrónica personalizable, recetas, exámenes y control de sesiones; odontograma específico no evidenciado.
- **Cobros e integraciones:** finanzas con boleta electrónica, presupuestos y comisiones por profesional; Mercado Pago declarado en la landing AR.
- **Comercial y tracción:** la página de precios lista los módulos incluidos (agenda, finanzas, ficha, CRM, estadísticas) pero **no expone importes**; no publica cantidad de clientes.
- **Fortalezas / límites:** llega con producto multi-rubro ya armado y discurso local explícito (pesos + Mercado Pago); límite: sin odontograma publicado y sin precio visible, compite débil contra los productos dentales nativos.
- **Fuente:** https://reservo.com.ar/precios/ (2026-11-23)

#### 13) Dentalink
- **Producto, proveedor y país:** Engenis SpA, Chile (Av. Apoquindo 5400, Santiago), con sitio dedicado a Argentina (`/ar`) y selector telefónico +54.
- **Segmento y operación:** consultorio, clínica y enterprise; declara +15.000 clínicas y presencia en +20 países (afirmación comercial).
- **Agenda y reserva:** agenda y reserva online; sitio argentino con formulario de cotización y demo.
- **Recordatorios:** módulo de comunicaciones con WhatsApp y email; además **Contact Center IA** con precio publicado de **USD 50/mes para consultorios de un solo profesional**.
- **Ficha y odontograma:** ficha clínica y odontograma (producto dental nativo).
- **Cobros e integraciones:** no evidenciado para Mercado Pago ni ARCA en las páginas consultadas.
- **Comercial, seguridad y tracción:** planes Esencial / Pro / Titanium **sin precio** ("Solicitá tu cotización"); ISO 27001, infraestructura AWS, alineación HIPAA declarada.
- **Fortalezas / límites:** el regional más maduro en certificaciones y el único con precio unitario publicado para IA telefónica; límite en Argentina: sin precio público ni integración local de cobros/facturación evidenciada.
- **Fuente:** https://www.softwaredentalink.com/ar/planes (2026-11-23)

#### 14) AgendaPro
- **Producto, proveedor y país:** AgendaPro, plataforma multi-país de agenda y gestión por rubro, con sitio argentino y selector de país (AR, CL, MX, CO, PE, UY, CR, EC, PA, ES, BR).
- **Segmento y operación:** negocios de servicios, incluida salud/estética; opera en Argentina con sitio y precios locales.
- **Agenda y reserva:** agenda y reserva online, con "agentes IA" por vertical (belleza, etc.).
- **Recordatorios:** recordatorios automáticos declarados.
- **Ficha y odontograma:** no evidenciados: no es un producto dental específico.
- **Cobros e integraciones:** no evidenciados en la página consultada.
- **Comercial y tracción:** la URL de planes (`/ar/planes`) devuelve 404 al acceso directo y los importes no pudieron capturarse; no publica cantidad de clientes en la home.
- **Fortalezas / límites:** fuerte en adquisición y en agenda multi-rubro; límite: sin capa clínica dental, mismo techo que TurnosYa, Reservio y Calendly.
- **Fuente:** https://www.agendapro.com/ar (2026-11-23)

#### 15) OdontoSoft Millennium
- **Producto, proveedor y país:** GB Systems, Buenos Aires, con producto desde 1995 y versión en español (`gbsystems.com/os`).
- **Segmento y operación:** consultorio y clínica; software de escritorio/on-premise, no SaaS.
- **Agenda y reserva:** agenda local; reserva online no evidenciada.
- **Recordatorios:** no evidenciados.
- **Ficha y odontograma:** ficha clínica y odontograma propios del producto de escritorio.
- **Cobros e integraciones:** no evidenciados.
- **Comercial y tracción:** **pago único**: USD 650 (un usuario), USD 880 (2 equipos), USD 1.100 (5), USD 1.500 (10), sin mensualidad; CD por correo +USD 80.
- **Fortalezas / límites:** evidencia de que el modelo "licencia perpetua de escritorio" sigue comercializándose en Argentina y de que hay una base instalada legacy; límite: sin nube, sin WhatsApp y sin actualizaciones continuas.
- **Fuente:** http://odontosoft.com/prices.htm (2026-11-23)

### 3.2 LatAm (sin operación argentina evidenciada)

#### 16) Clinicorp
- **Producto, proveedor y país:** Clinicorp (Brasil), fundado en 2017, con verticales de odontología, estética y franquicias.
- **Segmento y operación:** clínicas y redes; **sin operación argentina evidenciada** (sitio y planes en portugués, precios en reales).
- **Agenda y reserva:** agenda y reserva online; módulo de gestión financiera propio (Clinipay).
- **Recordatorios:** comunicación con pacientes por WhatsApp/SMS (módulo de servicios).
- **Ficha y odontograma:** software odontológico nativo con ficha y odontograma.
- **Cobros e integraciones:** gestión financiera y cobros integrados (Clinipay), cobro en reales.
- **Comercial y tracción:** Standard desde **R$ 111,93/mes** con hasta 50% off de campaña (lista R$ 159,90); declara +32.000 clínicas y +200.000 profesionales (afirmación comercial).
- **Fortalezas / límites:** escala regional y producto maduro; límite para Argentina: todo el cumplimiento (fiscal, medios de pago, obras sociales) es brasileño.
- **Fuente:** https://www.clinicorp.com/planos (2026-11-23)

#### 17) Dentidesk
- **Producto, proveedor y país:** Dentidesk, con oficina en Antonio Bellet 193, Providencia, Santiago de Chile; teléfono +56 9 7588 1906.
- **Segmento y operación:** clínica dental, universidades (DENTIDESK Académico) y sindicatos; **sin operación argentina evidenciada**.
- **Agenda y reserva:** agenda con configuración de bloques y feriados, más **botón de agendamiento online embebible** en la web de la clínica.
- **Recordatorios:** email de confirmación un día antes (el paciente confirma o anula desde el correo); WhatsApp no evidenciado.
- **Ficha y odontograma:** ficha con anamnesis, examen odontológico, **odontograma**, periodoncia, endodoncia, cirugía ortognática y ortodoncia; presupuestos por pieza y prestación.
- **Cobros e integraciones:** egresos, insumos, liquidación de sueldos por producción, convenios y descuentos; facturación local chilena, sin evidencia de Mercado Pago.
- **Comercial y tracción:** precio no publicado (licencia por clínica con fecha de expiración); sitio declara preparación para la nueva ley chilena de protección de datos; no publica cantidad de clientes.
- **Fortalezas / límites:** módulo clínico muy granular y canal universitario propio; límite: cero presencia argentina y recordatorios solo por email.
- **Fuente:** https://www.dentidesk.com/dentidesk/feature (2026-11-23)

#### 18) Odentis
- **Producto, proveedor y país:** Odentis, software dental mexicano (`odentis.mx`), con aplicación en `app.odentis.mx`.
- **Segmento y operación:** consultorio pequeño y mediano en México; sin operación argentina evidenciada.
- **Agenda y reserva:** citas y calendario; reserva online del paciente no evidenciada como módulo separado.
- **Recordatorios:** no evidenciados.
- **Ficha y odontograma:** expediente clínico y gestión de pacientes incluidos desde el plan gratuito.
- **Cobros e integraciones:** facturación básica; **CFDI y facturación SAT** desde el plan Profesional (México).
- **Comercial y tracción:** Free Trial USD-equivalente $0 (10 pacientes, 2 usuarios), Básico **MXN 499/mes** (399 anual), 14 días de prueba sin tarjeta; no publica cantidad de clientes.
- **Fortalezas / límites:** plan gratuito real como anzuelo de entrada y cumplimiento fiscal mexicano; límite: la barrera de entrada a Argentina es total (SAT vs. ARCA).
- **Fuente:** https://odentis.mx/pricing/ (2026-11-23)

#### 19) SofDental
- **Producto, proveedor y país:** SofDental, proveedor ecuatoriano de software dental.
- **Segmento y operación:** consultorio y clínica; sin operación argentina evidenciada.
- **Agenda y reserva:** agenda con reserva online.
- **Recordatorios:** recordatorios a pacientes declarados.
- **Ficha y odontograma:** ficha clínica y odontograma propios.
- **Cobros e integraciones:** facturación electrónica SRI declarada como **"próximamente"**; Mercado Pago no evidenciado.
- **Comercial y tracción:** USD 15 / 29 / 45 por mes según plan (precio en dólares, útil como referencia de precio regional); no publica cantidad de clientes.
- **Fortalezas / límites:** precio bajo en USD y producto completo para su mercado; límite: facturación electrónica todavía pendiente en su propio país.
- **Fuente:** https://www.sofdental.com/ (2026-11-23)

#### 20) DentalBit
- **Producto, proveedor y país:** DentalBit, de DS Desenvolvimento de Software Aplicativos e Sistemas Ltda (CNPJ 26.244.342/0001-40), Brasil.
- **Segmento y operación:** **marketplace/directorio de pacientes** que buscan dentista por geolocalización; no es un sistema de gestión.
- **Agenda y reserva:** del lado del paciente: busca profesional cercano y marca consulta; del lado del profesional no se evidencia agenda clínica.
- **Recordatorios:** no evidenciados.
- **Ficha y odontograma:** no evidenciados.
- **Cobros e integraciones:** no evidenciados; contacto solo por WhatsApp.
- **Comercial y tracción:** no publica planes para profesionales en la home; declara "miles de clínicas" sin cifra verificable.
- **Fortalezas / límites:** muestra el modelo de captación de pacientes (directorio) como negocio adyacente al software; límite: no resuelve gestión ni operación del consultorio.
- **Fuente:** https://www.dentalbit.com.br/ (2026-11-23)

### 3.3 Internacional (referencia, sin presencia argentina evidenciada)

#### 21) Nubimed
- **Producto, proveedor y país:** Nubimed, software de gestión clínica con sede en Barcelona (España), con módulo dental dentro de una suite multiespecialidad.
- **Segmento y operación:** clínicas y centros médicos españoles; sin operación argentina evidenciada.
- **Agenda y reserva:** gestión de citas médicas y sala de espera.
- **Recordatorios:** recordatorios a pacientes (WhatsApp/SMS/email según módulo).
- **Ficha y odontograma:** historia clínica y módulo dental; odontograma específico no evidenciado en la home.
- **Cobros e integraciones:** contabilidad, facturación, mutuas, inventario y SEOGA (España).
- **Comercial y tracción:** página de planes y precios existe pero los importes no se capturaron; no publica cantidad de clientes.
- **Fortalezas / límites:** suite administrativa profunda (mutuas, contabilidad, proveedores); límite: su modelo de financiación sanitaria es español y no traslada a obras sociales argentinas.
- **Fuente:** https://www.nubimed.com/planes-precios/ (2026-11-23)

#### 22) Open Dental
- **Producto, proveedor y país:** Open Dental Software, Salem, Oregón (EE.UU.); modelo on-premise con opción de nube.
- **Segmento y operación:** consultorio de cualquier tamaño en EE.UU.; sin operación argentina evidenciada (precios por país en su tabla de fees).
- **Agenda y reserva:** agenda completa, módulo de paciente y formularios digitales.
- **Recordatorios:** email y SMS del ecosistema estadounidense.
- **Ficha y odontograma:** **graphical tooth chart**, imágenes, recetas electrónicas, reportes estándar y consultas de usuario.
- **Cobros e integraciones:** facturación de seguros estadounidense, interoperabilidad con otras herramientas; sin evidencia de ARCA/Mercado Pago.
- **Comercial y tracción:** **USD 199/mes por locación** (EE.UU., contrato 12 meses, hasta 3 profesionales), con conversión de datos arancelada aparte; comunidad y foro activos.
- **Fortalezas / límites:** el referente de "software dental completo y configurable" a precio previsible; límite: su modelo de ingresos depende del seguro odontológico americano, inexistente en Argentina.
- **Fuente:** https://www.opendental.com/site/fees.html (2026-11-23)

#### 23) Curve Dental
- **Producto, proveedor y país:** Curve Dental (EE.UU./Canadá), 100% nube, con inversión declarada de USD 200 M en I+D.
- **Segmento y operación:** clínica; sin operación argentina evidenciada.
- **Agenda y reserva:** agenda y **patient engagement** (Curve GRO) para reserva y comunicación.
- **Recordatorios:** automatizados dentro de GRO.
- **Ficha y odontograma:** charting, imaging, ePrescribe, gestión de archivos y cartas.
- **Cobros e integraciones:** **Curve Pay**, facturación de seguros, verificación de elegibilidad, planes de membresía.
- **Comercial y tracción:** precio no evidenciado en las páginas consultadas; no publica cantidad de clientes en la home.
- **Fortalezas / límites:** el mejor ejemplo de "nube + pagos + engagement" empaquetados; límite: pensado para el circuito de seguros estadounidense.
- **Fuente:** https://www.curvedental.com/ (2026-11-23)

#### 24) Dentrix
- **Producto, proveedor y país:** Dentrix, de Henry Schein One (EE.UU.).
- **Segmento y operación:** clínica mediana y grande; sin operación argentina evidenciada.
- **Agenda y reserva:** agenda y experiencia de paciente dentro de la suite.
- **Recordatorios:** comunicaciones automatizadas de la suite.
- **Ficha y odontograma:** charting, imaging, **IA clínica** (detección automática en radiografías, documentación manos libres).
- **Cobros e integraciones:** seguros, facturación y cobranzas integradas; elegibilidad.
- **Comercial y tracción:** precio no evidenciado (venta por representante); respaldo de Henry Schein.
- **Fortalezas / límites:** profundidad funcional y respaldo corporativo; límite: costo total y complejidad de implementación fuera del mercado estadounidense.
- **Fuente:** https://www.dentrix.com/ (2026-11-23)

#### 25) Eaglesoft
- **Producto, proveedor y país:** Eaglesoft, de Patterson Dental (EE.UU.).
- **Segmento y operación:** clínica; sin operación argentina evidenciada.
- **Agenda, recordatorios, ficha, cobros:** **no evidenciados**: el sitio `eaglesoft.net` no respondió en dos intentos (error de transporte) el 2026-11-23.
- **Comercial y tracción:** no evidenciado.
- **Fortalezas / límites:** se incluye solo para dejar constancia de que fue parte de la lista de candidatos y **no pudo verificarse**; cualquier afirmación sobre su producto queda fuera de este informe.
- **Fuente:** https://www.eaglesoft.net/ (intento fallido, 2026-11-23)

#### 26) Clinic Cloud
- **Producto, proveedor y país:** Clinic Cloud, de Doctoralia España (grupo Docplanner), con sede en Barcelona.
- **Segmento y operación:** clínica multiespecialidad en España; sin operación argentina evidenciada.
- **Agenda y reserva:** agenda multi-profesional y multi-sede, con integración a Doctoralia para visibilidad y reserva online.
- **Recordatorios:** **WhatsApp, SMS y email** con recordatorios y confirmaciones automáticas.
- **Ficha y odontograma:** historia clínica con asistente de IA (Noa Notes/Noa Evidence); **módulo dental no evidenciado**.
- **Cobros e integraciones:** facturación electrónica compatible con Verifactu y TicketBAI, mutuas y SEOGA, inventario y firma de consentimientos.
- **Comercial y tracción:** página `/tarifas` existe pero los importes no se capturaron; declara +12.000 doctores y certificación RGPD.
- **Fortalezas / límites:** el mejor ejemplo europeo de "software + marketplace de pacientes" (mismo dueño de Doctoralia); límite: sin odontograma evidenciado y sin capa argentina.
- **Fuente:** https://clinic-cloud.com/ (2026-11-23)

#### 27) Reservio
- **Producto, proveedor y país:** Reservio, grupo ABUGO (República Checa), software de reservas multi-rubro con app Android/iOS.
- **Segmento y operación:** negocios de servicios (belleza, fitness, salud, educación); sin operación argentina evidenciada.
- **Agenda y reserva:** calendario, sitio de reservas propio, link y QR, formulario embebido.
- **Recordatorios:** SMS y email automatizados.
- **Ficha y odontograma:** **no tiene**: no es software clínico.
- **Cobros e integraciones:** pagos online y POS integrados.
- **Comercial y tracción:** plan gratuito permanente y planes pagos (importes no capturados); declara 500.000 negocios, 20 M de reservas/año y 4,8 en Capterra/App Store/Google Play (afirmaciones comerciales).
- **Fortalezas / límites:** prueba de que un plan gratuito y una experiencia de reserva simple bastan para escalar volumen; límite: nada de historia clínica, odontograma ni obras sociales.
- **Fuente:** https://www.reservio.com/ (2026-11-23)

#### 28) Calendly
- **Producto, proveedor y país:** Calendly (EE.UU.), estándar de facto para agendar reuniones.
- **Segmento y operación:** individuos y equipos de cualquier rubro; sin operación argentina específica evidenciada.
- **Agenda y reserva:** enlaces de reserva, integración con calendarios y extensión de navegador.
- **Recordatorios:** notificaciones y recordatorios automáticos.
- **Ficha y odontograma:** **no tiene**.
- **Cobros e integraciones:** módulo de pagos y contactos; integraciones vía marketplace.
- **Comercial y tracción:** plan gratuito y planes pagos (importes no capturados en la página consultada).
- **Fortalezas / límites:** el "sustituto gratuito" contra el que se compara cualquier solución de turnos: si el producto nuevo no ofrece algo que Calendly no tenga, el usuario no paga; límite: nada clínico ni fiscal argentino.
- **Fuente:** https://calendly.com/pricing (2026-11-23)

---

## 4. Patrones del mercado (lectura transversal, sin extrapolar)

1. **Dos generaciones conviven.** SaaS nativo con precios en pesos (2024–2026) frente a licencia perpetua de escritorio (OdontoSoft, desde 1995). El segundo sigue vendiendo, lo que sugiere base instalada a migrar.
2. **El precio por profesional está bajo presión.** Dentatools (usuarios ilimitados por ARS 76.500) y ClinIA (USD 0 por usuario) atacan explícitamente el cobro por asiento; DentalSaaS y DentalHub mantienen planes por cantidad de profesionales con topes de pacientes y turnos.
3. **El descuento de lanzamiento es la norma, no la excepción.** DentalHub (50%), OdontoSuite (50%), DentalCore (30% fundador), Clinicorp (hasta 50% de campaña). Cualquier comparación de precios sin fecha queda distorsionada.
4. **WhatsApp se vende como función y se cobra como infraestructura.** DentalSoft publica USD 0,026/mensaje; DentalSaaS exige configuración adicional; DentalCore usa la API oficial de Meta. El costo real por consultorio no es el abono.
5. **La IA se parte en dos:** administrativa (agendar, recordar, responder) ya está en producción en ClinIA, DentalCore, DentalSoft y DentalSaaS; clínica (diagnóstico) casi nadie la ofrece y los que la mencionan aclaran que la decisión es del profesional.
6. **La conformidad regulatoria argentina es un diferenciador verificable.** ReNaPDiS (ClinIA, ID 248), Ley 26.529 (DentalCore, DentalSoft, DentalFLOW), Ley 25.326 (DentalFLOW) y ARCA aparecen en el discurso; los productos extranjeros declaran RGPD/HIPAA, que no cubren esas obligaciones.
7. **Los canales de venta son WhatsApp y demo, no formulario.** Prácticamente todos los productos argentinos cierran con "escribinos por WhatsApp" y ofrecen demo autoservicio; los regionales y globales usan "solicitá cotización".
8. **Los Círculos Odontológicos y los municipios son canales B2B2C poco disputados.** OdontoSuite los atiende de forma nativa; ClinIA tiene módulos PAMI y SUMAR+.

---

## 5. Fuentes consultadas

Todas consultadas el **2026-11-23**.

**Argentina**
1. DentalSoft — https://www.dentalsoft.com.ar/funcionalidades
2. DentalSoft, precios y FAQ — https://www.dentalsoft.com.ar/
3. DentalHub — https://dentalhub.com.ar/
4. OdontoSuite — https://odontosuite.com.ar/
5. DentalFLOW — https://dentalflow.ar/
6. Dentatools (Argentina) — https://dentatools.co/ar/
7. DentalCore — https://dentalcore.app/
8. DentalSaaS (DelRioTech SAS) — https://dental.delriotech.com.ar/
9. ClinIA, módulo odontología — https://www.clinia.com.ar/odontologia
10. TurnosYa — https://www.turnosya.com/
11. DenPro Argentina — https://www.denpro.ar/
12. Doctoralia Pro Argentina — https://pro.doctoralia.com/ar
13. Reservo Argentina, precios — https://reservo.com.ar/precios/
14. Reservo Argentina, home — https://reservo.com.ar/
15. OdontoSoft Millennium, precios — http://odontosoft.com/prices.htm
16. OdontoSoft Millennium, home — https://www.odontosoft.com/

**LatAm**
17. Dentalink Argentina, planes — https://www.softwaredentalink.com/ar/planes
18. Dentalink Argentina, home — https://www.softwaredentalink.com/ar
19. Clinicorp, planes — https://www.clinicorp.com/planos
20. Clinicorp, home — https://www.clinicorp.com/
21. Dentidesk, características — https://www.dentidesk.com/dentidesk/feature
22. Dentidesk, home — https://www.dentidesk.com/
23. Odentis, precios — https://odentis.mx/pricing/
24. SofDental — https://www.sofdental.com/
25. DentalBit — https://www.dentalbit.com.br/
26. AgendaPro Argentina — https://www.agendapro.com/ar

**Internacional**
27. Nubimed, planes — https://www.nubimed.com/planes-precios/
28. Nubimed, home — https://www.nubimed.com/
29. Open Dental, fees — https://www.opendental.com/site/fees.html
30. Open Dental, home — https://www.opendental.com/
31. Curve Dental — https://www.curvedental.com/
32. Dentrix — https://www.dentrix.com/
33. Eaglesoft — https://www.eaglesoft.net/ (**sin respuesta**, 2 intentos)
34. Clinic Cloud — https://clinic-cloud.com/
35. Reservio — https://www.reservio.com/
36. Reservio, precios — https://www.reservio.com/pricing
37. Calendly, precios — https://calendly.com/pricing
38. Cliniko, precios (referencia de tarifa por profesional en USD) — https://www.cliniko.com/pricing/
39. Dentaltix (verificado y **descartado**: es depósito dental online, no software de gestión) — https://www.dentaltix.com/es

**Búsqueda de candidatos**
40. DuckDuckGo HTML (descubrimiento, usado por indisponibilidad del buscador integrado) — https://html.duckduckgo.com/html/

---

## 6. Candidatos a verificar por el usuario

Seis fuentes concretas, elegidas porque cada una puede **cambiar una conclusión** de este informe. No se pudieron capturar en esta sesión por renderizado JavaScript, error del sitio o requerimiento de formulario.

| # | Qué verificar | Fuente exacta | Por qué importa | Qué haría cambiar |
|---|---|---|---|---|
| 1 | Precio real de AgendaPro Argentina y si tiene módulo dental | https://www.agendapro.com/ar (sección "Precios"; `/ar/planes` devolvió 404 al acceso directo) | Es el competidor de agenda con más tráfico del país y quedó sin precio en la tabla | Si publica plan dental con odontograma, pasa de "genérico" a competidor directo en la franja baja |
| 2 | Precio de Doctoralia Argentina por profesional | https://pro.doctoralia.com/ar/precio | Es el canal por el que el paciente busca dentista; su tarifa fija el costo de adquisición del mercado | Si el plan básico es barato, el producto nuevo debe integrarse, no competir |
| 3 | Precio y planes de Reservo Argentina en pesos | https://reservo.com.ar/precios/ | Landing AR declara Mercado Pago y pesos, pero sin importes | Si el precio es bajo, presiona la franja de ARS 15.000–30.000 |
| 4 | Tarifa de Dentalink para Argentina y qué incluye el Contact Center IA | https://www.softwaredentalink.com/ar/planes y https://www.softwaredentalink.com/ar/inteligencia-artificial/contact-center | Es el regional con certificaciones y el único con IA telefónica a USD 50/mes publicados | Si su plan base entra por debajo de ARS 40.000, el techo de precio del mercado baja |
| 5 | Precio de lista y condiciones vigentes de DentalHub y OdontoSuite (descuentos de lanzamiento) | https://dentalhub.com.ar/precios y https://odontosuite.com.ar/ (sección Planes) | Ambos publican 50% off; comparar contra precio de lista cambia el posicionamiento | Si el descuento vence, el piso real del mercado sube a ARS 30.000–84.000 |
| 6 | Existencia y estado real de Eaglesoft en el mercado hispanohablante | https://www.eaglesoft.net/ (no respondió) y su distribuidor para LatAm | Es la única fila del informe con evidencia cero | Si tiene distribuidor argentino, entra un competidor corporativo (Patterson) no contemplado |

**Verificaciones adicionales sugeridas (no bloqueantes):** validez vigente del registro ReNaPDiS N.º 248 en el listado oficial del Ministerio (`argentina.gob.ar/salud/digital/renapdis/receta-electronica/plataformas`), y estado de la inscripción ReNaPDiS de DentalCore (el sitio la declara "en trámite").

---

## 7. Anexo — evaluados y descartados como "software de gestión"

Estos nombres figuraban en la lista inicial y se verificaron, pero **no son sistemas de gestión odontológica**; incluirlos en la comparación habría distorsionado el mapa competitivo.

| Nombre | Qué es realmente (evidencia) | Decisión |
|---|---|---|
| **Dentaltix** | Depósito dental online español con más de 60.000 productos y 200 marcas; vende insumos, no software | Descartado del comparativo; útil solo como canal de distribución del segmento |
| **DentalBit** | Directorio/marketplace brasileño de dentistas por geolocalización | Se mantiene en la tabla como modelo de captación, marcado como no-clínico |
| **Google Calendar** | Calendario genérico; sin agenda de consultorio, ficha ni cobros | Descartado: es infraestructura que varios productos integran (DentalSoft, DentalCore) |
| **Dentaly / Odentix / dentalink.com.ar** | Dominios argentinos que no respondieron o no devolvieron contenido en dos intentos | **No verificados**: no se afirma nada sobre su producto en este informe |
| **Cliniko** | Software de gestión por profesionales (Australia), con precios en USD | Se usa solo como referencia de tarifa: USD 45/mes 1 profesional, USD 95/mes 2–5 |
