# Documento de Traspaso del Proyecto (Handover)
**Fecha:** Abril 2026 | **Preparado para:** Desarrollador que continúa el proyecto

---

## 1. CONTEXTO GENERAL

Este repositorio contiene **dos proyectos independientes** en etapa de prototipo inicial:

| # | Proyecto | Tipo | Estado |
|---|---|---|---|
| 1 | Plataforma de Gestión de Eventos Académicos (Javeriana) | Proyecto de curso (16 semanas) | Prototipo funcional parcial |
| 2 | App Tamizaje de Disgrafía en Zonas Rurales | Proyecto de grado | Scaffold arquitectónico |

Ambos fueron iniciados desde cero. El backend del Proyecto 1 **corre y expone una API REST funcional**. Las apps Android tienen la estructura y navegación base, pero varias funcionalidades están simuladas o pendientes.

---

## 2. AMBIENTE DE DESARROLLO — SETUP INICIAL

### Programas necesarios

| Herramienta | Versión recomendada | Propósito | Descarga |
|---|---|---|---|
| JDK | 17 (LTS) | Compilar backend Kotlin | https://adoptium.net |
| Docker Desktop | Última | BD PostgreSQL local | https://docker.com |
| Android Studio | Iguana 2023.2.1+ | Proyectos Android | https://developer.android.com/studio |
| IntelliJ IDEA Community | Última | Backend (opcional) | https://jetbrains.com/idea |
| Postman | Última | Probar API REST | https://postman.com |
| Git | Cualquiera | Control de versiones | https://git-scm.com |

### Setup en un computador nuevo

```bash
# 1. Clonar el repo
git clone https://github.com/jhonyt37/proyectos_michael.git
cd proyectos_michael

# 2. Verificar Java 17
java -version  # debe mostrar 17+

# 3. Levantar la BD
cd eventos-academicos/backend
docker compose up -d

# 4. Correr el backend
./gradlew bootRun

# 5. Verificar API
curl http://localhost:8080/actuator/health
# → {"status":"UP"}

# 6. Abrir Android en Android Studio
# File → Open → seleccionar eventos-academicos/android/
```

---

## 3. CÓMO REVISAR CADA DOCUMENTO

### Proyecto 1 — Eventos Académicos

| Documento | Ubicación | Qué revisar | Herramienta |
|---|---|---|---|
| SRS | `eventos-academicos/docs/SRS/SRS.md` | Los RF deben ser **específicos y medibles**. Los RNF deben tener métricas concretas (ms, %, uptime). La matriz de trazabilidad debe conectar stakeholders con requerimientos. | Cualquier editor Markdown (VS Code, Typora, GitHub) |
| SAD Parte 1 | `eventos-academicos/docs/SAD/SAD_Parte1_Arquitectura_Logica.md` | Los ADRs deben tener: contexto, decisión, alternativas rechazadas y consecuencias. El C4 Model debe tener los 3 niveles. Los patrones deben estar vinculados a drivers. | Igual |
| Selección de Tecnologías | `eventos-academicos/docs/SAD/Seleccion_Tecnologias.md` | Cada tecnología debe tener justificación con comparación vs alternativas. El análisis de costos debe ser coherente con el presupuesto de $200 USD/mes. | Igual |
| ADRs individuales | `eventos-academicos/docs/ADRs/ADR-00X-*.md` | Cada ADR debe responder: ¿por qué esta decisión? ¿qué se descartó? ¿qué consecuencias tiene? | Igual |

**Cómo renderizar los Markdown localmente:**
- VS Code + extensión "Markdown Preview Enhanced"
- O simplemente abrirlos en GitHub → se renderizan automáticamente

### Proyecto 2 — Disgrafía

| Documento | Ubicación | Qué revisar |
|---|---|---|
| Arquitectura y Diseño | `disgrafía-app/docs/Arquitectura_y_Diseno.md` | El patrón Strategy para IA debe estar claro. La arquitectura offline-first debe estar justificada. El cumplimiento de Ley 1581 debe estar documentado con medidas concretas. |

