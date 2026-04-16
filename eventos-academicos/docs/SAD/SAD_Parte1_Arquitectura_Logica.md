# Software Architecture Document (SAD) — Parte 1
## Arquitectura Lógica (Sin Tecnologías Específicas)
### Plataforma de Gestión de Eventos Académicos
**Versión:** 1.0 | **Fecha:** Abril 2026 | **Estándar:** ISO/IEC/IEEE 42010

---

## 1. DRIVERS ARQUITECTÓNICOS

Los drivers son los RF y RNF con mayor impacto en las decisiones de arquitectura.

| ID Driver | Tipo | Descripción | Impacto Arquitectónico |
|---|---|---|---|
| DA-001 | RNF-005 | 5,000 inscripciones concurrentes en apertura de evento masivo | Requiere mecanismo de concurrencia y posible cola de eventos |
| DA-002 | RF-005 / RNF-001 | Consistencia en inscripciones: garantizar que los cupos nunca queden negativos | Manejo de transacciones y bloqueos en la capa de datos |
| DA-003 | RNF-011 / RF-010 | Autenticación institucional obligatoria (Google Workspace) | El módulo de auth debe ser pluggable para soportar múltiples proveedores |
| DA-004 | RNF-016 | Cambio de proveedor de pagos sin modificar lógica de negocio | Patrón Strategy en la capa de pagos |
| DA-005 | RF-017 / RNF-002 | Envío masivo de 10,000 correos sin saturar el servidor | Procesamiento asíncrono con cola de mensajes |
| DA-006 | RF-013 | Generación de 5,000 certificados PDF post-evento | Procesamiento batch en background |
| DA-007 | RNF-008 | 99.5% disponibilidad — el sistema no puede caer justo antes de un evento importante | Separación de responsabilidades; si el módulo de pagos falla, el catálogo sigue disponible |
| DA-008 | RNF-013 | Cumplimiento Ley 1581 — datos personales de usuarios universitarios | Diseño privacy-by-design; principio de mínimo privilegio en acceso a datos |

---

## 2. ESCENARIOS DE CALIDAD (Formato detallado)

### QS-001: Inscripción bajo alta concurrencia
| Campo | Descripción |
|---|---|
| **Fuente** | 5,000 usuarios simultáneos |
| **Estímulo** | Intentan inscribirse al último cupo disponible de un evento masivo |
| **Entorno** | Sistema en carga pico; apertura de inscripciones |
| **Artefacto** | Módulo de gestión de inscripciones |
| **Respuesta** | Exactamente 1 usuario obtiene el cupo; el resto queda en lista de espera |
| **Medida** | Cero cupos negativos en 1,000 pruebas de carga; tiempo de respuesta < 500ms en P95 |

### QS-002: Envío masivo de notificaciones
| Campo | Descripción |
|---|---|
| **Fuente** | Organizador |
| **Estímulo** | Envía recordatorio a 10,000 inscritos confirmados |
| **Entorno** | Operación normal; 3 días antes del evento |
| **Artefacto** | Módulo de notificaciones |
| **Respuesta** | Todos los correos se encolan y se procesan sin bloquear otras operaciones |
| **Medida** | El organizador recibe confirmación en < 2 segundos; todos los correos enviados en < 30 minutos |

### QS-003: Cambio de proveedor de pagos
| Campo | Descripción |
|---|---|
| **Fuente** | Equipo de desarrollo |
| **Estímulo** | Se debe migrar de PSE a otra pasarela de pago |
| **Entorno** | Sistema en producción |
| **Artefacto** | Módulo de pagos |
| **Respuesta** | Se implementa nuevo adaptador de pagos sin tocar la lógica de negocio de inscripciones |
| **Medida** | Cambio implementado en < 2 días de trabajo; 0 cambios en clases de dominio |

### QS-004: Disponibilidad ante fallo parcial
| Campo | Descripción |
|---|---|
| **Fuente** | Fallo del servicio de pagos externo |
| **Estímulo** | La pasarela de pagos no responde |
| **Entorno** | Sistema en producción; evento importante en curso |
| **Artefacto** | Módulo de catálogo e inscripciones gratuitas |
| **Respuesta** | El catálogo y las inscripciones gratuitas siguen funcionando; las de pago muestran mensaje de indisponibilidad temporal |
| **Medida** | Degradación aislada: 0% de impacto en funcionalidades no relacionadas con pagos |

