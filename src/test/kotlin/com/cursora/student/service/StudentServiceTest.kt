package com.cursora.student.service

import com.cursora.audit.domain.AuditAction
import com.cursora.audit.domain.AuditEntityType
import com.cursora.audit.service.AuditService
import com.cursora.shared.exception.BusinessException
import com.cursora.student.domain.Student
import com.cursora.student.repository.StudentRepository
import io.mockk.every
import io.mockk.justRun
import io.mockk.mockk
import io.mockk.verify
import org.eclipse.microprofile.jwt.JsonWebToken
import org.junit.jupiter.api.Assertions.*
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.assertThrows
import java.security.Principal
import java.time.OffsetDateTime
import java.util.UUID

class StudentServiceTest {

    private lateinit var repository: StudentRepository
    private lateinit var service: StudentService

    private lateinit var student: Student

    private lateinit var auditService: AuditService
    private lateinit var jwt: JsonWebToken

    @BeforeEach
    fun setUp() {
        repository = mockk()
        auditService = mockk(relaxed = true)
        jwt = mockk()
        every { jwt.getClaim<String>("https://cursora.local/name") } returns "coordinator-test"

        service = StudentService(repository, auditService, jwt)

        student = Student(
            id = UUID.randomUUID(),
            name = "John Doe",
            email = "john@email.com",
            createdAt = OffsetDateTime.now(),
            updatedAt = OffsetDateTime.now()
        )
    }

    @Test
    fun `should create student successfully and audit`() {
        every { repository.existsByEmail("john@email.com") } returns false
        justRun { repository.persist(any<Student>()) }

        val result = service.create(
            name = " John Doe ",
            email = " JOHN@EMAIL.COM "
        )

        assertEquals("John Doe", result.name)
        assertEquals("john@email.com", result.email)
        assertNotNull(result.id)

        verify(exactly = 1) {
            repository.persist(any<Student>())
        }

        verify(exactly = 1) {
            auditService.register(
                entityType = AuditEntityType.STUDENT,
                entityId = result.id,
                description = "John Doe",
                action = AuditAction.CREATE,
                userId = "coordinator-test"
            )
        }
    }

    @Test
    fun `should reject blank student name`() {
        val exception = assertThrows<BusinessException> {
            service.create("", "john@email.com")
        }

        assertEquals(
            "Student name cannot be blank",
            exception.message
        )
    }

    @Test
    fun `should reject blank student email`() {
        val exception = assertThrows<BusinessException> {
            service.create("John Doe", " ")
        }

        assertEquals(
            "Student email cannot be blank",
            exception.message
        )
    }

    @Test
    fun `should reject duplicated email`() {
        every {
            repository.existsByEmail("john@email.com")
        } returns true

        val exception = assertThrows<BusinessException> {
            service.create("John Doe", "john@email.com")
        }

        assertEquals("Email is already registered", exception.message)
    }

    @Test
    fun `should return all students`() {
        every { repository.listAll() } returns listOf(student)

        val result = service.findAll()

        assertEquals(1, result.size)
        assertEquals(student.id, result.first().id)
    }

    @Test
    fun `should return student by id`() {
        every { repository.findById(student.id) } returns student

        val result = service.findById(student.id)

        assertNotNull(result)
        assertEquals(student.id, result?.id)
    }

    @Test
    fun `should return null when student does not exist`() {
        val id = UUID.randomUUID()

        every { repository.findById(id) } returns null

        val result = service.findById(id)

        assertNull(result)
    }

    @Test
    fun `should update student and audit successfully`() {
        every { repository.findById(student.id) } returns student
        every {
            repository.existsByEmail("new@email.com", student.id)
        } returns false

        val result = service.update(
            id = student.id,
            name = "Jane Doe",
            email = "NEW@EMAIL.COM"
        )

        assertNotNull(result)
        assertEquals("Jane Doe", result?.name)
        assertEquals("new@email.com", result?.email)

        verify(exactly = 1) {
            auditService.register(
                entityType = AuditEntityType.STUDENT,
                entityId = student.id,
                description = "Jane Doe",
                action = AuditAction.UPDATE,
                userId = "coordinator-test"
            )
        }
    }

    @Test
    fun `should return null when updating nonexistent student`() {
        val id = UUID.randomUUID()

        every { repository.findById(id) } returns null

        val result = service.update(
            id = id,
            name = "Jane Doe",
            email = "jane@email.com"
        )

        assertNull(result)
    }

    @Test
    fun `should reject duplicated email during update`() {
        every { repository.findById(student.id) } returns student
        every {
            repository.existsByEmail("other@email.com", student.id)
        } returns true

        val exception = assertThrows<BusinessException> {
            service.update(
                id = student.id,
                name = "John Doe",
                email = "other@email.com"
            )
        }

        assertEquals("Email is already registered", exception.message)
    }

    @Test
    fun `should delete existing student and audit`() {
        every { repository.deleteById(student.id) } returns true
        every { repository.findById(student.id) } returns student
        every { repository.flush() } returns Unit

        val result = service.delete(student.id)

        assertTrue(result)

        verify(exactly = 1) {
            repository.deleteById(student.id)
        }

        verify(exactly = 1) {
            auditService.register(
                entityType = AuditEntityType.STUDENT,
                entityId = student.id,
                description = student.name,
                action = AuditAction.DELETE,
                userId = "coordinator-test"
            )
        }
    }

    @Test
    fun `should return false when deleting nonexistent student and not audit`() {
        val id = UUID.randomUUID()

        every { repository.findById(id) } returns null
        every { repository.deleteById(id) } returns false
        every { repository.flush() } returns Unit;


        val result = service.delete(id)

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
}
