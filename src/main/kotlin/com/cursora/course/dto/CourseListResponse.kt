package com.cursora.course.dto

import com.cursora.course.domain.Course
import java.time.OffsetDateTime
import java.util.UUID

data class CourseListResponse(
    val id: UUID,
    val name: String,
    val description: String?,
    val createdAt: OffsetDateTime,
    val updatedAt: OffsetDateTime,
    val studentsCount: Long
) {
    companion object {
        fun from(course: Course, studentsCount: Long) = CourseListResponse(
            id = course.id,
            name = course.name,
            description = course.description,
            createdAt = course.createdAt,
            updatedAt = course.updatedAt,
            studentsCount = studentsCount
        )
    }
}