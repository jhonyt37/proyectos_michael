package co.javeriana.eventos.infrastructure.persistence

import co.javeriana.eventos.domain.model.EventModality
import co.javeriana.eventos.domain.model.EventStatus
import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.data.jpa.repository.Query
import org.springframework.stereotype.Repository
import java.util.UUID

@Repository
interface SpringDataEventRepository : JpaRepository<EventJpaEntity, UUID> {

    fun findByStatus(status: EventStatus): List<EventJpaEntity>

    fun findByStatusAndModality(status: EventStatus, modality: EventModality): List<EventJpaEntity>

    fun findByStatusAndCategory(status: EventStatus, category: String): List<EventJpaEntity>

    fun findByOrganizerId(organizerId: UUID): List<EventJpaEntity>

    @Query("""
        SELECT e FROM EventJpaEntity e
        WHERE (:status IS NULL OR e.status = :status)
          AND (:modality IS NULL OR e.modality = :modality)
          AND (:category IS NULL OR e.category = :category)
        ORDER BY e.startDateTime ASC
    """)
    fun findByFilters(
        status: EventStatus?,
        modality: EventModality?,
        category: String?
    ): List<EventJpaEntity>
}
