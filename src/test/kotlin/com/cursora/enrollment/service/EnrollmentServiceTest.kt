package com.cursora.enrollment.service

import com.cursora.audit.domain.AuditAction
import com.cursora.audit.domain.AuditEntityType
import com.cursora.audit.service.AuditService
import com.cursora.course.domain.Course
import com.cursora.course.repository.CourseRepository
import com.cursora.enrollment.domain.Enrollment
import com.cursora.enrollment.repository.EnrollmentRepository
import com.cursora.shared.exception.BusinessException
import com.cursora.student.domain.Student
import com.cursora.student.repository.StudentRepository
import io.mockk.every
import io.mockk.mockk
import io.mockk.verify
import jakarta.ws.rs.NotFoundException
import org.eclipse.microprofile.jwt.JsonWebToken
import org.junit.jupiter.api.Assertions.*
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Test
import java.security.Principal
import java.time.OffsetDateTime
import java.util.UUID

class EnrollmentServiceTest {

    private lateinit var enrollmentRepository: EnrollmentRepository
    private lateinit var studentRepository: StudentRepository
    private lateinit var courseRepository: CourseRepository
    private lateinit var enrollmentService: EnrollmentService
    private lateinit var auditService: AuditService
    private lateinit var jwt: JsonWebToken

    @BeforeEach
    fun setUp() {
        enrollmentRepository = mockk()
        studentRepository = mockk()
        courseRepository = mockk()
        auditService = mockk(relaxed = true)
        jwt = mockk()

        every { jwt.getClaim<String>("https://cursora.local/name") } returns "coordinator-test"

        enrollmentService = EnrollmentService(
            enrollmentRepository,
            studentRepository,
            courseRepository,
            auditService,
            jwt
        )
    }

    @Test
    fun `should create enrollment successfully`() {
        val student = createStudent()
        val course = createCourse()

        every { studentRepository.findById(student.id) } returns student
        every { courseRepository.findById(course.id) } returns course
        every {
            enrollmentRepository.existsByStudentAndCourse(student.id, course.id)
        } returns false
        every { enrollmentRepository.persist(any<Enrollment>()) } returns Unit

        val result = enrollmentService.create(student.id, course.id)

        assertEquals(student.id, result.student.id)
        assertEquals(course.id, result.course.id)
        assertNotNull(result.id)
        assertNotNull(result.enrolledAt)

        verify(exactly = 1) {
            enrollmentRepository.persist(any<Enrollment>())
        }

        verify(exactly = 1) {
            auditService.register(
                entityType = AuditEntityType.ENROLLMENT,
                entityId = result.id,
                description = "${student.name} - ${course.name}",
                action = AuditAction.CREATE,
                userId = "coordinator-test"
            )
        }
    }

    @Test
    fun `should reject enrollment when student does not exist`() {
        val studentId = UUID.randomUUID()
        val courseId = UUID.randomUUID()

        every { studentRepository.findById(studentId) } returns null

        val exception = assertThrows(NotFoundException::class.java) {
            enrollmentService.create(studentId, courseId)
        }

        assertEquals("Student not found", exception.message)

        verify(exactly = 0) {
            enrollmentRepository.persist(any<Enrollment>())
        }
    }

    @Test
    fun `should reject enrollment when course does not exist`() {
        val student = createStudent()
        val courseId = UUID.randomUUID()

        every { studentRepository.findById(student.id) } returns student
        every { courseRepository.findById(courseId) } returns null

        val exception = assertThrows(NotFoundException::class.java) {
            enrollmentService.create(student.id, courseId)
        }

        assertEquals("Course not found", exception.message)

        verify(exactly = 0) {
            enrollmentRepository.persist(any<Enrollment>())
        }
    }

    @Test
    fun `should reject duplicate enrollment`() {
        val student = createStudent()
        val course = createCourse()

        every { studentRepository.findById(student.id) } returns student
        every { courseRepository.findById(course.id) } returns course
        every {
            enrollmentRepository.existsByStudentAndCourse(student.id, course.id)
        } returns true

        val exception = assertThrows(BusinessException::class.java) {
            enrollmentService.create(student.id, course.id)
        }

        assertEquals(
            "Student is already enrolled in this course",
            exception.message
        )

        verify(exactly = 0) {
            enrollmentRepository.persist(any<Enrollment>())
        }
    }

    @Test
    fun `should find enrollments by course id`() {
        val courseId = UUID.randomUUID()
        val enrollments = listOf(createEnrollment())

        every {
            enrollmentRepository.findByCourseId(courseId)
        } returns enrollments

        val result = enrollmentService.findByCourseId(courseId)

        assertEquals(enrollments, result)
    }

    @Test
    fun `should find enrollments by student id`() {
        val studentId = UUID.randomUUID()
        val enrollments = listOf(createEnrollment())

        every {
            enrollmentRepository.findByStudentId(studentId)
        } returns enrollments

        val result = enrollmentService.findByStudentId(studentId)

        assertEquals(enrollments, result)
    }

    @Test
    fun `should delete enrollment successfully`() {
        val enrollment = createEnrollment()
        val id = enrollment.id

        every {
            enrollmentRepository.deleteById(id)
        } returns true
        every {
            enrollmentRepository.findById(id)
        } returns enrollment

        val result = enrollmentService.delete(id)

        assertTrue(result)

        verify(exactly = 1) {
            auditService.register(
                entityType = AuditEntityType.ENROLLMENT,
                entityId = id,
                description = "${enrollment.student.name} - ${enrollment.course.name}",
                action = AuditAction.DELETE,
                userId = "coordinator-test"
            )
        }
    }

    @Test
    fun `should return false when enrollment does not exist`() {
        val enrollmentId = UUID.randomUUID()

        every {
            enrollmentRepository.deleteById(enrollmentId)
        } returns false
        every {
            enrollmentRepository.findById(enrollmentId)
        } returns null

        val result = enrollmentService.delete(enrollmentId)

        assertFalse(result)

        verify(exactly = 0) {
            auditService.register(
                entityType = any(),
                entityId = any(),
                description = any(),
                action = any(),
                userId = any()
            )
        }
    }

    private fun createStudent(): Student {
        val now = OffsetDateTime.now()

        return Student(
            id = UUID.randomUUID(),
            name = "João Silva",
            email = "joao-${UUID.randomUUID()}@example.com",
            createdAt = now,
            updatedAt = now
        )
    }

    private fun createCourse(): Course {
        val now = OffsetDateTime.now()

        return Course(
            id = UUID.randomUUID(),
            name = "MedVet",
            description = "MedVet fundamentals",
            createdAt = now,
            updatedAt = now
        )
    }

    private fun createEnrollment(): Enrollment {
        return Enrollment(
            id = UUID.randomUUID(),
            student = createStudent(),
            course = createCourse(),
            enrolledAt = OffsetDateTime.now()
        )
    }
}