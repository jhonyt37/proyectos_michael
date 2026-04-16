# Selección de Tecnologías — Stack Tecnológico Completo
## Plataforma de Gestión de Eventos Académicos
**Versión:** 1.0 | **Fecha:** Abril 2026 | **Entrega:** SAD Parte 2

---

## 1. RESUMEN DEL STACK

| Capa | Tecnología Elegida | Alternativas Evaluadas |
|---|---|---|
| Backend — Lenguaje | **Kotlin 1.9** | Java 21, Python, Node.js |
| Backend — Framework | **Spring Boot 3.2** | Quarkus, Ktor, Django, Express.js |
| Frontend | **Android (Kotlin)** | React Native, Flutter, Web (React) |
| Base de Datos | **PostgreSQL 16** | MySQL, MongoDB, H2 |
| Autenticación | **OAuth2 + Google Workspace** | Keycloak, Auth0, JWT propio |
| Proveedor Email | **SendGrid (sandbox)** | Mailchimp, SES, JavaMailSender |
| Contenedorización | **Docker + Docker Compose** | Kubernetes (k8s) |
| CI/CD | **GitHub Actions** | GitLab CI, Jenkins |
| Monitoreo | **Spring Actuator + Logs** | Prometheus + Grafana (fase 2) |

---

## 2. JUSTIFICACIÓN DETALLADA

### 2.1 Backend: Kotlin + Spring Boot

**Por qué Kotlin sobre Java:**
- Kotlin es 100% interoperable con Java y corre en la JVM — cumple la restricción del profesor (lenguaje JVM)
- Null-safety nativa reduce errores NullPointerException en runtime
- Data classes reducen boilerplate (comparado con Java POJOs + Lombok)
- Coroutines permiten programación asíncrona sin callbacks complicados
- Es el lenguaje oficial de Android → mismo lenguaje en frontend y backend (reutilización de conocimiento del equipo)

**Por qué Spring Boot sobre alternativas:**
- Ecosistema maduro: Spring Data JPA (acceso a BD), Spring Security (OAuth2), Spring Web (REST)
- Auto-configuración reduce tiempo de setup
- Amplia documentación y comunidad
- Compatible con la arquitectura hexagonal propuesta en el SAD

**Por qué NO Django (Python):** El equipo tiene mayor experiencia en JVM. La interoperabilidad Kotlin-Android es un diferenciador.
**Por qué NO Ktor:** Ecosistema más pequeño; menor soporte para Spring Data JPA que se usa extensivamente.

### 2.2 Frontend: Android (Kotlin) con MVVM

**Por qué Android nativo:**
- El cliente móvil es el primer canal de acceso (60% desktop, 35% móvil según supuestos del proyecto)
- Kotlin + Android Studio es el entorno más maduro para apps Android
- MVVM es el patrón oficial recomendado por Google (Android Architecture Components)
- Permite integraciones nativas como Google Sign-In y CameraX (útil para otros módulos futuros)

**Por qué NO React Native:**
- Rendimiento ligeramente inferior en operaciones nativas
- Bridge JavaScript-Native agrega latencia
- La homogeneidad Kotlin-Kotlin (backend + Android) reduce la curva de aprendizaje

**Por qué NO Flutter:**
- Dart es un lenguaje adicional que el equipo no domina
- El ecosistema de Flutter para integraciones institucionales (Google Workspace) es menos maduro

**Arquitectura Android elegida: MVVM + Repository Pattern**
```
UI (Fragment/Activity)
    ↓ observe LiveData
ViewModel
    ↓ calls
Repository (interfaz)
    ↓ calls
API (Retrofit) / Local Cache (Room)
```

### 2.3 Base de Datos: PostgreSQL 16

**Justificación:**
- ACID compliance: crítico para RF-005 (consistencia en cupos concurrentes)
- Bloqueo optimista nativo con campo `version` (Hibernate/JPA lo maneja automáticamente)
- JSON nativo (JSONB) permite almacenar campos flexibles como tags de eventos sin esquema adicional
- Open source: sin costo de licencia (ajuste al presupuesto de $200 USD/mes)
- Rendimiento probado: soporta miles de transacciones por segundo con configuración adecuada

**Por qué NO MySQL:** PostgreSQL tiene mejor soporte para bloqueo optimista y tipos avanzados (JSONB, UUID nativo).
**Por qué NO MongoDB:** Los datos son fuertemente relacionales (Usuario → Inscripción → Evento). Las transacciones ACID son esenciales para RF-005.

