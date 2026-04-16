package co.javeriana.eventos.domain.model

import java.time.LocalDateTime
import java.util.UUID

data class Registration(
    val id: UUID = UUID.randomUUID(),
    val eventId: UUID,
    val userId: UUID,
    val status: RegistrationStatus = RegistrationStatus.PENDING,
    val registeredAt: LocalDateTime = LocalDateTime.now(),
    val paymentStatus: PaymentStatus? = null,
    val attendedAt: LocalDateTime? = null
)

enum class RegistrationStatus { PENDING, CONFIRMED, CANCELLED, ATTENDED, WAITLISTED }
enum class PaymentStatus { PENDING, COMPLETED, FAILED, REFUNDED }
