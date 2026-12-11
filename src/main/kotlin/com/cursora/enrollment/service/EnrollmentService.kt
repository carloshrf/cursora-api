package com.cursora.enrollment.service

import com.cursora.audit.domain.AuditAction
import com.cursora.audit.domain.AuditEntityType
import com.cursora.audit.service.AuditService
import com.cursora.course.repository.CourseRepository
import com.cursora.enrollment.domain.Enrollment
import com.cursora.enrollment.repository.EnrollmentRepository
import com.cursora.shared.exception.BusinessException
import com.cursora.student.repository.StudentRepository
import jakarta.ws.rs.NotFoundException
import jakarta.enterprise.context.ApplicationScoped
import jakarta.transaction.Transactional
import org.eclipse.microprofile.jwt.JsonWebToken
import java.time.OffsetDateTime
import java.time.ZoneOffset
import java.util.UUID

@ApplicationScoped
class EnrollmentService(
    private val enrollmentRepository: EnrollmentRepository,
    private val studentRepository: StudentRepository,
    private val courseRepository: CourseRepository,
    private val auditService: AuditService,
    private val jwt: JsonWebToken
) {

    @Transactional
    fun create(studentId: UUID, courseId: UUID): Enrollment {
        val student = studentRepository.findById(studentId)
            ?: throw NotFoundException("Student not found")

        val course = courseRepository.findById(courseId)
            ?: throw NotFoundException("Course not found")

        if (enrollmentRepository.existsByStudentAndCourse(studentId, courseId)) {
            throw BusinessException("Student is already enrolled in this course")
        }

        val enrollment = Enrollment(
            id = UUID.randomUUID(),
            student = student,
            course = course,
            enrolledAt = OffsetDateTime.now(ZoneOffset.UTC)
        )

        enrollmentRepository.persist(enrollment)

        auditService.register(
            entityType = AuditEntityType.ENROLLMENT,
            entityId = enrollment.id,
            description = "${student.name} - ${course.name}",
            action = AuditAction.CREATE,
            userId = jwt.getClaim<String>("https://cursora.local/name")
        )

        return enrollment
    }

    fun findByCourseId(courseId: UUID): List<Enrollment> {
        return enrollmentRepository.findByCourseId(courseId)
    }

    fun countByCourseId(courseId: UUID): Long {
        return enrollmentRepository.countByCourseId(courseId)
    }

    fun findStudentsByCourseId(courseId: UUID) =
        enrollmentRepository.findByCourseId(courseId).map { it.student }

    fun findByStudentId(studentId: UUID): List<Enrollment> {
        return enrollmentRepository.findByStudentId(studentId)
    }

    @Transactional
    fun delete(id: UUID): Boolean {
        val enrollment = enrollmentRepository.findById(id)
            ?: return false

        val deleted = enrollmentRepository.deleteById(id)

        if (deleted) {
            auditService.register(
                entityType = AuditEntityType.ENROLLMENT,
                entityId = enrollment.id,
                description = "${enrollment.student.name} - ${enrollment.course.name}",
                action = AuditAction.DELETE,
                userId = jwt.getClaim<String>("https://cursora.local/name")
            )
        }

        return deleted
    }
}