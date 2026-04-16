package co.javeriana.eventos.infrastructure.persistence

import co.javeriana.eventos.domain.model.User
import co.javeriana.eventos.domain.model.UserRole
import jakarta.persistence.*
import java.util.UUID

@Entity
@Table(name = "users")
class UserJpaEntity(
    @Id
    val id: UUID = UUID.randomUUID(),

    @Column(nullable = false, unique = true)
    var email: String,

    @Column(nullable = false)
    var name: String,

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    var role: UserRole,

    var googleId: String? = null,
    var faculty: String? = null,
    var photoUrl: String? = null
) {
    fun toDomain() = User(
        id = id,
        email = email,
        name = name,
        role = role,
        googleId = googleId,
        faculty = faculty,
        photoUrl = photoUrl
    )

    companion object {
        fun fromDomain(u: User) = UserJpaEntity(
            id = u.id,
            email = u.email,
            name = u.name,
            role = u.role,
            googleId = u.googleId,
            faculty = u.faculty,
            photoUrl = u.photoUrl
        )
    }
}
