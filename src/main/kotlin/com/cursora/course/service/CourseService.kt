package com.cursora.course.service

import com.cursora.course.domain.Course
import com.cursora.course.repository.CourseRepository
import com.cursora.shared.exception.BusinessException
import jakarta.enterprise.context.ApplicationScoped
import jakarta.transaction.Transactional
import java.time.OffsetDateTime
import java.time.ZoneOffset
import java.util.UUID

@ApplicationScoped
class CourseService(
    private val courseRepository: CourseRepository
) {

    @Transactional
    fun create(name: String, description: String?): Course {
        val normalizedName = name.trim()

        if (normalizedName.isBlank()) {
            throw BusinessException("Course name cannot be blank")
        }

        val now = OffsetDateTime.now(ZoneOffset.UTC)

        val course = Course(
            id = UUID.randomUUID(),
            name = normalizedName,
            description = description?.trim()?.takeIf { it.isNotEmpty() },
            createdAt = now,
            updatedAt = now
        )

        courseRepository.persist(course)

        return course
    }

    fun findAll(): List<Course> {
        return courseRepository.listAll()
    }

    fun findById(id: UUID): Course? {
        return courseRepository.findById(id)
    }

    @Transactional
    fun update(
        id: UUID,
        name: String,
        description: String?
    ): Course? {
        val course = courseRepository.findById(id)
            ?: return null

        val normalizedName = name.trim()

        if (normalizedName.isBlank()) {
            throw BusinessException("Course name cannot be blank")
        }

        course.name = normalizedName
        course.description = description?.trim()?.takeIf { it.isNotEmpty() }
        course.updatedAt = OffsetDateTime.now(ZoneOffset.UTC)

        return course
    }

    @Transactional
    fun delete(id: UUID): Boolean {
        return courseRepository.deleteById(id)
    }
}