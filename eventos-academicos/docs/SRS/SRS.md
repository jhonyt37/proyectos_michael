# Software Requirements Specification (SRS)
## Plataforma de Gestión de Eventos Académicos — Universidad Javeriana
**Versión:** 1.0 | **Fecha:** Abril 2026 | **Estándar:** ISO/IEC/IEEE 29148

---

## 1. IDENTIFICACIÓN Y ANÁLISIS DE STAKEHOLDERS

| Stakeholder | Rol | Necesidad Principal | Nivel de Influencia |
|---|---|---|---|
| Organizador de Eventos | Profesor / Coordinador | Crear y gestionar eventos sin procesos manuales | Alto |
| Asistente/Participante | Estudiante / Docente / Externo | Descubrir e inscribirse en eventos fácilmente | Alto |
| Ponente/Conferencista | Experto invitado | Recibir invitación formal y gestionar su sesión | Medio |
| Revisor | Evaluador (call for papers) | Recibir y evaluar propuestas con rúbrica clara | Medio |
| Administrador del Sistema | Personal TI | Supervisar la plataforma y aprobar publicaciones | Alto |
| Decanatura / Dirección | Directivos | Ver métricas institucionales y reportes comparativos | Medio |

---

## 2. REQUERIMIENTOS FUNCIONALES

### Priorización MoSCoW

#### MUST HAVE (Obligatorios)

| ID | Requerimiento | Actor | Criterio de Aceptación |
|---|---|---|---|
| RF-001 | El sistema debe permitir a un Organizador crear un evento con: título, descripción, modalidad (presencial/virtual/híbrido), fecha/hora inicio-fin, ubicación o enlace virtual, capacidad máxima, tipo de inscripción (gratuita/paga), precio y categoría | Organizador | El evento queda en estado DRAFT y puede ser editado antes de publicar |
| RF-002 | El sistema debe permitir al Organizador publicar un evento en estado DRAFT, haciéndolo visible en el catálogo público | Organizador | El evento cambia a estado PUBLISHED y aparece en el catálogo |
| RF-003 | El sistema debe mostrar un catálogo de eventos publicados filtrable por: categoría, modalidad y fecha | Asistente | Los filtros combinados retornan únicamente eventos que cumplan todos los criterios seleccionados |
| RF-004 | El sistema debe permitir al Asistente inscribirse en un evento publicado con cupos disponibles | Asistente | Se crea una inscripción en estado CONFIRMED (gratuito) o PENDING (pago) y se descuenta un cupo del evento |
| RF-005 | El sistema debe garantizar consistencia en inscripciones concurrentes: si dos usuarios intentan tomar el último cupo simultáneamente, solo uno debe obtenerlo | Sistema | Prueba de carga con 100 requests simultáneos al último cupo resulta en exactamente 1 inscripción CONFIRMED |
| RF-006 | El sistema debe enviar confirmación automática al Asistente tras inscribirse exitosamente | Sistema | El asistente recibe notificación en la app con los datos del evento |
| RF-007 | El sistema debe permitir al Asistente cancelar su inscripción según política del evento | Asistente | La inscripción cambia a CANCELLED y el cupo se libera en el evento |
| RF-008 | El sistema debe permitir al Organizador ver la lista de inscritos de su evento en tiempo real | Organizador | La lista se actualiza sin necesidad de recargar la pantalla |
| RF-009 | El sistema debe permitir al Organizador cancelar un evento, notificando a todos los inscritos | Organizador | El evento pasa a CANCELLED, todos los inscritos reciben notificación y los cupos no son relevantes |
| RF-010 | El sistema debe requerir autenticación institucional (Google Workspace @javeriana.edu.co) para acceder a funcionalidades que no sean el catálogo público | Sistema | Usuarios con correo no institucional no pueden crear eventos ni inscribirse como organizadores |

#### SHOULD HAVE (Importantes)

