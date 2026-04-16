package co.javeriana.eventos.infrastructure.persistence

import co.javeriana.eventos.domain.model.*
import jakarta.persistence.*
import java.math.BigDecimal
import java.time.LocalDateTime
import java.util.UUID

@Entity
@Table(name = "events")
class EventJpaEntity(
    @Id
    val id: UUID = UUID.randomUUID(),

    @Version
    var version: Long = 0,  // Bloqueo optimista — ADR-004

    @Column(nullable = false)
    var title: String,

    @Column(columnDefinition = "TEXT", nullable = false)
    var description: String,

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    var modality: EventModality,

    @Column(nullable = false)
    var startDateTime: LocalDateTime,

    @Column(nullable = false)
    var endDateTime: LocalDateTime,

    var location: String? = null,
    var virtualLink: String? = null,

    @Column(nullable = false)
    var capacity: Int,

    @Column(nullable = false)
    var availableSpots: Int,

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    var registrationType: RegistrationType,

    @Column(precision = 10, scale = 2)
    var price: BigDecimal? = null,

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    var status: EventStatus = EventStatus.DRAFT,

    @Column(nullable = false)
    var organizerId: UUID,

    @Column(nullable = false)
    var category: String,

    @ElementCollection(fetch = FetchType.EAGER)
    @CollectionTable(name = "event_tags", joinColumns = [JoinColumn(name = "event_id")])
    @Column(name = "tag")
    var tags: MutableList<String> = mutableListOf(),

    @Column(nullable = false, updatable = false)
    var createdAt: LocalDateTime = LocalDateTime.now()
) {
    fun toDomain() = Event(
        id = id,
        title = title,
        description = description,
        modality = modality,
        startDateTime = startDateTime,
        endDateTime = endDateTime,
        location = location,
        virtualLink = virtualLink,
        capacity = capacity,
        availableSpots = availableSpots,
        registrationType = registrationType,
        price = price,
        status = status,
        organizerId = organizerId,
        category = category,
        tags = tags.toList(),
        createdAt = createdAt
    )

    companion object {
        fun fromDomain(event: Event) = EventJpaEntity(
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
            tags = event.tags.toMutableList(),
            createdAt = event.createdAt
        )
    }
}
