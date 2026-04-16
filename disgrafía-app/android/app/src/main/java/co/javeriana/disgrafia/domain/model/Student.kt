package co.javeriana.disgrafia.domain.model

import java.time.LocalDate
import java.util.UUID

data class Student(
    val id: String = UUID.randomUUID().toString(),
    val firstName: String,
    val lastName: String,
    val age: Int,
    val grade: String,
    val schoolName: String,
    val municipio: String,
    val consentValidatedAt: Long,      // Timestamp de validación del consentimiento
    val consentValidatedByTeacher: String,
    val createdAt: Long = System.currentTimeMillis()
)