### 2.4 Autenticación: OAuth2 con Google Workspace

**Justificación:**
- La Javeriana usa Google Workspace (@javeriana.edu.co) — integración directa sin costo adicional
- Spring Security OAuth2 Resource Server maneja la validación de tokens JWT automáticamente
- El sistema nunca almacena contraseñas — reducción de superficie de ataque (RNF-014)
- Implementación del patrón Strategy: `IAuthProvider` permite agregar Microsoft 365 en el futuro sin cambiar lógica de negocio (ADR-003)

**Flujo de autenticación:**
```
Android App → Google Sign-In → ID Token (JWT)
     → Backend valida token con Google JWKS
     → Backend emite token de sesión propio
     → Android usa token de sesión en headers
```

### 2.5 Docker + Docker Compose (Contenedorización)

**Justificación:**
- Reproducibilidad: el ambiente de desarrollo es idéntico al de producción
- `docker-compose.yml` levanta PostgreSQL + la app con un solo comando
- El profesor sugiere Docker como herramienta de despliegue
- Facilita el despliegue en cualquier cloud (AWS, Azure, GCP) sin cambiar la app

**Configuración incluida:**
- `docker-compose.yml`: PostgreSQL + pgAdmin (interfaz visual de BD)
- El backend se puede dockerizar con un `Dockerfile` simple

### 2.6 SendGrid (Proveedor de Email)

**Justificación:**
- Plan gratuito: 100 emails/día (suficiente para desarrollo y demos)
- API REST simple con SDK Java/Kotlin
- Rate limiting configurable (respeta RNF-002)
- Webhooks para confirmar entregas

### 2.7 GitHub Actions (CI/CD)

**Justificación:**
- Integrado con GitHub (control de versiones recomendado por el profesor)
- Gratuito para repositorios académicos
- Pipeline básico: build → test → docker build

---

## 3. ADRs TECNOLÓGICOS

### ADR-008: Selección de Framework Backend — Spring Boot
**Estado:** Aprobado
**Contexto:** Necesitamos un framework backend en lenguaje JVM que soporte REST, JPA, OAuth2 y sea conocido por el equipo.
**Decisión:** Spring Boot 3.2 con Kotlin.
**Alternativas rechazadas:** Quarkus (curva de aprendizaje mayor), Ktor (ecosistema más pequeño para JPA/Security).

### ADR-009: Selección de Frontend — Android Nativo
**Estado:** Aprobado
**Contexto:** Se requiere una app que demuestre el flujo completo de inscripción en dispositivo móvil.
**Decisión:** Android nativo con Kotlin y MVVM.
**Alternativas rechazadas:** React Native (bridge overhead), Flutter (Dart adicional).

### ADR-010: Base de Datos — PostgreSQL
**Estado:** Aprobado
**Contexto:** Se requiere ACID para consistencia de cupos (RF-005) y open source por presupuesto.
**Decisión:** PostgreSQL 16.
**Alternativas rechazadas:** MySQL (menor soporte JSONB/UUID), MongoDB (no ACID para transacciones complejas).

---

## 4. ANÁLISIS DE COSTOS (Estimado Mensual — Ambiente Productivo)

| Servicio | Proveedor | Costo Estimado USD/mes |
|---|---|---|
| Servidor App (2 vCPU, 4GB RAM) | AWS EC2 t3.medium | ~$35 |
| Base de Datos PostgreSQL | AWS RDS db.t3.micro | ~$25 |
| Object Storage (certificados) | AWS S3 (50GB) | ~$1.2 |
| Email (hasta 40,000 emails) | SendGrid Essentials | ~$20 |
| Load Balancer | AWS ALB | ~$20 |
| **Total estimado** | | **~$101 USD/mes** |

*Dentro del límite de $200 USD/mes establecido por el proyecto.*

---

## 5. HERRAMIENTAS DE DESARROLLO

| Propósito | Herramienta |
|---|---|
| IDE Backend | IntelliJ IDEA Community |
| IDE Android | Android Studio Iguana |
| Diagramas | Draw.io / PlantUML |
| Gestión de tareas | GitHub Projects |
| Pruebas de carga | k6 (open source) |
| Pruebas de API | Postman / Bruno |
| Documentación API | Swagger/OpenAPI (SpringDoc) |
