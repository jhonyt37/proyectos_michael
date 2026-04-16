package co.javeriana.eventos.application

import co.javeriana.eventos.domain.model.*
import co.javeriana.eventos.infrastructure.persistence.RegistrationJpaEntity
import co.javeriana.eventos.infrastructure.persistence.SpringDataRegistrationRepository
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import java.time.LocalDateTime
import java.util.UUID

@Service
@Transactional
class RegistrationService(
    private val registrationRepository: SpringDataRegistrationRepository,
    private val eventService: EventService
) {
    // Patrón Strategy: la lógica de inscripción puede variar según el tipo de evento
    fun register(eventId: UUID, userId: UUID): Registration {
        val event = eventService.findById(eventId)
            ?: error("Evento no encontrado: $eventId")

        require(event.status == EventStatus.PUBLISHED) { "El evento no está disponible para inscripción" }

        val existing = registrationRepository.findByEventIdAndUserId(eventId, userId)
        require(existing == null) { "El usuario ya está inscrito en este evento" }

        val spotsReserved = eventService.decreaseAvailableSpots(eventId)
        val registrationStatus = if (spotsReserved) {
            if (event.registrationType == RegistrationType.FREE)
                RegistrationStatus.CONFIRMED
            else
                RegistrationStatus.PENDING  // Espera confirmación de pago
        } else {
            RegistrationStatus.WAITLISTED
        }

        val registration = Registration(
            eventId = eventId,
            userId = userId,
            status = registrationStatus,
            paymentStatus = if (event.registrationType == RegistrationType.PAID) PaymentStatus.PENDING else null
        )

        return registrationRepository.save(RegistrationJpaEntity.fromDomain(registration)).toDomain()
    }

    fun cancel(registrationId: UUID): Registration? {
        val entity = registrationRepository.findById(registrationId).orElse(null) ?: return null
        require(entity.status != RegistrationStatus.ATTENDED) { "No se puede cancelar una inscripción ya registrada" }

        entity.status = RegistrationStatus.CANCELLED
        if (entity.status == RegistrationStatus.CONFIRMED) {
            eventService.increaseAvailableSpots(entity.eventId)
        }

        return registrationRepository.save(entity).toDomain()
    }

    fun confirmPayment(registrationId: UUID): Registration? {
        val entity = registrationRepository.findById(registrationId).orElse(null) ?: return null
        entity.paymentStatus = PaymentStatus.COMPLETED
        entity.status = RegistrationStatus.CONFIRMED
        return registrationRepository.save(entity).toDomain()
    }

    fun markAttendance(registrationId: UUID): Registration? {
        val entity = registrationRepository.findById(registrationId).orElse(null) ?: return null
        entity.status = RegistrationStatus.ATTENDED
        entity.attendedAt = LocalDateTime.now()
        return registrationRepository.save(entity).toDomain()
    }

    fun findByEvent(eventId: UUID): List<Registration> =
        registrationRepository.findByEventId(eventId).map { it.toDomain() }

    fun findByUser(userId: UUID): List<Registration> =
        registrationRepository.findByUserId(userId).map { it.toDomain() }
}
