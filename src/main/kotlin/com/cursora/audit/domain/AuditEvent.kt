package com.cursora.audit.domain

import java.time.OffsetDateTime
import java.util.UUID

data class AuditEvent(
    val id: UUID,
    val entityType: AuditEntityType,
    val entityId: UUID,
    val description: String,
    val action: AuditAction,
    val timestamp: OffsetDateTime,
    val userId: String?
)