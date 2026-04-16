package co.javeriana.disgrafia.domain.model

import java.util.UUID

/**
 * Sesión de tamizaje de disgrafía para un estudiante.
 * Contiene las 6 pruebas secuenciales del protocolo ENI-2.
 */
data class TestSession(
    val id: String = UUID.randomUUID().toString(),
    val studentId: String,
    val status: SessionStatus = SessionStatus.IN_PROGRESS,
    val createdAt: Long = System.currentTimeMillis(),
    val completedAt: Long? = null,
    val syncedAt: Long? = null,
    val tests: List<TestItem> = emptyList()
)

data class TestItem(
    val id: String = UUID.randomUUID().toString(),
    val sessionId: String,
    val type: TestType,
    val order: Int,
    val instruction: String,
    val photoPath: String? = null,          // Ruta local a la foto capturada
    val durationSeconds: Long? = null,      // Solo para prueba cronometrada
    val status: TestItemStatus = TestItemStatus.PENDING
)

enum class SessionStatus { IN_PROGRESS, COMPLETED, SYNCED }
enum class TestItemStatus { PENDING, IN_PROGRESS, COMPLETED, SKIPPED }

enum class TestType(val displayName: String, val instruction: String, val timed: Boolean) {
    NOMBRE(
        "Escritura del nombre",
        "Pídele al estudiante que escriba su nombre completo",
        false
    ),
    SILABAS(
        "Dictado de sílabas",
        "Dicta las siguientes sílabas: ma, pa, li, bru, tra, pla",
        false
    ),
    PALABRAS(
        "Dictado de palabras",
        "Dicta las siguientes palabras: casa, perro, árbol, ciudad, mariposa",
        false
    ),
    PSEUDOPALABRAS(
        "Dictado de pseudopalabras",
        "Dicta las siguientes palabras inventadas: damo, blure, petifa, crisola",
        false
    ),
    ORACIONES(
        "Dictado de oraciones",
        "Dicta: 'El niño juega en el parque con su perro'",
        false
    ),
    COPIA_CRONOMETRADA(
        "Copia cronometrada",
        "Muéstrale el texto al estudiante y pídele que lo copie lo más rápido que pueda",
        true
    )
}
