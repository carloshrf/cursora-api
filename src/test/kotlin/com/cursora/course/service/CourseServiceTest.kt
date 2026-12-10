package com.cursora.course.service

import com.cursora.audit.domain.AuditAction
import com.cursora.audit.domain.AuditEntityType
import com.cursora.audit.service.AuditService
import com.cursora.course.domain.Course
import com.cursora.course.repository.CourseRepository
import com.cursora.shared.exception.BusinessException
import io.mockk.every
import io.mockk.mockk
import io.mockk.verify
import io.quarkus.security.identity.SecurityIdentity
import org.eclipse.microprofile.jwt.JsonWebToken
import org.junit.jupiter.api.Assertions.*
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Test
import java.security.Principal
import java.util.UUID

class CourseServiceTest {

    private lateinit var courseRepository: CourseRepository
    private lateinit var courseService: CourseService
    private lateinit var auditService: AuditService
    private lateinit var jwt: JsonWebToken

    @BeforeEach
    fun setUp() {
        courseRepository = mockk()
        auditService = mockk(relaxed = true)
        jwt = mockk()
        every { jwt.getClaim<String>("https://cursora.local/name") } returns "coordinator-test"

        courseService = CourseService(courseRepository, auditService, jwt)
    }

    @Test
    fun `should create course and audit successfully`() {
        every { courseRepository.persist(any<Course>()) } returns Unit

        val course = courseService.create(
            name = "MedVet",
            description = "MedVet fundamentals"
        )

        assertEquals("MedVet", course.name)
        assertEquals("MedVet fundamentals", course.description)
        assertNotNull(course.id)
        assertEquals(course.createdAt, course.updatedAt)

        verify(exactly = 1) {
            courseRepository.persist(any<Course>())
        }

        verify(exactly = 1) {
            auditService.register(
                entityType = AuditEntityType.COURSE,
                entityId = course.id,
                description = course.name,
                action = AuditAction.CREATE,
                userId = "coordinator-test"
            )
        }
    }

    @Test
    fun `should reject blank course name`() {
        val exception = assertThrows(BusinessException::class.java) {
            courseService.create(
                name = "   ",
                description = null
            )
        }

        assertEquals("Course name cannot be blank", exception.message)

        verify(exactly = 0) {
            courseRepository.persist(any<Course>())
        }
    }

    @Test
    fun `should list all courses`() {
        val courses = listOf(
            createCourse("MedVet"),
            createCourse("Java")
        )

        every { courseRepository.listAll() } returns courses

        val result = courseService.findAll()

        assertEquals(2, result.size)
        assertEquals(courses, result)
    }

    @Test
    fun `should find course by id`() {
        val course = createCourse("MedVet")

        every { courseRepository.findById(course.id) } returns course

        val result = courseService.findById(course.id)

        assertNotNull(result)
        assertEquals(course.id, result?.id)
    }

    @Test
    fun `should return null when course does not exist`() {
        val id = UUID.randomUUID()

        every { courseRepository.findById(id) } returns null

        val result = courseService.findById(id)

        assertNull(result)
    }

    @Test
    fun `should update course and audit successfully`() {
        val course = createCourse("MedVet")

        every { courseRepository.findById(course.id) } returns course

        val result = courseService.update(
            id = course.id,
            name = "Advanced MedVet",
            description = "Advanced topics"
        )

        assertNotNull(result)
        assertEquals("Advanced MedVet", result?.name)
        assertEquals("Advanced topics", result?.description)

        verify(exactly = 1) {
            auditService.register(
                entityType = AuditEntityType.COURSE,
                entityId = course.id,
                description = "Advanced MedVet",
                action = AuditAction.UPDATE,
                userId = "coordinator-test"
            )
        }
    }

    @Test
    fun `should reject blank name when updating course`() {
        val course = createCourse("MedVet")

        every { courseRepository.findById(course.id) } returns course

        val exception = assertThrows(BusinessException::class.java) {
            courseService.update(
                id = course.id,
                name = " ",
                description = null
            )
        }

        assertEquals("Course name cannot be blank", exception.message)
    }

    @Test
    fun `should return null when updating non existent course`() {
        val id = UUID.randomUUID()

        every { courseRepository.findById(id) } returns null

        val result = courseService.update(
            id = id,
            name = "MedVet",
            description = null
        )

        assertNull(result)
    }

    @Test
    fun `should delete course successfully`() {
        val course = createCourse("MedVet")
        val id = course.id

        every { courseRepository.deleteById(id) } returns true
        every { courseRepository.findById(id) } returns course

        val result = courseService.delete(id)

        assertTrue(result)
        verify(exactly = 1) {
            courseRepository.deleteById(id)
        }

        verify(exactly = 1) {
            auditService.register(
                entityType = AuditEntityType.COURSE,
                entityId = id,
                description = course.name,
                action = AuditAction.DELETE,
                userId = "coordinator-test"
            )
        }
    }

    @Test
    fun `should return false and do not audit when deleting non existent course`() {
        val id = UUID.randomUUID()

        every { courseRepository.deleteById(id) } returns false
        every { courseRepository.findById(id) } returns null

        val result = courseService.delete(id)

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

    private fun createCourse(name: String): Course {
        return Course(
            id = UUID.randomUUID(),
            name = name,
            description = null,
            createdAt = java.time.OffsetDateTime.now(),
            updatedAt = java.time.OffsetDateTime.now()
        )
    }
}