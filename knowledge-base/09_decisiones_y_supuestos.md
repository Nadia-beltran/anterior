# Decisiones y Supuestos

## Decisiones documentadas

### DD-01 — Backend Spring Boot + frontend TypeScript vanilla
**Decisión:** backend Java 17 / Spring Boot 3.3 con Gradle, Hibernate y PostgreSQL; frontend en TypeScript sin framework.
**Contexto:** el grupo definió el stack durante el Discovery.
**Alternativas consideradas:** Node/TypeScript full-stack; Next.js; Java con frontend en React.
**Justificación:** el backend expresa bien el dominio de agenda y las reglas transaccionales; TypeScript vanilla mantiene el frontend chico y sin dependencias de framework.
**Trade-offs aceptados:** más código manual de UI; necesidad de instalar JDK 17+ antes de Apply.

### DD-02 — Una instalación por consultorio (single-tenant)
**Decisión:** cada consultorio tiene su propia instancia y base de datos. `Clinic` existe como entidad, pero no hay multi-tenant en el MVP.
**Contexto:** el segmento objetivo es consultorio chico; multi-sucursal quedó post-MVP.
**Alternativas consideradas:** SaaS multi-tenant con `clinic_id` en todas las tablas.
**Justificación:** reduce complejidad de seguridad, respaldos y despliegue en un plazo corto.
**Trade-offs aceptados:** para vender a varios consultorios hay que desplegar varias instancias; migrar a multi-tenant será un cambio posterior.

### DD-03 — Paciente sin cuenta en el MVP
**Decisión:** el paciente reserva con nombre, DNI y contacto, y gestiona su turno con un código único.
**Contexto:** los competidores con mejor experiencia (DentalFLOW) reservan sin app ni cuenta.
**Alternativas consideradas:** registro con email y contraseña; login social.
**Justificación:** elimina fricción en el canal público y evita almacenar credenciales de pacientes.
**Trade-offs aceptados:** el código de gestión debe ser seguro y no adivinable; no hay historial de turnos para el paciente.

### DD-04 — WhatsApp como puerto, no como integración activa
**Decisión:** se define `NotificationPort` con adaptador de email (activo) y de WhatsApp (simulado).
**Contexto:** la API de WhatsApp es un servicio pago y la restricción del trabajo es "sin servicios pagos".
**Alternativas consideradas:** dejar WhatsApp fuera del diseño; integrarlo con credenciales de prueba.
**Justificación:** el dominio queda preparado para activarlo sin reescribir casos de uso.
**Trade-offs aceptados:** en el MVP no se envía ningún mensaje real por WhatsApp.

### DD-05 — Seña manual, sin pasarela
**Decisión:** la seña se registra en recepción con importe y medio de pago; no hay cobro online.
**Contexto:** se excluyó Mercado Pago del MVP y hay restricción de no usar servicios pagos.
**Alternativas consideradas:** integrar Mercado Pago en modo sandbox.
**Justificación:** evita dependencia externa y mantiene el foco en la agenda.
**Trade-offs aceptados:** no se puede cobrar la seña antes de que el paciente llegue al consultorio.

### DD-06 — Doble defensa contra el solapamiento
**Decisión:** la regla se valida en el dominio con `AgendaPolicy` y además se impone con una restricción `EXCLUDE USING gist` en PostgreSQL.
**Contexto:** el riesgo principal elegido por el grupo es la corrección de la agenda.
**Alternativas consideradas:** solo validación en aplicación; solo restricción en base.
**Justificación:** la validación en aplicación da mensajes claros; la restricción en base cubre la concurrencia.
**Trade-offs aceptados:** las migraciones necesitan la extensión `btree_gist`.

### DD-07 — Email como canal de recordatorios del MVP
**Decisión:** los recordatorios salen por email a las 24 h y 2 h antes del turno.
**Contexto:** es el único canal activo permitido por las restricciones.
**Alternativas consideradas:** notificación in-app; SMS.
**Justificación:** sin costo por mensaje y sin aprobaciones externas.
**Trade-offs aceptados:** depende de que el paciente tenga email y lo revise.

