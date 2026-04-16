# Instructivo de Despliegue y Pruebas
## Plataforma Gestión de Eventos Académicos + App Tamizaje Disgrafía
**Fecha:** Abril 2026

---

## PRERREQUISITOS

Instalar antes de comenzar:

| Herramienta | Versión Mínima | Descarga |
|---|---|---|
| Java (JDK) | 17+ | https://adoptium.net |
| Docker Desktop | Última | https://docker.com/products/docker-desktop |
| Android Studio | Iguana (2023.2.1) | https://developer.android.com/studio |
| Git | Cualquiera | https://git-scm.com |
| Postman (opcional) | Cualquiera | https://postman.com |

Verificar instalaciones:
```bash
java -version       # debe mostrar 17+
docker --version    # debe mostrar 24+
docker compose version
```

---

## PROYECTO 1 — EVENTOS ACADÉMICOS

### Paso 1: Levantar la Base de Datos

```bash
cd eventos-academicos/backend

# Levantar PostgreSQL y pgAdmin con Docker
docker compose up -d

# Verificar que están corriendo
docker compose ps
```

**Verificar pgAdmin (interfaz visual de BD):**
- Abrir navegador: http://localhost:5050
- Email: `admin@javeriana.edu.co`
- Contraseña: `admin`
- Conectar a servidor: host `postgres`, puerto `5432`, usuario `eventos_user`, contraseña `eventos_pass`

---

### Paso 2: Correr el Backend (Spring Boot)

```bash
cd eventos-academicos/backend

# En Linux/Mac:
./gradlew bootRun

# En Windows:
gradlew.bat bootRun
```

> **Nota:** La primera vez descarga dependencias de Maven (~2-3 minutos). Las siguientes veces es instantáneo.

**Verificar que el backend está corriendo:**
```bash
curl http://localhost:8080/actuator/health
# Respuesta esperada: {"status":"UP"}
```

El backend estará disponible en: `http://localhost:8080`

---

### Paso 3: Probar la API con curl

#### Crear un evento (POST)
```bash
curl -X POST http://localhost:8080/api/v1/events \
  -H "Content-Type: application/json" \
  -d '{
    "title": "Congreso de Inteligencia Artificial 2026",
    "description": "Evento académico sobre IA y sus aplicaciones en educación",
    "modality": "HYBRID",
    "startDateTime": "2026-05-15T09:00:00",
    "endDateTime": "2026-05-15T17:00:00",
    "location": "Auditorio Alfonso Borrero - Edificio Central",
    "virtualLink": "https://meet.google.com/abc-defg-hij",
    "capacity": 200,
    "registrationType": "FREE",
    "organizerId": "550e8400-e29b-41d4-a716-446655440000",
    "category": "Tecnología",
    "tags": ["IA", "educación", "investigación"]
  }'
```

**Respuesta esperada:**
```json
{
  "id": "generado-uuid-aqui",
  "title": "Congreso de Inteligencia Artificial 2026",
  "status": "DRAFT",
  "availableSpots": 200,
  ...
}
```

#### Publicar el evento (POST)
```bash
# Reemplazar {id} con el UUID devuelto en el paso anterior
curl -X POST http://localhost:8080/api/v1/events/{id}/publish
```

#### Ver catálogo de eventos publicados (GET)
```bash
curl http://localhost:8080/api/v1/events/published
```

#### Filtrar por modalidad (GET)
```bash
curl "http://localhost:8080/api/v1/events/published?modality=HYBRID"
curl "http://localhost:8080/api/v1/events/published?category=Tecnología"
```

#### Inscribirse a un evento (POST)
```bash
curl -X POST http://localhost:8080/api/v1/registrations \
  -H "Content-Type: application/json" \
  -d '{
    "eventId": "{id-del-evento}",
    "userId": "660e8400-e29b-41d4-a716-446655440001"
  }'
```

#### Ver inscritos de un evento (GET)
```bash
curl http://localhost:8080/api/v1/registrations/event/{id-del-evento}
```

#### Ver inscripciones de un usuario (GET)
```bash
curl http://localhost:8080/api/v1/registrations/user/{id-del-usuario}
```

#### Cancelar una inscripción (POST)
```bash
curl -X POST http://localhost:8080/api/v1/registrations/{id-inscripcion}/cancel
```

---

### Paso 4: Abrir la App Android en Android Studio

1. Abrir **Android Studio**
2. `File → Open` → seleccionar la carpeta `eventos-academicos/android/`
3. Esperar a que Gradle sincronice (barra de progreso inferior)
4. En `app/build.gradle.kts`, verificar la URL del backend:
   ```kotlin
   buildConfigField("String", "BASE_URL", "\"http://10.0.2.2:8080/api/v1/\"")
   ```
   > `10.0.2.2` es la dirección del host (tu computador) vista desde el emulador Android. Si usas dispositivo físico, reemplaza por tu IP local (ej: `192.168.1.5`).

5. **Crear emulador (si no tienes uno):**
   - `Tools → Device Manager → Create Device`
   - Elegir: Pixel 6, API 33 (Android 13)

