package co.javeriana.eventos.application

import co.javeriana.eventos.domain.model.*
import co.javeriana.eventos.infrastructure.persistence.EventJpaEntity
import co.javeriana.eventos.infrastructure.persistence.SpringDataEventRepository
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import java.util.UUID

@Service
@Transactional
class EventService(
    private val eventRepository: SpringDataEventRepository
) {

    fun findAll(
        category: String? = null,
        modality: EventModality? = null,
        status: EventStatus? = null
    ): List<Event> = eventRepository
        .findByFilters(status, modality, category)
        .map { it.toDomain() }

    fun findPublished(
        category: String? = null,
        modality: EventModality? = null
    ): List<Event> = eventRepository
        .findByFilters(EventStatus.PUBLISHED, modality, category)
        .map { it.toDomain() }

    fun findById(id: UUID): Event? =
        eventRepository.findById(id).orElse(null)?.toDomain()

    fun findByOrganizer(organizerId: UUID): List<Event> =
        eventRepository.findByOrganizerId(organizerId).map { it.toDomain() }

    fun create(event: Event): Event {
        val entity = EventJpaEntity.fromDomain(event)
        return eventRepository.save(entity).toDomain()
    }

    fun publish(id: UUID): Event? {
        val entity = eventRepository.findById(id).orElse(null) ?: return null
        require(entity.status == EventStatus.DRAFT) { "Solo se pueden publicar eventos en estado DRAFT" }
        entity.status = EventStatus.PUBLISHED
        return eventRepository.save(entity).toDomain()
    }

    fun cancel(id: UUID): Event? {
        val entity = eventRepository.findById(id).orElse(null) ?: return null
        require(entity.status != EventStatus.COMPLETED) { "No se puede cancelar un evento completado" }
        entity.status = EventStatus.CANCELLED
        return eventRepository.save(entity).toDomain()
    }

    fun decreaseAvailableSpots(eventId: UUID): Boolean {
        val entity = eventRepository.findById(eventId).orElse(null) ?: return false
        if (entity.availableSpots <= 0) return false
        entity.availableSpots -= 1
        eventRepository.save(entity)
        return true
    }

    fun increaseAvailableSpots(eventId: UUID) {
        val entity = eventRepository.findById(eventId).orElse(null) ?: return
        entity.availableSpots += 1
        eventRepository.save(entity)
    }
}