| ID | Requerimiento | Actor | Criterio de Aceptación |
|---|---|---|---|
| RF-011 | El sistema debe permitir al Organizador configurar tipos de inscripción con precios diferenciados por categoría de usuario (estudiante, docente, externo) | Organizador | Cada categoría tiene su precio y el sistema aplica el precio correcto según el perfil del asistente |
| RF-012 | El sistema debe integrar pasarela de pago (sandbox) para eventos de pago | Asistente | El pago se procesa y la inscripción pasa de PENDING a CONFIRMED tras confirmación del webhook |
| RF-013 | El sistema debe generar y enviar certificados digitales PDF a los asistentes tras marcar asistencia | Sistema | El PDF contiene nombre del asistente, nombre del evento, fecha y firma digital; puede descargarse desde la app |
| RF-014 | El sistema debe permitir al Organizador crear agenda del evento con múltiples sesiones/tracks | Organizador | Cada sesión tiene: título, hora inicio/fin, ponente asignado, sala o enlace |
| RF-015 | El sistema debe permitir al Administrador aprobar o rechazar la publicación de eventos antes de que sean visibles | Administrador | Sin aprobación del Admin, un evento en DRAFT no puede ser publicado si el sistema tiene habilitada la revisión previa |
| RF-016 | El sistema debe mostrar un dashboard al Administrador con métricas globales: total de eventos por facultad, asistencia promedio, eventos por modalidad | Administrador | El dashboard muestra datos actualizados con no más de 5 minutos de latencia |
| RF-017 | El sistema debe permitir al Organizador enviar comunicaciones masivas (recordatorios) a los inscritos de su evento | Organizador | El mensaje se envía a todos los inscritos con estado CONFIRMED en menos de 5 minutos para eventos con hasta 1,000 inscritos |
| RF-018 | El sistema debe permitir registrar asistencia de cada inscrito (marcar como ATTENDED) | Organizador | Un inscrito marcado como ATTENDED puede descargar su certificado |

#### COULD HAVE (Deseables)

| ID | Requerimiento | Actor | Criterio de Aceptación |
|---|---|---|---|
| RF-019 | El sistema puede gestionar el flujo de ponentes: enviar invitación formal, confirmar/declinar participación, subir materiales | Ponente | El ponente recibe enlace de invitación, puede confirmar y subir archivo de presentación |
| RF-020 | El sistema puede implementar flujo de call for papers: asignar propuestas a revisores y recopilar evaluaciones con rúbrica | Revisor | Cada propuesta recibe mínimo 2 evaluaciones antes de ser aceptada o rechazada |
| RF-021 | El sistema puede mostrar recomendaciones de eventos basadas en los intereses del usuario (historial de inscripciones) | Asistente | Las recomendaciones son relevantes (misma categoría o tags similares a eventos anteriores) |
| RF-022 | El sistema puede permitir exportar la lista de inscritos en formato CSV/Excel | Organizador | El archivo descargado contiene: nombre, correo, estado de inscripción, asistencia |

#### WON'T HAVE (Fuera de alcance para esta entrega)

- Gestión de espacios físicos o reserva de salones
- Streaming de video en vivo (se integra con Zoom/Teams)
- Sistema de nómina para ponentes
- App móvil nativa adicional (la app Android IS el cliente)

---

## 3. REQUERIMIENTOS NO FUNCIONALES

### 3.1 Performance (Rendimiento)
| ID | Atributo | Métrica Objetiva | Escenario |
|---|---|---|---|
| RNF-001 | Tiempo de respuesta — catálogo | 95% de consultas < 300 ms con 1,000 eventos activos y 100 usuarios concurrentes | Usuario abre catálogo en hora pico |
| RNF-002 | Latencia de inscripción | Procesamiento de inscripción < 500 ms en condiciones normales | Inscripción a evento gratuito |
| RNF-003 | Generación de reportes | Reporte de 5,000 inscritos generado en < 30 segundos | Administrador genera reporte post-evento |
| RNF-004 | Búsqueda con filtros múltiples | Resultado con 3 filtros simultáneos < 400 ms | Usuario filtra por categoría + modalidad + fecha |