6. **Correr la app:**
   - Seleccionar el emulador en el menú superior
   - Presionar el botón verde ▶ (Run)

---

### Paso 5: Probar la App Android

**Flujo de prueba básico:**

1. La app abre en la pantalla de **Catálogo de Eventos**
2. Deslizar hacia abajo para refrescar (SwipeRefresh)
3. Los eventos publicados desde el backend aparecen en la lista
4. Tocar un evento → ver el **Detalle del Evento**
5. Pulsar **"Inscribirse gratis"** → aparece toast de confirmación

**Si la lista está vacía:**
- Verificar que el backend está corriendo (`curl http://localhost:8080/api/v1/events/published`)
- Verificar que la URL en `build.gradle.kts` es correcta para tu entorno

---

### Paso 6: Verificar en la Base de Datos

En pgAdmin (http://localhost:5050):
```sql
-- Ver todos los eventos
SELECT id, title, status, available_spots FROM events;

-- Ver inscripciones
SELECT r.id, e.title, r.status, r.registered_at
FROM registrations r
JOIN events e ON r.event_id = e.id;
```

---

## PROYECTO 2 — APP DISGRAFÍA

### Paso 1: Abrir en Android Studio

1. `File → Open` → seleccionar `disgrafía-app/android/`
2. Esperar sincronización de Gradle

### Paso 2: Correr en Emulador

> Esta app no requiere backend para las pruebas básicas (offline-first).

1. Correr la app en emulador o dispositivo físico
2. La primera pantalla es el **Consentimiento Informado**
3. Sin activar el checkbox, el botón "Continuar" permanece deshabilitado
4. Activar el checkbox → el botón se habilita
5. Continuar → pantalla de registro del estudiante

---

## RESOLUCIÓN DE PROBLEMAS FRECUENTES

### Error: "Could not connect to the server"
**Causa:** El backend no está corriendo o la URL es incorrecta.
**Solución:**
```bash
# Verificar backend
curl http://localhost:8080/actuator/health

# Verificar Docker
docker compose ps
```

### Error: "Gradle sync failed" en Android Studio
**Causa:** Versión de JDK incorrecta o problemas de red al descargar dependencias.
**Solución:**
1. `File → Project Structure → SDK Location`
2. Verificar que el JDK apunta a Java 17+
3. Intentar: `Build → Clean Project → Rebuild Project`

### Error: "Connection refused" desde el emulador
**Causa:** La app intenta conectar a `localhost` que dentro del emulador es el emulador mismo, no tu PC.
**Solución:** Asegurarse de usar `10.0.2.2` en lugar de `localhost` o `127.0.0.1` en la URL del backend.

### Error: "Port 5432 already in use"
**Causa:** Ya hay un PostgreSQL corriendo en tu máquina.
**Solución:**
```bash
# Parar el servicio local de PostgreSQL
# En Mac:
brew services stop postgresql

# En Windows: Services → PostgreSQL → Stop
```

### Error: "OptimisticLockingFailureException" en los logs del backend
**Causa:** Normal bajo alta concurrencia. El sistema reintenta automáticamente.
**No es un error a corregir** — es la arquitectura funcionando correctamente (ADR-004).

---

## PRUEBA DE CONCURRENCIA (Desafío 1 del Proyecto)

Para demostrar el control de cupos bajo concurrencia (RF-005 / ADR-004):

```bash
# Crear un evento con solo 1 cupo
curl -X POST http://localhost:8080/api/v1/events \
  -H "Content-Type: application/json" \
  -d '{
    "title": "Evento Con 1 Cupo",
    "description": "Test de concurrencia",
    "modality": "PRESENCIAL",
    "startDateTime": "2026-06-01T10:00:00",
    "endDateTime": "2026-06-01T12:00:00",
    "capacity": 1,
    "registrationType": "FREE",
    "organizerId": "550e8400-e29b-41d4-a716-446655440000",
    "category": "Test"
  }'

# Publicar el evento (usar el ID devuelto)
curl -X POST http://localhost:8080/api/v1/events/{id}/publish

# Simular 5 inscripciones simultáneas (abrir 5 terminales y ejecutar al mismo tiempo)
# Terminal 1:
curl -X POST http://localhost:8080/api/v1/registrations \
  -H "Content-Type: application/json" \
  -d '{"eventId":"{id}","userId":"user-001"}'

# Terminal 2:
curl -X POST http://localhost:8080/api/v1/registrations \
  -H "Content-Type: application/json" \
  -d '{"eventId":"{id}","userId":"user-002"}'

# Repetir para user-003, user-004, user-005...

# Verificar resultado: solo 1 debe quedar CONFIRMED, el resto WAITLISTED
curl http://localhost:8080/api/v1/registrations/event/{id}
```

---

## DETENER TODO

```bash
cd eventos-academicos/backend

# Detener Docker (PostgreSQL + pgAdmin)
docker compose down

# Para eliminar los datos también:
docker compose down -v
```