---

## 4. CÓMO PROBAR CADA APLICACIÓN

### 4.1 Backend — Eventos Académicos (Spring Boot)

**Flujo de prueba manual completo:**

```bash
# PASO 1: Levantar servicios
cd eventos-academicos/backend
docker compose up -d
./gradlew bootRun

# PASO 2: Crear un organizador
curl -X POST http://localhost:8080/api/v1/users \
  -H "Content-Type: application/json" \
  -d '{"email":"org@javeriana.edu.co","name":"Organizador Test","role":"ORGANIZER"}'
# → Guardar el "id" devuelto como ORGANIZER_ID

# PASO 3: Crear un asistente
curl -X POST http://localhost:8080/api/v1/users \
  -H "Content-Type: application/json" \
  -d '{"email":"asistente@javeriana.edu.co","name":"Asistente Test","role":"ATTENDEE"}'
# → Guardar el "id" devuelto como ATTENDEE_ID

# PASO 4: Crear evento
curl -X POST http://localhost:8080/api/v1/events \
  -H "Content-Type: application/json" \
  -d '{
    "title":"Seminario de Patrones de Diseño",
    "description":"Charla sobre patrones arquitectónicos en sistemas modernos",
    "modality":"VIRTUAL",
    "startDateTime":"2026-06-15T14:00:00",
    "endDateTime":"2026-06-15T16:00:00",
    "virtualLink":"https://meet.google.com/test",
    "capacity":50,
    "registrationType":"FREE",
    "organizerId":"<ORGANIZER_ID>",
    "category":"Ingeniería de Software"
  }'
# → Guardar el "id" como EVENT_ID

# PASO 5: Publicar evento (solo se puede inscribir si está PUBLISHED)
curl -X POST http://localhost:8080/api/v1/events/<EVENT_ID>/publish

# PASO 6: Ver catálogo
curl http://localhost:8080/api/v1/events/published

# PASO 7: Inscribirse
curl -X POST http://localhost:8080/api/v1/registrations \
  -H "Content-Type: application/json" \
  -d '{"eventId":"<EVENT_ID>","userId":"<ATTENDEE_ID>"}'
# → status debe ser CONFIRMED (evento gratuito)

# PASO 8: Ver inscritos del evento
curl http://localhost:8080/api/v1/registrations/event/<EVENT_ID>

# PASO 9: Ver inscripciones del usuario
curl http://localhost:8080/api/v1/registrations/user/<ATTENDEE_ID>

# PASO 10: Cancelar inscripción
curl -X POST http://localhost:8080/api/v1/registrations/<REGISTRATION_ID>/cancel
```

**Prueba de concurrencia (Desafío 1 del enunciado):**
```bash
# Crear evento con 1 cupo
curl -X POST http://localhost:8080/api/v1/events \
  -H "Content-Type: application/json" \
  -d '{"title":"1 cupo","description":"test","modality":"PRESENCIAL",
       "startDateTime":"2026-07-01T10:00:00","endDateTime":"2026-07-01T11:00:00",
       "capacity":1,"registrationType":"FREE",
       "organizerId":"<ORGANIZER_ID>","category":"Test"}'

curl -X POST http://localhost:8080/api/v1/events/<ID>/publish

# Lanzar 5 inscripciones simultáneas (abrir 5 terminales):
# Solo 1 debe quedar CONFIRMED; el resto WAITLISTED
for i in {1..5}; do
  curl -s -X POST http://localhost:8080/api/v1/registrations \
    -H "Content-Type: application/json" \
    -d "{\"eventId\":\"<ID>\",\"userId\":\"user-00$i\"}" &
done
wait
```

**Verificar en la BD (pgAdmin):**
```sql
SELECT id, title, status, available_spots FROM events ORDER BY created_at DESC;
SELECT r.id, r.status, r.registered_at FROM registrations r WHERE r.event_id = '<ID>';
```

---

### 4.2 App Android — Eventos Académicos