### 3.2 Escalabilidad
| ID | Atributo | Métrica Objetiva | Escenario |
|---|---|---|---|
| RNF-005 | Inscripciones concurrentes | Sistema soporta 5,000 intentos de inscripción en los primeros 5 minutos de apertura sin degradación > 20% | Apertura de inscripciones evento masivo |
| RNF-006 | Crecimiento institucional | Arquitectura soporta crecimiento de 100 a 500 eventos/semestre sin cambio de infraestructura | Crecimiento anual del 20-30% |
| RNF-007 | Almacenamiento de archivos | Sistema soporta hasta 10,000 PDFs (certificados, presentaciones) totalizando hasta 50 GB | Acumulación histórica de 5 semestres |

### 3.3 Disponibilidad
| ID | Atributo | Métrica Objetiva | Escenario |
|---|---|---|---|
| RNF-008 | Uptime | 99.5% de disponibilidad mensual (downtime máximo: 3.6 horas/mes) | Medido en ventana 24/7 |
| RNF-009 | Ventana de mantenimiento | Máximo 2 horas de downtime planificado fuera de horario académico (lunes-viernes 6am-10pm) | Despliegue de actualizaciones |
| RNF-010 | Recuperación ante fallos | RTO (Recovery Time Objective) < 30 minutos; RPO (Recovery Point Objective) < 1 hora | Fallo del servidor principal |

### 3.4 Seguridad
| ID | Atributo | Métrica Objetiva | Escenario |
|---|---|---|---|
| RNF-011 | Autenticación | OAuth2 con Google Workspace; tokens JWT con expiración de 1 hora | Inicio de sesión |
| RNF-012 | Autorización | RBAC (Role-Based Access Control) con roles: ADMIN, ORGANIZER, ATTENDEE, SPEAKER, REVIEWER | Acceso a endpoints protegidos |
| RNF-013 | Cumplimiento legal | 100% de datos personales almacenados cumpliendo Ley 1581 de 2012 (HABEAS DATA) | Auditoría de datos |
| RNF-014 | Protección de pagos | PCI-DSS nivel básico: nunca almacenar datos de tarjeta; usar tokenización del proveedor | Proceso de pago |
| RNF-015 | Prevención de fraude | Rate limiting: máximo 10 intentos de inscripción por IP/minuto | Inscripciones masivas automatizadas |

### 3.5 Modificabilidad
| ID | Atributo | Métrica Objetiva | Escenario |
|---|---|---|---|
| RNF-016 | Cambio de proveedor de pagos | Cambiar de proveedor de pagos en < 2 días de trabajo sin modificar lógica de negocio | Se descontinúa el proveedor actual |
| RNF-017 | Agregar tipo de evento | Nuevo tipo de evento (ej: hackathon) configurable sin despliegue de código | Admin agrega nueva categoría |
| RNF-018 | Internacionalización | Estructura de código preparada para i18n sin refactorización mayor | Se decide abrir eventos a comunidad externa en otro idioma |

### 3.6 Observabilidad
| ID | Atributo | Métrica Objetiva | Escenario |
|---|---|---|---|
| RNF-019 | Logging | Todos los errores 5xx logueados con stack trace, request ID y timestamp | Error en producción |
| RNF-020 | Métricas | Dashboard de latencia, throughput y error rate disponible en tiempo real | Monitoreo de evento masivo en curso |

---

## 4. CASOS DE USO PRINCIPALES

### UC-001: Inscripción a Evento (Flujo Principal)
- **Actor:** Asistente
- **Precondición:** Usuario autenticado; evento en estado PUBLISHED con cupos disponibles
- **Flujo principal:**
  1. Usuario abre catálogo y aplica filtros
  2. Selecciona evento de interés
  3. Visualiza detalles: fecha, modalidad, cupos disponibles, precio
  4. Pulsa "Inscribirse"
  5. Si el evento es gratuito → inscripción queda CONFIRMED
  6. Si es pago → redirige a pasarela de pago → webhook confirma → inscripción queda CONFIRMED
  7. Usuario recibe notificación de confirmación con datos del evento
- **Flujo alternativo A (sin cupos):** El sistema ofrece inscribirse a lista de espera (WAITLISTED)
- **Flujo alternativo B (pago fallido):** Inscripción queda en PENDING; usuario puede reintentar el pago

