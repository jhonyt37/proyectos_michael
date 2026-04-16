package co.javeriana.eventos.infrastructure.web

import co.javeriana.eventos.application.RegistrationService
import co.javeriana.eventos.domain.model.*
import jakarta.validation.Valid
import jakarta.validation.constraints.NotNull
import org.springframework.http.HttpStatus
import org.springframework.http.ResponseEntity
import org.springframework.web.bind.annotation.*
import java.time.LocalDateTime
import java.util.UUID

@RestController
@RequestMapping("/api/v1/registrations")
@CrossOrigin(origins = ["*"])
class RegistrationController(private val registrationService: RegistrationService) {

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    fun register(@Valid @RequestBody request: RegisterRequest): RegistrationResponse {
        val registration = registrationService.register(request.eventId, request.userId)
        return RegistrationResponse.from(registration)
    }

    @PostMapping("/{id}/cancel")
    fun cancel(@PathVariable id: UUID): ResponseEntity<RegistrationResponse> {
        val registration = registrationService.cancel(id) ?: return ResponseEntity.notFound().build()
        return ResponseEntity.ok(RegistrationResponse.from(registration))
    }

    @PostMapping("/{id}/confirm-payment")
    fun confirmPayment(@PathVariable id: UUID): ResponseEntity<RegistrationResponse> {
        val registration = registrationService.confirmPayment(id) ?: return ResponseEntity.notFound().build()
        return ResponseEntity.ok(RegistrationResponse.from(registration))
    }

    @PostMapping("/{id}/attend")
    fun markAttendance(@PathVariable id: UUID): ResponseEntity<RegistrationResponse> {
        val registration = registrationService.markAttendance(id) ?: return ResponseEntity.notFound().build()
        return ResponseEntity.ok(RegistrationResponse.from(registration))
    }

    @GetMapping("/event/{eventId}")
    fun byEvent(@PathVariable eventId: UUID): List<RegistrationResponse> =
        registrationService.findByEvent(eventId).map { RegistrationResponse.from(it) }

    @GetMapping("/user/{userId}")
    fun byUser(@PathVariable userId: UUID): List<RegistrationResponse> =
        registrationService.findByUser(userId).map { RegistrationResponse.from(it) }
}

// ── DTOs ──────────────────────────────────────────────────────────────────────

data class RegisterRequest(
    @field:NotNull val eventId: UUID,
    @field:NotNull val userId: UUID
)

data class RegistrationResponse(
    val id: UUID,
    val eventId: UUID,
    val userId: UUID,
    val status: RegistrationStatus,
    val registeredAt: LocalDateTime,
    val paymentStatus: PaymentStatus?,
    val attendedAt: LocalDateTime?
) {
    companion object {
        fun from(r: Registration) = RegistrationResponse(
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