**Configuración inicial:**
1. Abrir Android Studio → `File → Open` → `eventos-academicos/android/`
2. Esperar Gradle sync
3. Si usas emulador: `Tools → Device Manager → Create Virtual Device` → Pixel 6 + API 33
4. Si usas celular físico:
   - Habilitar "Opciones de desarrollador" en el celular
   - Habilitar "Depuración USB"
   - Cambiar en `app/build.gradle.kts`:
     ```kotlin
     buildConfigField("String", "BASE_URL", "\"http://192.168.X.X:8080/api/v1/\"")
     // Reemplazar con tu IP local (ver con: ipconfig / ifconfig)
     ```

**Flujo de prueba en la app:**
1. Correr la app (▶)
2. La pantalla inicial muestra el **catálogo de eventos**
3. Deslizar hacia abajo → refrescar lista (debe mostrar eventos publicados del backend)
4. Usar los chips de filtro: "Todos / Presencial / Virtual / Híbrido"
5. Tocar un evento → ver detalle con descripción, fecha, cupos, precio
6. Pulsar **"Inscribirse gratis"** → toast de confirmación

**Qué verificar en Logcat (Android Studio → Logcat):**
- Peticiones HTTP a `10.0.2.2:8080` → deben mostrar código `200`
- Si ves `Connection refused`: el backend no está corriendo

---

### 4.3 App Android — Disgrafía

**Flujo de prueba:**
1. Abrir Android Studio → `File → Open` → `disgrafía-app/android/`
2. Correr en emulador
3. Pantalla 1 — **Consentimiento informado:**
   - Verificar que el botón "Continuar" está **deshabilitado** sin marcar el checkbox
   - Marcar checkbox → botón se habilita
   - Pulsar "Continuar"
4. Pantalla 2 — **Datos del estudiante:**
   - Completar todos los campos (nombre, apellido, edad, grado, colegio)
   - Dejar un campo vacío → debe mostrar mensaje de error
   - Completar todo → pulsar "Iniciar Protocolo de Pruebas"
5. Pantalla 3 — **Protocolo de pruebas:**
   - Navegar las 6 pruebas en orden (Nombre → Sílabas → Palabras → Pseudopalabras → Oraciones → Copia)
   - Prueba de Copia: el cronómetro debe correr 2 minutos antes de habilitar "Capturar foto"
   - Resto de pruebas: "Capturar foto" disponible inmediatamente
   - Pulsar "Capturar foto" → toast "Foto capturada (simulado)"
   - Pulsar "Siguiente prueba" → avanzar al siguiente test

---

## 5. CÓMO REVISAR Y ENTENDER EL CÓDIGO

### Estructura general

```
eventos-academicos/backend/src/main/kotlin/co/javeriana/eventos/
├── domain/model/           ← Empieza aquí: clases puras sin dependencias de Spring
│   ├── Event.kt            ← Modelo de dominio + enums (EventModality, EventStatus...)
│   ├── Registration.kt     ← Modelo de inscripción + estados
│   └── User.kt             ← Modelo de usuario + roles
│
├── application/            ← Reglas de negocio (servicios)
│   ├── EventService.kt     ← Lógica de eventos (crear, publicar, cancelar)
│   ├── RegistrationService.kt ← Lógica de inscripciones (incluyendo control de cupos)
│   └── UserService.kt      ← Lógica de usuarios
│
└── infrastructure/
    ├── persistence/        ← JPA (cómo se guardan los datos)
    │   ├── EventJpaEntity.kt      ← Tabla "events" + campo @Version (bloqueo optimista)
    │   ├── RegistrationJpaEntity.kt
    │   ├── UserJpaEntity.kt
    │   └── SpringData*Repository.kt ← Interfaces de Spring Data JPA
    └── web/                ← API REST (cómo se expone al exterior)
        ├── EventController.kt     ← Endpoints /api/v1/events
        ├── RegistrationController.kt ← Endpoints /api/v1/registrations
        ├── UserController.kt      ← Endpoints /api/v1/users
        └── SecurityConfig.kt      ← Configuración de seguridad (actualmente abierta)
```