---

## 3. ARCHITECTURE DECISION RECORDS (ADRs)

### ADR-001: Estilo Arquitectónico — Monolito Modular
**Estado:** Aprobado

**Contexto:** El equipo tiene 1 integrante, 16 semanas de desarrollo, presupuesto máximo $200 USD/mes. Se necesita un sistema que sea demostrable y a la vez bien estructurado.

**Decisión:** Monolito modular (también llamado "Modular Monolith"). Un único proceso deployable dividido en módulos internamente desacoplados (Eventos, Inscripciones, Notificaciones, Pagos, Certificados).

**Alternativas consideradas:**
- **Microservicios:** Rechazado. Complejidad operacional excesiva para un equipo de 1 persona. El overhead de service discovery, comunicación entre servicios y despliegue múltiple no se justifica en esta etapa.
- **Monolito tradicional (big ball of mud):** Rechazado. No cumple con RNF-016 (modificabilidad) ni con los criterios de la materia (aplicación de patrones).

**Consecuencias positivas:** Simplicidad de despliegue, facilidad de desarrollo, transacciones locales para RF-005.
**Consecuencias negativas:** Escalamiento debe ser horizontal (escalar toda la app, no módulos individuales).
**Migración futura:** Los módulos bien delimitados pueden extraerse como microservicios cuando el equipo crezca.

---

### ADR-002: Base de Datos — Relacional con Separación de Esquemas
**Estado:** Aprobado

**Contexto:** Los datos tienen relaciones claras (Usuario → Inscripción → Evento). Se requieren transacciones ACID para RF-005 (consistencia en cupos). El presupuesto es limitado.

**Decisión:** Una base de datos relacional única con esquemas lógicos separados por módulo (schema `events`, schema `users`, schema `registrations`, schema `notifications`).

**Alternativas consideradas:**
- **Base de datos NoSQL (MongoDB):** Rechazado. Las relaciones entre entidades son fuertemente relacionales y se requieren joins transaccionales para garantizar consistencia en cupos.
- **Bases de datos separadas por módulo:** Rechazado por complejidad. Requeriría transacciones distribuidas (Saga pattern) para RF-005, aumentando la complejidad innecesariamente.

**Consecuencias:** Transacciones ACID nativas para el control de cupos. Mayor acoplamiento de datos a largo plazo, pero manejable con separación de esquemas.

---

### ADR-003: Estrategia de Autenticación — OAuth2 con Proveedor Institucional
**Estado:** Aprobado

**Contexto:** RNF-011 exige autenticación institucional. La Javeriana usa Google Workspace. Se requiere que el sistema no gestione contraseñas propias.

**Decisión:** OAuth2 con Google como Identity Provider (IdP). El backend valida tokens JWT emitidos por Google. Se implementa una interfaz `AuthProvider` que puede implementarse con otros IdPs (Microsoft 365) sin cambiar la lógica de negocio.

**Patrón aplicado:** Strategy — `IAuthProvider` con implementaciones `GoogleAuthProvider` (actual) y `MicrosoftAuthProvider` (futura).

**Consecuencias:** El sistema no almacena contraseñas. Dependencia del servicio de Google (mitigado: si Google falla, el problema es institucional, no solo de esta app).

---

### ADR-004: Manejo de Concurrencia en Cupos — Bloqueo Optimista
**Estado:** Aprobado

**Contexto:** DA-001 y DA-002 exigen garantizar que los cupos nunca queden negativos bajo alta concurrencia.

**Decisión:** Bloqueo optimista con campo `version` en la entidad Evento. Si dos transacciones intentan actualizar el mismo evento, la segunda falla con `OptimisticLockException` y se reintenta automáticamente hasta 3 veces.

**Alternativas consideradas:**
- **Cola de inscripciones (Queue):** Más robusto pero requiere infraestructura adicional. Se reserva para cuando el volumen justifique la complejidad.
- **Bloqueo pesimista (SELECT FOR UPDATE):** Reduce throughput en alta concurrencia. Rechazado para el caso general; puede usarse como fallback.

