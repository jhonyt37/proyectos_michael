package co.javeriana.eventos.infrastructure.persistence

import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.stereotype.Repository
import java.util.UUID

@Repository
interface SpringDataRegistrationRepository : JpaRepository<RegistrationJpaEntity, UUID> {

    fun findByEventId(eventId: UUID): List<RegistrationJpaEntity>

    fun findByUserId(userId: UUID): List<RegistrationJpaEntity>

    fun findByEventIdAndUserId(eventId: UUID, userId: UUID): RegistrationJpaEntity?

    fun countByEventId(eventId: UUID): Long
}