**Regla de oro para entender la arquitectura:** La dependencia va de afuera hacia adentro:
```
web/ → application/ → domain/
persistence/ → domain/
```
El dominio nunca importa clases de Spring. Los controladores nunca importan JPA.

### Código Android — Eventos

```
android/app/src/main/java/co/javeriana/eventos/
├── data/
│   ├── api/EventosApiService.kt    ← Define los endpoints que llama la app (Retrofit)
│   ├── api/RetrofitClient.kt       ← Configuración HTTP (URL base, logging, timeouts)
│   ├── model/Event.kt              ← Modelos de datos para JSON
│   └── repository/EventRepository.kt ← Intermediario entre ViewModel y API
├── ui/
│   ├── catalog/
│   │   ├── CatalogFragment.kt      ← Pantalla principal (lista de eventos)
│   │   ├── CatalogViewModel.kt     ← Lógica de la pantalla (llama al repository)
│   │   └── EventAdapter.kt         ← Adaptador del RecyclerView
│   └── detail/
│       ├── EventDetailFragment.kt  ← Pantalla de detalle + inscripción
│       └── EventDetailViewModel.kt ← Lógica del detalle
```

### Código Android — Disgrafía

```
disgrafía-app/android/app/src/main/java/co/javeriana/disgrafia/
├── domain/model/
│   ├── Student.kt          ← Modelo del estudiante (datos demográficos + consentimiento)
│   └── TestSession.kt      ← Sesión de prueba + 6 tipos de test (enum TestType)
├── data/local/
│   ├── AppDatabase.kt      ← Base de datos Room cifrada con SQLCipher
│   ├── dao/StudentDao.kt   ← Operaciones CRUD para estudiantes
│   └── entity/StudentEntity.kt ← Entidad Room (tabla SQLite)
└── ui/
    ├── consent/ConsentFragment.kt  ← Pantalla de consentimiento (legal)
    ├── student/StudentFormFragment.kt ← Formulario de datos del niño
    └── test/TestProtocolFragment.kt   ← Protocolo de 6 pruebas + cronómetro
```

---

## 6. CÓMO HACER CAMBIOS

### Agregar un nuevo endpoint al backend

1. Si el cambio es de lógica de negocio → modificar o crear en `application/`
2. Si el cambio es de persistencia → modificar `infrastructure/persistence/`
3. Si el cambio es de API → modificar o crear en `infrastructure/web/`
4. Regla: nunca saltar capas (ej: nunca poner lógica de negocio en un Controller)

**Ejemplo: agregar endpoint "marcar evento como completado":**
```kotlin
// 1. En EventService.kt:
fun complete(id: UUID): Event? {
    val entity = eventRepository.findById(id).orElse(null) ?: return null
    entity.status = EventStatus.COMPLETED
    return eventRepository.save(entity).toDomain()
}

// 2. En EventController.kt:
@PostMapping("/{id}/complete")
fun complete(@PathVariable id: UUID): ResponseEntity<EventResponse> {
    val event = eventService.complete(id) ?: return ResponseEntity.notFound().build()
    return ResponseEntity.ok(EventResponse.from(event))
}
```

### Agregar una nueva pantalla en Android

1. Crear `Fragment` en la carpeta `ui/nueva_pantalla/`
2. Crear `ViewModel` en la misma carpeta
3. Crear layout XML en `res/layout/`
4. Registrar el fragment en `res/navigation/nav_graph.xml`
5. Agregar navegación con `findNavController().navigate(R.id.action_origen_a_destino)`

### Correr en modo debug para ver logs

**Backend:** los logs aparecen en la terminal donde corre `./gradlew bootRun`
```bash
# Ver solo logs de la app (filtrar el ruido de Spring):
./gradlew bootRun 2>&1 | grep "co.javeriana"
```

**Android:** en Android Studio → panel **Logcat** (abajo) → filtrar por `co.javeriana`

---

