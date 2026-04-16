package co.javeriana.eventos.application

import co.javeriana.eventos.domain.model.User
import co.javeriana.eventos.domain.model.UserRole
import co.javeriana.eventos.infrastructure.persistence.UserJpaEntity
import co.javeriana.eventos.infrastructure.persistence.SpringDataUserRepository
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import java.util.UUID

@Service
@Transactional
class UserService(private val userRepository: SpringDataUserRepository) {

    fun findById(id: UUID): User? =
        userRepository.findById(id).orElse(null)?.toDomain()

    fun findByEmail(email: String): User? =
        userRepository.findByEmail(email)?.toDomain()

    fun findAll(): List<User> = userRepository.findAll().map { it.toDomain() }

    fun create(user: User): User =
        userRepository.save(UserJpaEntity.fromDomain(user)).toDomain()

    fun findOrCreate(email: String, name: String, googleId: String?, role: UserRole = UserRole.ATTENDEE): User {
        val existing = if (googleId != null) {
            userRepository.findByGoogleId(googleId) ?: userRepository.findByEmail(email)
        } else {
            userRepository.findByEmail(email)
        }
        return existing?.toDomain() ?: create(
            User(email = email, name = name, role = role, googleId = googleId)
        )
    }
}