### DD-08 — Un único change implementable
**Decisión:** del MVP completo se implementará un solo change OPSX: *"Crear un turno evitando solapamientos por profesional y por sillón"*.
**Contexto:** el trabajo exige un change completo (propose → apply → verify → archive) y el plazo es corto.
**Alternativas consideradas:** implementar la agenda completa; elegir cancelación o reprogramación como change.
**Justificación:** es el caso con reglas verificables y escenarios de borde claros (feliz, error de negocio, borde).
**Trade-offs aceptados:** el resto del MVP queda especificado pero no implementado en esta entrega.

### DD-09 — Ficha clínica mínima
**Decisión:** anamnesis, alergias, medicación, notas y odontograma FDI por pieza y superficie.
**Contexto:** el producto no compite en profundidad clínica (DentalCore y ClinIA ya lo hacen).
**Alternativas consideradas:** excluir la ficha del MVP.
**Justificación:** el turno necesita contexto clínico para ser útil al odontólogo.
**Trade-offs aceptados:** no hay imágenes, receta electrónica, periodontograma ni firma digital.

## Supuestos inferidos

### SU-01 — El consultorio objetivo tiene entre 1 y 3 sillones
**Supuesto:** el cliente inicial es un consultorio chico con uno a tres sillones y un dueño que atiende.
**Origen:** segmento elegido en el Discovery (`docs/discovery/discovery.md`).
**Riesgo si es falso:** el modelo de agenda y los permisos podrían quedar cortos para clínicas medianas.
**Cómo validar:** entrevistar a 3 consultorios del segmento antes de Apply.

### SU-02 — El sillón es un recurso compartido
**Supuesto:** cualquier profesional puede usar cualquier sillón activo, salvo bloqueo explícito.
**Origen:** el Discovery no definió asignación fija de sillón por profesional.
**Riesgo si es falso:** la validación de solapamiento por sillón sería demasiado restrictiva o demasiado laxa.
**Cómo validar:** confirmar con el usuario en la fase Propose (pregunta abierta Q-03).

### SU-03 — Cada prestación tiene una duración estándar
**Supuesto:** la duración se define por prestación y no varía por paciente.
**Origen:** RN-AG-04 del Discovery.
**Riesgo si es falso:** haría falta duración ajustable por turno.
**Cómo validar:** consultar si hay prestaciones con duración variable según el caso.

### SU-04 — El paciente tiene email
**Supuesto:** el canal de recordatorio del MVP llega al paciente por email.
**Origen:** restricción de no usar WhatsApp pago.
**Riesgo si es falso:** los recordatorios no llegan y la métrica de ausencias no mejora.
**Cómo validar:** medir la proporción de turnos con email válido en el piloto.

### SU-05 — El staff usa email y contraseña
**Supuesto:** no hace falta SSO ni login social para recepción, odontólogos y administrador.
**Origen:** simplicidad del MVP.
**Riesgo si es falso:** habría que sumar un proveedor de identidad.
**Cómo validar:** confirmar con el consultorio antes de Apply.

### SU-06 — El grupo continúa con 5 integrantes
**Supuesto:** el docente autoriza un grupo de 5 aunque el documento fije un máximo de 3.
**Origen:** confirmación explícita del usuario durante la fundación.
**Riesgo si es falso:** la entrega quedaría fuera de consigna.
**Cómo validar:** confirmar por escrito con el docente antes de la entrega.

### SU-07 — Se instalará JDK 17+ antes de Apply
**Supuesto:** la máquina de desarrollo tendrá JDK y podrá ejecutar Gradle.
**Origen:** el stack elegido requiere Java y hoy no está instalado.
**Riesgo si es falso:** el change no compila ni corre tests.
**Cómo validar:** `java -version` antes de empezar Apply.

### SU-08 — El grupo completará la verificación de fuentes
**Supuesto:** los 5 integrantes abrirán y verificarán al menos 5 fuentes del informe.
**Origen:** requisito explícito de la consigna.
**Riesgo si es falso:** el informe queda incompleto y se pierden 10 puntos de la evaluación.
**Cómo validar:** revisar la sección "Verificación de fuentes" antes de la entrega.