## 7. QUÉ ESTÁ IMPLEMENTADO VS QUÉ PIDE EL ENUNCIADO

### Proyecto 1 — Eventos Académicos

#### ✅ Implementado y funcional

| Funcionalidad | Dónde está |
|---|---|
| CRUD de eventos (crear, publicar, cancelar) | `EventController` + `EventService` |
| Control de cupos con bloqueo optimista | `EventJpaEntity` (@Version) + `RegistrationService` |
| Inscripción a eventos (gratis / pago pendiente) | `RegistrationController` + `RegistrationService` |
| Lista de inscritos por evento | `GET /api/v1/registrations/event/{id}` |
| Inscripciones por usuario | `GET /api/v1/registrations/user/{id}` |
| Cancelar inscripción | `POST /api/v1/registrations/{id}/cancel` |
| Marcar asistencia | `POST /api/v1/registrations/{id}/attend` |
| CRUD de usuarios | `UserController` + `UserService` |
| Filtros de catálogo (modalidad, categoría) | `GET /api/v1/events/published?modality=VIRTUAL` |
| App Android: catálogo + filtros | `CatalogFragment` + `CatalogViewModel` |
| App Android: detalle de evento | `EventDetailFragment` |
| App Android: inscripción (userId hardcodeado) | `EventDetailFragment.currentUserId` |
| Base de datos PostgreSQL con Docker | `docker-compose.yml` |
| Arquitectura hexagonal (dominio/app/infra) | Toda la estructura de paquetes |
| Documentación: SRS, SAD, ADRs | `eventos-academicos/docs/` |

#### ❌ Pendiente (pedido por el enunciado, no implementado)

| Funcionalidad | Prioridad | Notas |
|---|---|---|
| **Autenticación Google OAuth2** | 🔴 Alta | `SecurityConfig.kt` tiene todo comentado; falta configurar Google en Cloud Console y obtener `client-id` |
| **Login en la app Android** | 🔴 Alta | `currentUserId` es hardcodeado; se necesita Google Sign-In SDK |
| **Pasarela de pagos** | 🔴 Alta | El `paymentStatus` existe en el modelo; falta implementar `IPaymentGateway` (patrón Strategy ya documentado en ADR-007) |
| **Notificaciones por correo** | 🟡 Media | `application.yml` tiene config de mail; falta implementar el Observer + integrar SendGrid |
| **Generación de certificados PDF** | 🟡 Media | No existe ningún código; usar iText o Flying Saucer |
| **Agenda del evento (sesiones/tracks)** | 🟡 Media | No hay modelo Session; agregar entidad + endpoints |
| **Dashboard administrador** | 🟡 Media | No hay consultas agregadas; agregar endpoints de métricas |
| **Swagger / OpenAPI** | 🟡 Media | Agregar dependencia `springdoc-openapi` al `build.gradle.kts` |
| **Pruebas unitarias** | 🟡 Media | No hay ningún test; usar JUnit 5 + Mockk (Kotlin) |
| **Pruebas de integración** | 🟡 Media | Usar `@SpringBootTest` + Testcontainers para PostgreSQL |
| **Dockerfile del backend** | 🟡 Media | Necesario para despliegue en cloud |
| **Paginación de eventos** | 🟢 Baja | Cambiar `List<Event>` por `Page<Event>` en Spring Data |
| **Búsqueda por texto** | 🟢 Baja | Agregar `LIKE` query o integrar Elasticsearch |
| **Flujo de ponentes** | 🟢 Baja | Invitación, confirmación, subida de materiales |
| **Flujo de revisores (call for papers)** | 🟢 Baja | Asignación de propuestas, rúbrica, feedback |
| **Aprobación de eventos por admin** | 🟢 Baja | Estado `PENDING_APPROVAL` ya definido en el SRS |
| **Pantalla "Mis inscripciones"** | 🟢 Baja | Vista Android que llama a `/registrations/user/{id}` |
| **Pantalla "Crear evento"** | 🟢 Baja | Formulario Android que llama a `POST /events` |
| **Prueba de carga (k6/JMeter)** | 🟢 Baja | Requerida para Entrega 3 (validar RNF-005) |

