package com.cursora.enrollment.dto

import java.util.UUID

data class EnrollmentRequest(
    val studentId: UUID,
    val courseId: UUID
)