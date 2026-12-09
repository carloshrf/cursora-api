package com.cursora.enrollment.dto

import com.cursora.enrollment.domain.Enrollment
import java.time.OffsetDateTime
import java.util.UUID

data class EnrollmentResponse(
    val id: UUID,
    val studentId: UUID,
    val studentName: String,
    val courseId: UUID,
    val courseName: String,
    val enrolledAt: OffsetDateTime
) {
    companion object {
        fun from(enrollment: Enrollment) = EnrollmentResponse(
            id = enrollment.id,
            studentId = enrollment.student.id,
            studentName = enrollment.student.name,
            courseId = enrollment.course.id,
            courseName = enrollment.course.name,
            enrolledAt = enrollment.enrolledAt
        )
    }
}