# Proyectos Académicos — Michael
> Repositorio con dos proyectos de software académico desarrollados con asistencia de IA.

---

## Proyectos en este repositorio

| Proyecto | Descripción | Stack |
|---|---|---|
| [`eventos-academicos/`](#1-plataforma-de-gestión-de-eventos-académicos) | Plataforma institucional para gestionar eventos en la Javeriana | Spring Boot (Kotlin) + Android |
| [`disgrafía-app/`](#2-app-de-tamizaje-de-disgrafía) | App móvil para detección temprana de disgrafía en zonas rurales | Android (Kotlin) offline-first |

---

## Requisitos previos (instalar antes de todo)

| Herramienta | Para qué | Descarga |
|---|---|---|
| **JDK 17+** | Compilar y correr el backend | https://adoptium.net |
| **Docker Desktop** | Levantar la base de datos PostgreSQL | https://docker.com/products/docker-desktop |
| **Android Studio Iguana+** | Abrir y correr las apps Android | https://developer.android.com/studio |
| **IntelliJ IDEA Community** | Editar el backend (opcional, también sirve Android Studio) | https://jetbrains.com/idea |
| **Postman o Bruno** | Probar la API REST del backend | https://postman.com |
| **Git** | Control de versiones | https://git-scm.com |

Verificar instalaciones:
```bash
java -version       # debe mostrar 17+
docker --version
docker compose version
```

---

## 1. Plataforma de Gestión de Eventos Académicos

### Estructura
```
eventos-academicos/
├── docs/
│   ├── SRS/SRS.md                          # Requerimientos del sistema
│   ├── SAD/SAD_Parte1_Arquitectura_Logica.md   # Arquitectura + ADRs + C4 Model
│   ├── SAD/Seleccion_Tecnologias.md        # Justificación del stack tecnológico
│   └── ADRs/                               # 5 decisiones arquitectónicas detalladas
├── backend/                                # API REST Spring Boot + Kotlin
└── android/                                # App Android cliente
```

### Leer la documentación (orden recomendado)
1. `docs/SRS/SRS.md` — entiende qué debe hacer el sistema (requerimientos)
2. `docs/SAD/SAD_Parte1_Arquitectura_Logica.md` — entiende cómo está diseñado (arquitectura)
3. `docs/SAD/Seleccion_Tecnologias.md` — entiende por qué se eligió cada tecnología
4. `docs/ADRs/` — lee cada ADR para entender las decisiones críticas puntuales

### Correr el Backend

```bash
cd eventos-academicos/backend

# 1. Levantar PostgreSQL
docker compose up -d

# 2. Correr el servidor (primera vez tarda ~3 min descargando dependencias)
./gradlew bootRun        # Mac/Linux
gradlew.bat bootRun      # Windows
```

Verificar que está corriendo:
```bash
curl http://localhost:8080/actuator/health
# → {"status":"UP"}
```

### Probar la API (ejemplos rápidos)

```bash
# Crear usuario
curl -X POST http://localhost:8080/api/v1/users \
  -H "Content-Type: application/json" \
  -d '{"email":"organizador@javeriana.edu.co","name":"Juan Pérez","role":"ORGANIZER"}'

# Crear evento (usar el id del usuario devuelto arriba)
curl -X POST http://localhost:8080/api/v1/events \
  -H "Content-Type: application/json" \
  -d '{
    "title":"Congreso IA 2026","description":"Evento sobre inteligencia artificial",
    "modality":"HYBRID","startDateTime":"2026-06-01T09:00:00",
    "endDateTime":"2026-06-01T17:00:00","capacity":100,
    "registrationType":"FREE","organizerId":"<UUID-DEL-USUARIO>",
    "category":"Tecnología","location":"Auditorio Central"
  }'

# Publicar el evento (usar id del evento)
curl -X POST http://localhost:8080/api/v1/events/<ID-EVENTO>/publish

# Ver catálogo público
curl http://localhost:8080/api/v1/events/published

# Inscribirse
curl -X POST http://localhost:8080/api/v1/registrations \
  -H "Content-Type: application/json" \
  -d '{"eventId":"<ID-EVENTO>","userId":"<ID-USUARIO>"}'
```

### Correr la App Android (Eventos)

1. Abrir **Android Studio** → `File → Open` → seleccionar `eventos-academicos/android/`
2. Esperar sincronización de Gradle (barra de progreso abajo)
3. Verificar en `app/build.gradle.kts` que la URL apunte a tu backend:
   ```kotlin
   buildConfigField("String", "BASE_URL", "\"http://10.0.2.2:8080/api/v1/\"")
   // 10.0.2.2 = tu PC vista desde el emulador
   // Si usas celular físico: cambia por tu IP local (ej: 192.168.1.10)
   ```
4. Seleccionar emulador → presionar ▶ (Run)
5. La app abre el **catálogo de eventos** — deslizar para refrescar

### Ver la base de datos (pgAdmin)
- Abrir: http://localhost:5050
- Email: `admin@javeriana.edu.co` | Contraseña: `admin`
- Conectar servidor: host `postgres`, puerto `5432`, user `eventos_user`, pass `eventos_pass`

---

## 2. App de Tamizaje de Disgrafía

### Estructura
```
disgrafía-app/
├── docs/Arquitectura_y_Diseno.md   # Arquitectura, decisiones, flujo de la app
└── android/                        # App Android offline-first
```

### Leer la documentación
- `docs/Arquitectura_y_Diseno.md` — arquitectura completa, patrón Strategy para IA, cumplimiento Ley 1581

### Correr la App Android (Disgrafía)

1. Abrir **Android Studio** → `File → Open` → seleccionar `disgrafía-app/android/`
2. Sincronizar Gradle
3. Correr en emulador o celular físico
4. Flujo de prueba:
   - Pantalla 1: **Consentimiento informado** — el botón "Continuar" solo se habilita al marcar el checkbox
   - Pantalla 2: **Datos del estudiante** — completar nombre, edad, grado, institución
   - Pantalla 3: **Protocolo de pruebas** — navegar las 6 pruebas ENI-2 en secuencia

> Esta app funciona completamente **sin internet** (offline-first). La BD local está cifrada con SQLCipher.

---

## Cómo hacer cambios en el backend

```bash
cd eventos-academicos/backend

# Editar código en IntelliJ IDEA o VS Code
# Estructura de paquetes:
#   domain/model/     → modelos de dominio (lógica pura)
#   application/      → servicios con reglas de negocio
#   infrastructure/
#     persistence/    → entidades JPA y repositorios Spring Data
#     web/            → controladores REST y DTOs

# Después de cambios, reiniciar:
./gradlew bootRun
```

## Cómo hacer cambios en Android

```bash
# En Android Studio:
# 1. Editar archivos en app/src/main/java/...
# 2. Sync Now (si cambiaste build.gradle.kts)
# 3. Run 'app' (Shift+F10)
```

---

## Detener todo

```bash
cd eventos-academicos/backend
docker compose down          # detiene PostgreSQL
docker compose down -v       # detiene Y borra los datos
```

---

## Documentación completa de handover

Ver [`HANDOVER.md`](./HANDOVER.md) para el traspaso completo del proyecto: qué está hecho, qué falta, próximos pasos y recomendaciones para quien continúe.
