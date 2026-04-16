# Arquitectura y Diseño — App Móvil Tamizaje de Disgrafía
**Versión:** 1.0 | **Fecha:** Abril 2026

---

## 1. CONTEXTO DEL PROYECTO

App Android para docentes de educación básica en zonas rurales de Colombia. Permite guiar al docente en un protocolo de pruebas de escritura (basado en ENI-2), capturar fotografías y enviarlas a un modelo de IA para detectar señales de alerta de disgrafía en niños de 8-9 años.

**Restricciones críticas:**
- Zonas rurales = conectividad intermitente o nula
- Datos de menores de edad = Ley 1581 de 2012 (HABEAS DATA)
- Modelo IA ya desarrollado por otro equipo (ResNet18 + OCR TrOCR/Tesseract)
- Arquitectura debe ser extensible para añadir Dislexia/Discalculia en el futuro

---

## 2. DECISIONES ARQUITECTÓNICAS

### ADR-D001: Arquitectura Offline-First con Room + SQLCipher
**Contexto:** Las zonas rurales no tienen conectividad estable. Todas las pruebas deben funcionar sin internet.
**Decisión:** Room (SQLite) como base de datos local principal. SQLCipher para cifrado de la BD (Ley 1581: datos de menores de edad).
**Patrón:** Repository — la UI nunca accede directamente a la BD; solo al Repository.

### ADR-D002: Patrón Strategy para la Capa de Análisis IA
**Contexto:** El modelo IA puede ejecutarse como API remota (Streamlit/Docker) o localmente (TFLite/ONNX). La decisión final aún no está tomada.
**Decisión:** Interfaz `IAnalyzerService` con dos implementaciones:
- `RemoteAnalyzerService` — envía imágenes por HTTP al servidor Streamlit
- `LocalAnalyzerService` — invoca modelo TFLite/ONNX en el dispositivo (futura)

La app decide en runtime cuál usar según disponibilidad de red.

### ADR-D003: Clean Architecture (MVVM + Casos de Uso)
**Decisión:** Separación en 3 capas:
```
UI Layer       → Fragments + ViewModels
Domain Layer   → Models + UseCases (lógica pura, sin Android)
Data Layer     → Room DAOs + Retrofit + Repository implementations
```
**Justificación:** Permite testear la lógica de dominio sin emulador. Extensible para nuevos módulos (Dislexia) sin modificar el núcleo.

### ADR-D004: WorkManager para Sincronización en Background
**Contexto:** Los datos deben subirse automáticamente cuando el docente llegue a zona con wifi.
**Decisión:** WorkManager con `NetworkType.CONNECTED` como constraint. El job de sincronización se registra siempre y solo ejecuta cuando hay red.

---

## 3. ARQUITECTURA DE LA APLICACIÓN

```
+------------------------------------------------+
|              App Android (Kotlin)              |
|                                                |
|  UI Layer                                      |
|  ┌──────────────────────────────────────────┐  |
|  │ ConsentFragment → StudentFormFragment     │  |
|  │ → TestProtocolFragment → CameraFragment  │  |
|  │ → ResultFragment → SyncStatusFragment   │  |
|  └──────────────────────────────────────────┘  |
|                      ↕ LiveData/Flow           |
|  Domain Layer                                  |
|  ┌──────────────────────────────────────────┐  |
|  │ RegisterStudentUseCase                    │  |
|  │ ConductTestUseCase                        │  |
|  │ CapturePhotoUseCase                       │  |
|  │ AnalyzeWritingUseCase → IAnalyzerService │  |
|  │ SyncDataUseCase                           │  |
|  └──────────────────────────────────────────┘  |
|                      ↕                         |
|  Data Layer                                    |
|  ┌────────────────┐  ┌──────────────────────┐  |
|  │ Room + SQLCipher│  │ Retrofit (API IA)    │  |
|  │ StudentDao      │  │ RemoteAnalyzerService│  |
|  │ TestSessionDao  │  │ SyncApiService       │  |
|  └────────────────┘  └──────────────────────┘  |
|                                                |
|  WorkManager (Sync en background)              |
+------------------------------------------------+
                       ↕ HTTPS (cuando hay red)
+------------------------------------------------+
|  Servidor IA (Docker + Streamlit)              |
|  ResNet18 + Atención SE + TrOCR + Tesseract   |
+------------------------------------------------+
```

---

## 4. FLUJO DE LA APLICACIÓN

