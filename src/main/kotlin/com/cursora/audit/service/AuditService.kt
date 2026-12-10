package com.cursora.audit.service

import com.cursora.audit.domain.AuditAction
import com.cursora.audit.domain.AuditEntityType
import com.cursora.audit.domain.AuditEvent
import com.cursora.audit.repository.AuditRepository
import jakarta.enterprise.context.ApplicationScoped
import java.time.OffsetDateTime
import java.time.ZoneOffset
import java.util.UUID

@ApplicationScoped
class AuditService(
    private val auditRepository: AuditRepository
) {

    fun register(
        entityType: AuditEntityType,
        entityId: UUID,
        description: String,
        action: AuditAction,
        userId: String? = null
    ) {
        val event = AuditEvent(
            id = UUID.randomUUID(),
            entityType = entityType,
            entityId = entityId,
            description = description,
            action = action,
            timestamp = OffsetDateTime.now(ZoneOffset.UTC),
            userId = userId
        )

        auditRepository.save(event)
    }

    fun findAll(entityTypes: Set<AuditEntityType>): List<AuditEvent> {
        return auditRepository.findAll()
            .filter { it.entityType in entityTypes }
    }
}