### UC-002: Creación y Publicación de Evento
- **Actor:** Organizador
- **Precondición:** Usuario autenticado con rol ORGANIZER
- **Flujo principal:**
  1. Organizador accede al formulario de creación
  2. Completa: título, descripción, fechas, modalidad, ubicación/enlace, capacidad, tipo de inscripción
  3. Guarda como DRAFT
  4. Revisa el evento en vista previa
  5. Publica el evento → estado PUBLISHED → visible en catálogo
- **Flujo alternativo:** Administrador tiene habilitada revisión previa → el evento queda PENDING_APPROVAL hasta que el Admin lo apruebe

### UC-003: Gestión de Concurrencia en Inscripciones
- **Actor:** Sistema
- **Precondición:** Evento con 1 cupo disponible; 2+ usuarios intentan inscribirse simultáneamente
- **Flujo:** El sistema usa bloqueo optimista/pesimista para garantizar que solo 1 usuario obtenga el cupo; el resto recibe mensaje de lista de espera

### UC-004: Generación Masiva de Certificados
- **Actor:** Organizador / Sistema
- **Precondición:** Evento completado; asistentes marcados con estado ATTENDED
- **Flujo:** Organizador ejecuta "Generar certificados" → el sistema procesa en background generando PDFs personalizados → notifica al Organizador cuando están listos → Asistentes pueden descargarlos desde la app

### UC-005: Envío Masivo de Recordatorio
- **Actor:** Organizador
- **Precondición:** Evento con inscritos confirmados; organizador autenticado
- **Flujo:** Organizador redacta mensaje → selecciona destinatarios (todos / solo confirmados) → el sistema encola el envío asíncrono vía servicio de correo → reporta cuántos mensajes se enviaron exitosamente

---

## 5. REGLAS DE NEGOCIO

| ID | Regla |
|---|---|
| RN-001 | Un usuario solo puede tener una inscripción activa por evento (no duplicados) |
| RN-002 | No se pueden publicar eventos con fecha de inicio en el pasado |
| RN-003 | Un evento PAID debe tener precio > 0; un evento FREE debe tener precio = null |
| RN-004 | Solo un ORGANIZER o ADMIN puede crear eventos |
| RN-005 | Los cupos disponibles nunca pueden ser negativos |
| RN-006 | Un evento COMPLETED no puede ser cancelado |
| RN-007 | La cancelación de inscripción solo es válida hasta 24 horas antes del evento (configurable por organizador) |
| RN-008 | Los certificados solo se generan para asistentes con estado ATTENDED |

---

## 6. MODELO DE DATOS CONCEPTUAL

```
USUARIO (id, email, nombre, rol, googleId, facultad, fotoUrl)
    |
    |-- crea --> EVENTO (id, título, descripción, modalidad, fechaInicio, fechaFin,
    |                   ubicación, enlaceVirtual, capacidad, cuposDisponibles,
    |                   tipoInscripción, precio, estado, organizadorId, categoría, tags)
    |
    |-- se inscribe --> INSCRIPCIÓN (id, eventoId, usuarioId, estado, fechaInscripción,
                                    estadoPago, fechaAsistencia)

EVENTO 1 -- N SESIÓN (id, eventoId, título, horaInicio, horaFin, ponente, sala/enlace)
EVENTO 1 -- N INSCRIPCIÓN
USUARIO 1 -- N INSCRIPCIÓN
```

---

## 7. MATRIZ DE TRAZABILIDAD (Stakeholder → Requisito)

| Stakeholder | RFs Relacionados | RNFs Relacionados |
|---|---|---|
| Organizador | RF-001, RF-002, RF-008, RF-009, RF-011, RF-014, RF-017, RF-018 | RNF-001, RNF-008, RNF-016 |
| Asistente | RF-003, RF-004, RF-005, RF-006, RF-007, RF-013 | RNF-001, RNF-002, RNF-005 |
| Ponente | RF-019 | RNF-011 |
| Revisor | RF-020 | RNF-011, RNF-012 |
| Administrador | RF-015, RF-016 | RNF-008, RNF-019, RNF-020 |
| Decanatura | RF-016 | RNF-003, RNF-020 |