**Consecuencias:** Mayor throughput que bloqueo pesimista. Posibles reintentos en picos extremos. Correcto para el volumen esperado (5,000 inscripciones/hora).

---

### ADR-005: Notificaciones — Procesamiento Asíncrono con Cola Interna
**Estado:** Aprobado

**Contexto:** RF-017 requiere envío masivo a 10,000 inscritos sin bloquear el servidor (DA-005).

**Decisión:** Las notificaciones se procesan de forma asíncrona. Cuando el organizador dispara el envío, la solicitud se encola internamente. Un worker procesa la cola en background con rate limiting para respetar los límites del proveedor de correo (ej: SendGrid: 100 emails/segundo).

**Patrón aplicado:** Observer — El módulo de Inscripciones publica eventos de dominio (`EventoPublicado`, `InscripcionConfirmada`). El módulo de Notificaciones se suscribe y reacciona.

**Consecuencias:** El organizador recibe respuesta inmediata. Los correos se envían eventualmente (eventual consistency en notificaciones, aceptable).

---

### ADR-006: Generación de Certificados — Batch Post-Evento
**Estado:** Aprobado

**Contexto:** RF-013 requiere generar hasta 5,000 certificados PDF tras finalizar un evento (DA-006).

**Decisión:** Generación batch en background disparada por el Organizador al marcar el evento como COMPLETED. Los PDFs se almacenan en object storage. El Asistente descarga su certificado desde un enlace único y temporal.

**Alternativas consideradas:**
- **Generación bajo demanda (on-the-fly):** Aceptable para pocos usuarios, pero 5,000 descargas simultáneas post-evento saturaría el servidor.

**Consecuencias:** El organizador espera algunos minutos para que todos los certificados estén listos. Los asistentes pueden descargar en cualquier momento posterior.

---

### ADR-007: Patrón de Pagos — Strategy con Adaptadores
**Estado:** Aprobado

**Contexto:** RNF-016 exige que el cambio de proveedor de pagos tome < 2 días sin modificar lógica de negocio (DA-004).

**Decisión:** Interfaz `IPaymentGateway` con métodos `initiate(amount, userId, eventId)` y `processWebhook(payload)`. Implementaciones: `StripeAdapter`, `PSEAdapter` (futuro). La lógica de inscripción solo conoce `IPaymentGateway`.

**Patrón aplicado:** Strategy — La lógica de negocio es independiente del proveedor de pagos concreto.

---

## 4. VISTAS ARQUITECTÓNICAS (C4 Model)

### 4.1 Vista de Contexto (Level 1)
```
                    +--------------------+
   [Organizador] -->|                    |<-- [Administrador]
   [Asistente]   -->| Plataforma Gestión |
   [Ponente]     -->|   Eventos Académicos|
   [Revisor]     -->|                    |
                    +--------------------+
                           |    |    |    |
                    +------+  +-+  +-+  +------+
                    | Google  |    |    | Prov. |
                    | Workspace|   |    | Correo|
                    | (Auth)  |    |    |(Email)|
                              |    |
                         +----+  +-+
                         | Pasarela| Zoom/Teams|
                         | de Pago |(Videoconf)|
```

### 4.2 Vista de Contenedores (Level 2)
```
+-------------------------------------------------------------+
|            Plataforma Gestión Eventos Académicos            |
|                                                             |
|  +------------------+        +---------------------------+ |
|  | App Android       |        |    Backend API REST       | |
|  | (Cliente Móvil)   | <----> |    (Monolito Modular)     | |
|  | Kotlin + MVVM     |  HTTP  |    Kotlin + Spring Boot   | |
|  +------------------+        +---------------------------+ |
|                                       |                     |
|                              +--------+--------+           |
|                              |                 |           |
|                    +---------+------+  +-------+--------+  |
|                    | Base de Datos  |  | Object Storage |  |
|                    | Relacional     |  | (Certificados, |  |
|                    | (PostgreSQL)   |  |  Presentaciones)|  |
|                    +----------------+  +----------------+  |
+-------------------------------------------------------------+
```

