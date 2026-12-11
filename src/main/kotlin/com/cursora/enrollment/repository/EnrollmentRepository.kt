package com.cursora.enrollment.repository

import com.cursora.enrollment.domain.Enrollment
import io.quarkus.hibernate.orm.panache.kotlin.PanacheRepositoryBase
import jakarta.enterprise.context.ApplicationScoped
import java.util.UUID

@ApplicationScoped
class EnrollmentRepository : PanacheRepositoryBase<Enrollment, UUID> {

    fun existsByStudentAndCourse(
        studentId: UUID,
        courseId: UUID
    ): Boolean {
        return count(
            "student.id = ?1 and course.id = ?2",
            studentId,
            courseId
        ) > 0
    }

    fun findByCourseId(courseId: UUID): List<Enrollment> {
        return list("course.id", courseId)
    }

    fun findByStudentId(studentId: UUID): List<Enrollment> {
        return list("student.id", studentId)
    }

    fun countByCourseId(courseId: UUID): Long {
        return count("course.id", courseId)
    }
}