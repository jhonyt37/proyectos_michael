package co.javeriana.disgrafia.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey
import co.javeriana.disgrafia.domain.model.Student

@Entity(tableName = "students")
data class StudentEntity(
    @PrimaryKey val id: String,
    val firstName: String,
    val lastName: String,
    val age: Int,
    val grade: String,
    val schoolName: String,
    val municipio: String,
    val consentValidatedAt: Long,
    val consentValidatedByTeacher: String,
    val createdAt: Long
) {
    fun toDomain() = Student(
        id = id,
        firstName = firstName,
        lastName = lastName,
        age = age,
        grade = grade,
        schoolName = schoolName,
        municipio = municipio,
        consentValidatedAt = consentValidatedAt,
        consentValidatedByTeacher = consentValidatedByTeacher,
        createdAt = createdAt
    )

    companion object {
        fun fromDomain(s: Student) = StudentEntity(
            id = s.id,
            firstName = s.firstName,
            lastName = s.lastName,
            age = s.age,
            grade = s.grade,
            schoolName = s.schoolName,
            municipio = s.municipio,
            consentValidatedAt = s.consentValidatedAt,
            consentValidatedByTeacher = s.consentValidatedByTeacher,
            createdAt = s.createdAt
        )
    }
}
