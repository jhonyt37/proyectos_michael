package co.javeriana.eventos.infrastructure.web

import co.javeriana.eventos.application.UserService
import co.javeriana.eventos.domain.model.User
import co.javeriana.eventos.domain.model.UserRole
import jakarta.validation.Valid
import jakarta.validation.constraints.Email
import jakarta.validation.constraints.NotBlank
import org.springframework.http.HttpStatus
import org.springframework.http.ResponseEntity
import org.springframework.web.bind.annotation.*
import java.util.UUID

@RestController
@RequestMapping("/api/v1/users")
@CrossOrigin(origins = ["*"])
class UserController(private val userService: UserService) {

    @GetMapping("/{id}")
    fun getById(@PathVariable id: UUID): ResponseEntity<UserResponse> {
        val user = userService.findById(id) ?: return ResponseEntity.notFound().build()
        return ResponseEntity.ok(UserResponse.from(user))
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    fun create(@Valid @RequestBody request: CreateUserRequest): UserResponse {
        val user = userService.create(request.toDomain())
        return UserResponse.from(user)
    }

    @PostMapping("/find-or-create")
    fun findOrCreate(@Valid @RequestBody request: FindOrCreateUserRequest): UserResponse {
        val user = userService.findOrCreate(request.email, request.name, request.googleId, request.role)
        return UserResponse.from(user)
    }
}

// ── DTOs ──────────────────────────────────────────────────────────────────────

data class UserResponse(
    val id: UUID,
    val email: String,
    val name: String,
    val role: UserRole,
    val faculty: String?,
    val photoUrl: String?
) {
    companion object {
        fun from(u: User) = UserResponse(
            id = u.id,
            email = u.email,
            name = u.name,
            role = u.role,
            faculty = u.faculty,
            photoUrl = u.photoUrl
        )
    }
}

data class CreateUserRequest(
    @field:Email @field:NotBlank val email: String,
    @field:NotBlank val name: String,
    val role: UserRole = UserRole.ATTENDEE,
    val faculty: String? = null
) {
    fun toDomain() = User(email = email, name = name, role = role, faculty = faculty)
}

data class FindOrCreateUserRequest(
    @field:Email @field:NotBlank val email: String,
    @field:NotBlank val name: String,
    val googleId: String? = null,
    val role: UserRole = UserRole.ATTENDEE
)
