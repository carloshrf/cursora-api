package com.cursora.course.service

import com.cursora.audit.domain.AuditAction
import com.cursora.audit.domain.AuditEntityType
import com.cursora.audit.service.AuditService
import com.cursora.course.domain.Course
import com.cursora.course.repository.CourseRepository
import com.cursora.shared.exception.BusinessException
import com.cursora.course.dto.CourseListResponse
import com.cursora.enrollment.service.EnrollmentService
import com.cursora.student.dto.StudentResponse
import jakarta.enterprise.context.ApplicationScoped
import jakarta.transaction.Transactional
import org.eclipse.microprofile.jwt.JsonWebToken
import java.time.OffsetDateTime
import java.time.ZoneOffset
import java.util.UUID

@ApplicationScoped
class CourseService(
    private val courseRepository: CourseRepository,
    private val auditService: AuditService,
    private val jwt: JsonWebToken,
    private val enrollmentService: EnrollmentService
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

        auditService.register(
            entityType = AuditEntityType.COURSE,
            entityId = course.id,
            description = course.name,
            action = AuditAction.CREATE,
            userId = jwt.getClaim<String>("https://cursora.local/name")
        )

        return course
    }

    fun findAll(): List<Course> {
        return courseRepository.listAll()
    }

    fun findById(id: UUID): Course? {
        return courseRepository.findById(id)
    }

    fun findAllWithStudentsCount(): List<CourseListResponse> {
        return courseRepository.listAll().map { course ->
            CourseListResponse.from(
                course,
                enrollmentService.countByCourseId(course.id)
            )
        }
    }

    fun findStudentsByCourseId(courseId: UUID): List<StudentResponse>? {
        val course = courseRepository.findById(courseId)
            ?: return null

        return enrollmentService
            .findStudentsByCourseId(courseId)
            .map(StudentResponse::from)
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

        auditService.register(
            entityType = AuditEntityType.COURSE,
            entityId = course.id,
            description = course.name,
            action = AuditAction.UPDATE,
            userId = jwt.getClaim<String>("https://cursora.local/name")
        )

        return course
    }

    @Transactional
    fun delete(id: UUID): Boolean {
        val course = courseRepository.findById(id) ?: return false

        val deleted = courseRepository.deleteById(id)

        if (!deleted) return false

        courseRepository.flush();

        auditService.register(
            entityType = AuditEntityType.COURSE,
            entityId = course.id,
            description = course.name,
            action = AuditAction.DELETE,
            userId = jwt.getClaim<String>("https://cursora.local/name")
        )

        return deleted
    }
}