---

### Proyecto 2 — Disgrafía

#### ✅ Implementado y funcional

| Funcionalidad | Dónde está |
|---|---|
| Pantalla de consentimiento informado (Ley 1581) | `ConsentFragment` + `fragment_consent.xml` |
| Formulario de datos del estudiante | `StudentFormFragment` |
| Protocolo de 6 pruebas ENI-2 con cronómetro | `TestProtocolFragment` + `TestType` enum |
| Modelos de dominio: Student, TestSession, TestItem | `domain/model/` |
| BD Room cifrada con SQLCipher | `AppDatabase.kt` |
| DAO para estudiantes | `StudentDao.kt` |
| Navegación entre pantallas | `nav_graph.xml` |
| Arquitectura Clean + MVVM | Estructura de paquetes |
| Documentación: arquitectura + decisiones | `docs/Arquitectura_y_Diseno.md` |

#### ❌ Pendiente

| Funcionalidad | Prioridad | Notas |
|---|---|---|
| **Captura real de fotos (CameraX)** | 🔴 Alta | Actualmente es un Toast simulado; implementar `CameraX` en `TestProtocolFragment` |
| **Guardar datos en Room** | 🔴 Alta | Los ViewModels no están conectados a los DAOs; falta `TestSessionDao`, `TestItemDao` |
| **Módulo Hilt para AppDatabase** | 🔴 Alta | El `@HiltAndroidApp` existe pero falta el `@Module` de Hilt para proveer `AppDatabase` y DAOs |
| **IAnalyzerService (patrón Strategy)** | 🔴 Alta | La interfaz y las implementaciones no existen en código aún (solo documentadas) |
| **Compresión de imágenes (WebP)** | 🟡 Media | Usar `Bitmap.compress(Bitmap.CompressFormat.WEBP_LOSSY, 85, outputStream)` |
| **WorkManager para sincronización** | 🟡 Media | Crear `SyncWorker` que envía fotos cuando detecta red WiFi |
| **Pantalla de resultados** | 🟡 Media | Mostrar "Señales de alerta" o "Dentro del rango esperado" |
| **Pantalla de estado de sincronización** | 🟡 Media | Mostrar qué sesiones están pendientes de subir |
| **Anonimización para la IA** | 🟡 Media | Reemplazar ID del estudiante por hash antes de enviar al modelo |
| **RemoteAnalyzerService** | 🟡 Media | Cliente Retrofit que envía fotos al servidor Streamlit via multipart |
| **Pantalla Home (lista de estudiantes)** | 🟢 Baja | RecyclerView con estudiantes evaluados y estado de sync |
| **Tests** | 🟢 Baja | Pruebas unitarias de dominio (sin Android) |

---

## 8. DOCUMENTOS PENDIENTES (para las entregas del curso)

El proyecto de Eventos Académicos tiene 3 entregas formales:

| Entrega | Semana | Peso | Estado | Qué falta |
|---|---|---|---|---|
| **Entrega 1:** SRS + SAD Parte 1 | 8 | 20% | ✅ Documentos base creados | Revisar métricas de RNF, pulir formato IEEE/ISO, agregar diagrama entidad-relación |
| **Entrega 2:** SAD Completo + Prototipo | 12 | 25% | 🟡 Parcial | Agregar: vista de despliegue C4, diagramas de secuencia (2-3 flujos críticos), análisis de costos, POCs documentados |
| **Entrega 3:** Sistema Funcional + Artículo | 16 | 35% | ❌ Pendiente | Completar funcionalidades core, pruebas de carga, Dockerfile, artículo académico IEEE/ACM |

### Documentos faltantes específicos

