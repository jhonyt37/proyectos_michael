package co.javeriana.eventos.domain.model

import java.util.UUID

data class User(
    val id: UUID = UUID.randomUUID(),
    val email: String,
    val name: String,
    val role: UserRole,
    val googleId: String? = null,
    val faculty: String? = null,
    val photoUrl: String? = null
)

enum class UserRole { ORGANIZER, ATTENDEE, SPEAKER, REVIEWER, ADMIN }