### 4.3 Vista de Componentes — Backend (Level 3)
```
+----------------------------------------------+
|              Backend API REST                |
|                                              |
|  +----------+  +------------+  +---------+  |
|  | Módulo   |  | Módulo     |  | Módulo  |  |
|  | Eventos  |  | Inscripciones| | Auth    |  |
|  +----+-----+  +------+-----+  +----+----+  |
|       |               |             |        |
|       |         +-----+-----+       |        |
|       |         | Módulo    |       |        |
|       +-------> | Notif.   |<------+        |
|                 | (Observer)|               |
|                 +-----+-----+               |
|                       |                     |
|            +----------+----------+          |
|            | Módulo Pagos        |          |
|            | <<IPaymentGateway>> |          |
|            | [Strategy Pattern]  |          |
|            +---------------------+          |
|                                              |
|            +-----------+                    |
|            | Módulo    |                    |
|            |Certificados|                   |
|            | [Batch]   |                    |
|            +-----------+                    |
+----------------------------------------------+
```

---

## 5. PATRONES ARQUITECTÓNICOS APLICADOS

| Patrón | Módulo | Justificación | Driver Resuelto |
|---|---|---|---|
| **Repository** | Todos los módulos | Desacoplamiento entre lógica de negocio y persistencia; facilita pruebas unitarias con mocks | RNF-018 (testeabilidad) |
| **Strategy** | Módulo de Pagos | Permite cambiar proveedor de pagos sin modificar lógica de negocio | DA-004, ADR-007 |
| **Observer** | Módulo de Notificaciones | Desacoplamiento entre generación de eventos de dominio y su efecto en notificaciones | DA-005, ADR-005 |
| **Service Layer** | Todos los módulos | Encapsula reglas de negocio; separa controladores HTTP de la lógica de dominio | DA-001, DA-002 |
| **DTO (Data Transfer Object)** | Capa Web | Desacopla el modelo de dominio de los contratos de la API; permite versionar la API independientemente | RNF-016 |
| **Optimistic Locking** | Módulo Inscripciones | Garantiza consistencia en cupos sin bloqueos pesimistas que degraden throughput | DA-001, DA-002, ADR-004 |
| **MVVM** | App Android | Separación de la UI de la lógica; testeable; alineado con las guías de Android | Buenas prácticas Android |

---

## 6. ANÁLISIS DE TRADE-OFFS

| Decisión | Atributo Priorizado | Atributo Sacrificado | Justificación |
|---|---|---|---|
| Monolito Modular vs. Microservicios | Simplicidad de desarrollo | Escalabilidad independiente por módulo | Equipo de 1 persona; 16 semanas. Los microservicios agregarían semanas de infraestructura. Migración posible en etapa 2. |
| BD Relacional vs. NoSQL | Consistencia (ACID) | Flexibilidad de esquema | RF-005 exige transacciones atómicas para cupos. ACID es no negociable aquí. |
| Bloqueo Optimista vs. Cola | Baja latencia en casos normales | Complejidad de manejo de reintentos | La cola es más robusta a escala extrema pero innecesariamente compleja para la fase actual. |
| Generación batch vs. on-demand (Certificados) | Throughput del servidor | Disponibilidad inmediata del certificado | 5,000 descargas simultáneas saturarían el servidor. El usuario puede esperar minutos, no segundos. |

---

## 7. MATRIZ DE TRAZABILIDAD (RNF → Driver → ADR → Patrón → Componente)

| RNF | Driver | ADR | Patrón | Componente |
|---|---|---|---|---|
| RNF-005 (Concurrencia) | DA-001 | ADR-004 | Optimistic Locking | RegistrationService |
| RNF-001 (Performance) | DA-001 | ADR-001 | Monolito Modular | EventController |
| RNF-016 (Modificabilidad Pagos) | DA-004 | ADR-007 | Strategy | IPaymentGateway |
| RNF-002 (Notificaciones async) | DA-005 | ADR-005 | Observer | NotificationModule |
| RNF-011 (Auth) | DA-003 | ADR-003 | Strategy | IAuthProvider |
| RNF-013 (Cumplimiento legal) | DA-008 | ADR-003 | Privacy-by-design | UserModule |
