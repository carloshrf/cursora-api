package com.cursora.student.dto

import com.cursora.student.domain.Student
import java.time.OffsetDateTime
import java.util.UUID

data class StudentResponse(
    val id: UUID,
    val name: String,
    val email: String,
    val createdAt: OffsetDateTime,
    val updatedAt: OffsetDateTime
) {
    companion object {
        fun from(student: Student) = StudentResponse(
            id = student.id,
            name = student.name,
            email = student.email,
            createdAt = student.createdAt,
            updatedAt = student.updatedAt
        )
    }
}