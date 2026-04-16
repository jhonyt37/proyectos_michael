package co.javeriana.eventos.data.model

data class Registration(
    val id: String,
    val eventId: String,
    val userId: String,
    val status: String,       // PENDING, CONFIRMED, CANCELLED, ATTENDED, WAITLISTED
    val registeredAt: String,
    val paymentStatus: String?,
    val attendedAt: String?
)

data class RegisterRequest(
    val eventId: String,
    val userId: String
)
