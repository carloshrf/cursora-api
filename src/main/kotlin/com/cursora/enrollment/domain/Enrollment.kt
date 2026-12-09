package com.cursora.enrollment.domain

import jakarta.persistence.Column
import jakarta.persistence.Entity
import jakarta.persistence.Id
import jakarta.persistence.JoinColumn
import jakarta.persistence.ManyToOne
import jakarta.persistence.Table
import java.time.OffsetDateTime
import java.util.UUID
import com.cursora.student.domain.Student
import com.cursora.course.domain.Course

@Entity
@Table(name = "enrollments")
class Enrollment(

    @Id
    @Column(name = "id", nullable = false)
    var id: UUID,

    @ManyToOne(optional = false)
    @JoinColumn(name = "student_id", nullable = false)
    var student: Student,

    @ManyToOne(optional = false)
    @JoinColumn(name = "course_id", nullable = false)
    var course: Course,

    @Column(name = "enrolled_at", nullable = false)
    var enrolledAt: OffsetDateTime
)