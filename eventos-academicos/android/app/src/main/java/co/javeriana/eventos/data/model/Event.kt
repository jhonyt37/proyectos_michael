package co.javeriana.eventos.data.model

import com.google.gson.annotations.SerializedName

data class Event(
    val id: String,
    val title: String,
    val description: String,
    val modality: String,         // PRESENCIAL, VIRTUAL, HYBRID
    val startDateTime: String,
    val endDateTime: String,
    val location: String?,
    val virtualLink: String?,
    val capacity: Int,
    val availableSpots: Int,
    val registrationType: String, // FREE, PAID
    val price: Double?,
    val status: String,           // DRAFT, PUBLISHED, CANCELLED, COMPLETED
    val organizerId: String,
    val category: String,
    val tags: List<String> = emptyList()
) {
    fun isAvailable() = status == "PUBLISHED" && availableSpots > 0
    fun isFree() = registrationType == "FREE"
    fun isVirtual() = modality == "VIRTUAL" || modality == "HYBRID"
}

data class CreateEventRequest(
    val title: String,
    val description: String,
    val modality: String,
    val startDateTime: String,
    val endDateTime: String,
    val location: String?,
    val virtualLink: String?,
    val capacity: Int,
    val registrationType: String,
    val price: Double?,
    val organizerId: String,
    val category: String,
    val tags: List<String> = emptyList()
)
