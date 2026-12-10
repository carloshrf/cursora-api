package com.cursora.audit.repository

import com.cursora.audit.domain.AuditAction
import com.cursora.audit.domain.AuditEntityType
import com.cursora.audit.domain.AuditEvent
import io.quarkus.test.junit.QuarkusTest
import io.quarkus.redis.datasource.RedisDataSource
import jakarta.inject.Inject
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test
import java.time.OffsetDateTime
import java.time.ZoneOffset
import java.util.UUID

@QuarkusTest
class AuditRepositoryTest {

    @Inject
    lateinit var auditRepository: AuditRepository

    @Inject
    lateinit var redisDataSource: RedisDataSource

    @Test
    fun `should save audit event in redis`() {

        val event = AuditEvent(
            id = UUID.randomUUID(),
            entityType = AuditEntityType.STUDENT,
            entityId = UUID.randomUUID(),
            description = "Wesley Barros",
            action = AuditAction.CREATE,
            timestamp = OffsetDateTime.now(ZoneOffset.UTC),
            userId = null
        )

        auditRepository.save(event)

        val events = redisDataSource
            .list(String::class.java)
            .lrange("cursora:audit", 0, -1)

        val savedEvent = events.last()

        assertTrue(savedEvent.contains(event.id.toString()))
        assertTrue(savedEvent.contains("STUDENT"))
        assertTrue(savedEvent.contains("Wesley Barros"))
        assertTrue(savedEvent.contains("CREATE"))
    }

    @Test
    fun `should retrieve audit events`() {
        val event = AuditEvent(
            id = UUID.randomUUID(),
            entityType = AuditEntityType.STUDENT,
            entityId = UUID.randomUUID(),
            description = "Cacique Caique",
            action = AuditAction.CREATE,
            timestamp = OffsetDateTime.now(ZoneOffset.UTC),
            userId = null
        )

        auditRepository.save(event)

        val result = auditRepository.findAll()

        assertTrue(result.any { it.id == event.id })
    }
}