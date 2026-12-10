package com.cursora.audit.service

import com.cursora.audit.domain.AuditAction
import com.cursora.audit.domain.AuditEntityType
import com.cursora.audit.repository.AuditRepository
import io.mockk.every
import io.mockk.mockk
import io.mockk.slot
import io.mockk.verify
import org.junit.jupiter.api.Assertions.*
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Test
import java.util.UUID

class AuditServiceTest {

    private lateinit var auditRepository: AuditRepository
    private lateinit var auditService: AuditService

    @BeforeEach
    fun setUp() {
        auditRepository = mockk()
        auditService = AuditService(auditRepository)
    }

    @Test
    fun `should register audit event successfully`() {
        val entityId = UUID.randomUUID()
        val eventSlot = slot<com.cursora.audit.domain.AuditEvent>()

        every { auditRepository.save(capture(eventSlot)) } returns Unit

        auditService.register(
            entityType = AuditEntityType.STUDENT,
            entityId = entityId,
            description = "Wesley Barros",
            action = AuditAction.CREATE
        )

        verify(exactly = 1) {
            auditRepository.save(any())
        }

        val event = eventSlot.captured

        assertNotNull(event.id)
        assertEquals(AuditEntityType.STUDENT, event.entityType)
        assertEquals(entityId, event.entityId)
        assertEquals("Wesley Barros", event.description)
        assertEquals(AuditAction.CREATE, event.action)
        assertNotNull(event.timestamp)
        assertNull(event.userId)
    }

    @Test
    fun `should register audit event with user id`() {
        val eventSlot = slot<com.cursora.audit.domain.AuditEvent>()

        every { auditRepository.save(capture(eventSlot)) } returns Unit

        auditService.register(
            entityType = AuditEntityType.COURSE,
            entityId = UUID.randomUUID(),
            description = "Medicina Veterinária",
            action = AuditAction.CREATE,
            userId = "auth0|123456"
        )

        assertEquals("auth0|123456", eventSlot.captured.userId)
    }
}