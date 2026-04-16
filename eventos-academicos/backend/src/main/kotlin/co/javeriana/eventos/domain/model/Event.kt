package co.javeriana.eventos.domain.model

import java.math.BigDecimal
import java.time.LocalDateTime
import java.util.UUID

data class Event(
    val id: UUID = UUID.randomUUID(),
    val title: String,
    val description: String,
    val modality: EventModality,
    val startDateTime: LocalDateTime,
    val endDateTime: LocalDateTime,
    val location: String? = null,
    val virtualLink: String? = null,
    val capacity: Int,
    val availableSpots: Int,
    val registrationType: RegistrationType,
    val price: BigDecimal? = null,
    val status: EventStatus = EventStatus.DRAFT,
    val organizerId: UUID,
    val category: String,
    val tags: List<String> = emptyList(),
    val createdAt: LocalDateTime = LocalDateTime.now()
)

enum class EventModality { PRESENCIAL, VIRTUAL, HYBRID }
enum class RegistrationType { FREE, PAID }
enum class EventStatus { DRAFT, PUBLISHED, CANCELLED, COMPLETED }
