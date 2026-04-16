package co.javeriana.eventos.infrastructure.persistence

import co.javeriana.eventos.domain.model.*
import jakarta.persistence.*
import java.time.LocalDateTime
import java.util.UUID

@Entity
@Table(
    name = "registrations",
    uniqueConstraints = [UniqueConstraint(columnNames = ["event_id", "user_id"])]
)
class RegistrationJpaEntity(
    @Id
    val id: UUID = UUID.randomUUID(),

    @Column(name = "event_id", nullable = false)
    var eventId: UUID,

    @Column(name = "user_id", nullable = false)
    var userId: UUID,

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    var status: RegistrationStatus = RegistrationStatus.PENDING,

    @Column(nullable = false, updatable = false)
    var registeredAt: LocalDateTime = LocalDateTime.now(),

    @Enumerated(EnumType.STRING)
    var paymentStatus: PaymentStatus? = null,

    var attendedAt: LocalDateTime? = null
) {
    fun toDomain() = Registration(
        id = id,
        eventId = eventId,
        userId = userId,
        status = status,
        registeredAt = registeredAt,
        paymentStatus = paymentStatus,
        attendedAt = attendedAt
    )

    companion object {
        fun fromDomain(r: Registration) = RegistrationJpaEntity(
            id = r.id,
            eventId = r.eventId,
            userId = r.userId,
            status = r.status,
            registeredAt = r.registeredAt,
            paymentStatus = r.paymentStatus,
            attendedAt = r.attendedAt
        )
    }
}
