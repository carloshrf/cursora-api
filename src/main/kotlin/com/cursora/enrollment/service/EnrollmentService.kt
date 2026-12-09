package com.cursora.enrollment.service

import com.cursora.course.repository.CourseRepository
import com.cursora.enrollment.domain.Enrollment
import com.cursora.enrollment.repository.EnrollmentRepository
import com.cursora.shared.exception.BusinessException
import com.cursora.student.repository.StudentRepository
import jakarta.ws.rs.NotFoundException
import jakarta.enterprise.context.ApplicationScoped
import jakarta.transaction.Transactional
import java.time.OffsetDateTime
import java.time.ZoneOffset
import java.util.UUID

@ApplicationScoped
class EnrollmentService(
    private val enrollmentRepository: EnrollmentRepository,
    private val studentRepository: StudentRepository,
    private val courseRepository: CourseRepository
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

        return enrollment
    }

    fun findByCourseId(courseId: UUID): List<Enrollment> {
        return enrollmentRepository.findByCourseId(courseId)
    }

    fun findByStudentId(studentId: UUID): List<Enrollment> {
        return enrollmentRepository.findByStudentId(studentId)
    }

    @Transactional
    fun delete(id: UUID): Boolean {
        return enrollmentRepository.deleteById(id)
    }
}