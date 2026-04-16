package co.javeriana.eventos.infrastructure.web

import co.javeriana.eventos.application.EventService
import co.javeriana.eventos.domain.model.*
import jakarta.validation.Valid
import jakarta.validation.constraints.NotBlank
import jakarta.validation.constraints.NotNull
import org.springframework.http.HttpStatus
import org.springframework.http.ResponseEntity
import org.springframework.web.bind.annotation.*
import java.math.BigDecimal
import java.time.LocalDateTime
import java.util.UUID

@RestController
@RequestMapping("/api/v1/events")
@CrossOrigin(origins = ["*"])
class EventController(private val eventService: EventService) {

    @GetMapping
    fun list(
        @RequestParam(required = false) category: String?,
        @RequestParam(required = false) modality: EventModality?,
        @RequestParam(required = false) status: EventStatus?
    ): List<EventResponse> =
        eventService.findAll(category, modality, status).map { EventResponse.from(it) }

    @GetMapping("/published")
    fun listPublished(
        @RequestParam(required = false) category: String?,
        @RequestParam(required = false) modality: EventModality?
    ): List<EventResponse> =
        eventService.findPublished(category, modality).map { EventResponse.from(it) }

    @GetMapping("/{id}")
    fun getById(@PathVariable id: UUID): ResponseEntity<EventResponse> {
        val event = eventService.findById(id) ?: return ResponseEntity.notFound().build()
        return ResponseEntity.ok(EventResponse.from(event))
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    fun create(@Valid @RequestBody request: CreateEventRequest): EventResponse {
        val event = eventService.create(request.toDomain())
        return EventResponse.from(event)
    }

    @PostMapping("/{id}/publish")
    fun publish(@PathVariable id: UUID): ResponseEntity<EventResponse> {
        val event = eventService.publish(id) ?: return ResponseEntity.notFound().build()
        return ResponseEntity.ok(EventResponse.from(event))
    }

    @PostMapping("/{id}/cancel")
    fun cancel(@PathVariable id: UUID): ResponseEntity<EventResponse> {
        val event = eventService.cancel(id) ?: return ResponseEntity.notFound().build()
        return ResponseEntity.ok(EventResponse.from(event))
    }
}

// ── DTOs ──────────────────────────────────────────────────────────────────────

data class EventResponse(
    val id: UUID,
    val title: String,
    val description: String,
    val modality: EventModality,
    val startDateTime: LocalDateTime,
    val endDateTime: LocalDateTime,
    val location: String?,
    val virtualLink: String?,
    val capacity: Int,
    val availableSpots: Int,
    val registrationType: RegistrationType,
    val price: BigDecimal?,
    val status: EventStatus,
    val organizerId: UUID,
    val category: String,
    val tags: List<String>
) {
    companion object {
        fun from(event: Event) = EventResponse(
            id = event.id,
            title = event.title,
            description = event.description,
            modality = event.modality,
            startDateTime = event.startDateTime,
            endDateTime = event.endDateTime,
            location = event.location,
            virtualLink = event.virtualLink,
            capacity = event.capacity,
            availableSpots = event.availableSpots,
            registrationType = event.registrationType,
            price = event.price,
            status = event.status,
            organizerId = event.organizerId,
            category = event.category,
            tags = event.tags
        )
    }
}

data class CreateEventRequest(
    @field:NotBlank val title: String,
    @field:NotBlank val description: String,
    @field:NotNull val modality: EventModality,
    @field:NotNull val startDateTime: LocalDateTime,
    @field:NotNull val endDateTime: LocalDateTime,
    val location: String? = null,
    val virtualLink: String? = null,
    @field:NotNull val capacity: Int,
    @field:NotNull val registrationType: RegistrationType,
    val price: BigDecimal? = null,
    @field:NotNull val organizerId: UUID,
    @field:NotBlank val category: String,
    val tags: List<String> = emptyList()
) {
    fun toDomain() = Event(
        title = title,
        description = description,
        modality = modality,
        startDateTime = startDateTime,
        endDateTime = endDateTime,
        location = location,
        virtualLink = virtualLink,
        capacity = capacity,
        availableSpots = capacity,
        registrationType = registrationType,
        price = price,
        organizerId = organizerId,
        category = category,
        tags = tags
    )
}