```
1. INICIO
   └─ Splash → Home (lista de estudiantes)

2. NUEVO ESTUDIANTE
   └─ ConsentScreen (OBLIGATORIO: checkbox + log timestamp)
   └─ StudentForm (datos del niño: nombre, edad, grado, colegio, municipio)

3. PROTOCOLO DE PRUEBAS (secuencial, 6 pruebas)
   Para cada prueba:
   └─ Instrucción al docente (qué dictar)
   └─ Cronómetro (solo para prueba de copia)
   └─ Captura de foto (CameraX)
   └─ Compresión de imagen (WebP, max 1MB manteniendo calidad)
   └─ Guardado local cifrado

4. RESULTADO LOCAL
   └─ "Guardado. Se analizará cuando haya conexión"
   └─ O si hay red: análisis inmediato vía API

5. SINCRONIZACIÓN (automática con WorkManager)
   └─ Detecta red WiFi
   └─ Sube paquete: {datos_estudiante + fotos_optimizadas}
   └─ Recibe resultado: "Señales de alerta" o "Escritura dentro del rango esperado"
   └─ Notifica al docente
```

---

## 5. MODELO DE DATOS LOCAL (Room)

```
Student
  id (PK), firstName, lastName, age, grade, schoolName,
  municipio, consentValidatedAt, consentValidatedByTeacher, createdAt

TestSession
  id (PK), studentId (FK), status, createdAt, completedAt, syncedAt

TestItem
  id (PK), sessionId (FK), type (NOMBRE|SILABAS|PALABRAS|PSEUDOPALABRAS|ORACIONES|COPIA),
  order, photoPath, durationSeconds, status

AnalysisResult
  id (PK), sessionId (FK), result (ALERT|NORMAL), confidence,
  details (JSON), receivedAt
```

---

## 6. PATRÓN STRATEGY — IAnalyzerService

```kotlin
interface IAnalyzerService {
    suspend fun analyze(sessionId: String, photos: List<File>): AnalysisResult
}

class RemoteAnalyzerService(private val api: AnalyzerApi) : IAnalyzerService {
    override suspend fun analyze(sessionId: String, photos: List<File>): AnalysisResult {
        // Envía multipart/form-data al servidor Streamlit
    }
}

class LocalAnalyzerService(private val model: TFLiteModel) : IAnalyzerService {
    override suspend fun analyze(sessionId: String, photos: List<File>): AnalysisResult {
        // Invoca modelo TFLite embebido (futuro)
    }
}

// El ViewModel decide cuál usar:
val analyzer: IAnalyzerService = if (networkAvailable) RemoteAnalyzerService() else LocalAnalyzerService()
```

---

## 7. SEGURIDAD Y CUMPLIMIENTO LEY 1581

| Medida | Implementación |
|---|---|
| BD cifrada | SQLCipher con passphrase (nunca hardcodeada en release) |
| Transmisión cifrada | HTTPS obligatorio para comunicación con servidor IA |
| Consentimiento informado | Pantalla obligatoria antes de crear perfil; timestamp guardado en BD |
| Anonimización | Al subir datos al servidor IA, el ID del estudiante se reemplaza por un hash (no se sube nombre real al modelo) |
| Mínimo de datos | Solo se recopila lo necesario para el tamizaje; no se pide CURP, dirección, ni foto del menor |

---

## 8. SELECCIÓN DE TECNOLOGÍAS

| Componente | Tecnología | Justificación |
|---|---|---|
| Lenguaje | Kotlin | Oficial Android; null-safety; coroutines nativas |
| Arquitectura | MVVM + Clean Architecture | Separación de capas; testeable; recomendado por Google y el tutor |
| BD Local | Room + SQLCipher | Room es el ORM oficial Android; SQLCipher añade cifrado (Ley 1581) |
| Captura de fotos | CameraX | API oficial Google; abstrae diferencias entre dispositivos |
| Compresión de imágenes | WebP (Android nativo) | 25-35% menor tamaño que JPEG con calidad equivalente; nativo en Android 4.0+ |
| Sync background | WorkManager | Sobrevive reinicios del dispositivo; constraints de red nativos |
| Inyección dependencias | Hilt | Oficial Google; integración nativa con ViewModel y WorkManager |
| Comunicación API | Retrofit + OkHttp | Estándar Android; soporte multipart para envío de imágenes |
| Patrón IA | Strategy (IAnalyzerService) | Desacopla lógica de app del proveedor de IA |