- [ ] **Diagramas de secuencia** (2-3 flujos críticos con tecnologías): inscripción concurrente, pago, envío masivo de correos
- [ ] **Vista de despliegue C4** con infraestructura específica (Docker, cloud)
- [ ] **Modelo físico de datos** (tablas SQL con tipos reales)
- [ ] **Artículo académico** (8-12 páginas, formato IEEE o ACM)
- [ ] **Guía de configuración** (variables de entorno, secretos, etc.)
- [ ] **Manual de usuario básico** (capturas de pantalla del flujo)

---

## 9. RECOMENDACIONES DE PRÓXIMOS PASOS

### Semana inmediata — Para que el prototipo sea demostrable

1. **Implementar autenticación Google en Android:**
   ```kotlin
   // En app/build.gradle.kts ya está la dependencia:
   // com.google.android.gms:play-services-auth:21.0.0
   // Solo falta el flujo de login y pasar el token al backend
   ```

2. **Conectar Room en disgrafía:**
   - Crear `@HiltAndroidApp` module para `AppDatabase`
   - Conectar `StudentFormFragment` → `StudentViewModel` → `StudentRepository` → `StudentDao`
   - Guardar el `TestSession` en la BD local al completar el protocolo

3. **Implementar captura real de fotos en disgrafía:**
   - `CameraX` ya está en las dependencias del `build.gradle.kts`
   - Reemplazar el Toast en `TestProtocolFragment` por un Intent a un Fragment de cámara

4. **Agregar Swagger al backend:**
   ```kotlin
   // En build.gradle.kts agregar:
   implementation("org.springdoc:springdoc-openapi-starter-webmvc-ui:2.3.0")
   // Luego abrir: http://localhost:8080/swagger-ui.html
   ```

### Semana 2 — Para completar el prototipo de Entrega 2

5. **Pantallas Android faltantes (eventos):**
   - `CreateEventFragment` → formulario de creación (ya existe el endpoint en el backend)
   - `MyRegistrationsFragment` → lista de inscripciones del usuario

6. **Notificaciones básicas:**
   - Agregar `spring-boot-starter-mail` al backend (ya está en el `build.gradle.kts`)
   - Crear `NotificationService` que envíe correo con `JavaMailSender` al confirmar inscripción

7. **Agregar al menos 1 test unitario al backend:**
   ```kotlin
   // Ejemplo para RegistrationService:
   @Test fun `should not allow duplicate registration`() { ... }
   @Test fun `should decrement available spots on registration`() { ... }
   ```

### Largo plazo — Para Entrega 3 (semana 16)

8. **Dockerfile para el backend:**
   ```dockerfile
   FROM eclipse-temurin:17-jre-alpine
   COPY build/libs/*.jar app.jar
   ENTRYPOINT ["java", "-jar", "/app.jar"]
   ```

9. **Prueba de carga con k6** (validar RNF-005 — 5,000 inscripciones concurrentes):
   ```javascript
   // script.js
   import http from 'k6/http';
   export default function() {
     http.post('http://localhost:8080/api/v1/registrations',
       JSON.stringify({eventId: 'X', userId: 'user-' + __VU}),
       {headers: {'Content-Type': 'application/json'}});
   }
   // Correr: k6 run --vus 5000 --duration 10s script.js
   ```

10. **Artículo académico (Entrega 3):**
    - Estructura sugerida en el SRS/SAD está documentada
    - Referencia sistemas similares: Eventbrite, Hopin (comparar arquitecturas)
    - Incluir métricas reales de las pruebas de carga

---

## 10. CONTACTO Y CONTEXTO DEL REPOSITORIO

- **Repositorio:** https://github.com/jhonyt37/proyectos_michael
- **Proyecto de curso:** Pontificia Universidad Javeriana — Diseño de Software Basado en Patrones
- **Profesor:** luis.barreto@javeriana.edu.co
- **Proyecto de grado:** App Disgrafía — desarrollador de frontend Android

**Para preguntas sobre la arquitectura** → leer primero los ADRs en `eventos-academicos/docs/ADRs/` antes de hacer cambios estructurales.

**Para preguntas sobre requerimientos** → el SRS en `eventos-academicos/docs/SRS/SRS.md` es la fuente de verdad.
