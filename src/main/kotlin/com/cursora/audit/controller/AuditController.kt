
package com.cursora.audit.controller

import com.cursora.audit.domain.AuditEntityType
import com.cursora.audit.domain.AuditEvent
import com.cursora.audit.service.AuditService
import io.quarkus.security.identity.SecurityIdentity
import jakarta.annotation.security.RolesAllowed
import jakarta.enterprise.context.ApplicationScoped
import jakarta.ws.rs.GET
import jakarta.ws.rs.Path
import jakarta.ws.rs.Produces
import jakarta.ws.rs.core.MediaType

@Path("/api/v1/audit")
@ApplicationScoped
@Produces(MediaType.APPLICATION_JSON)
class AuditController(
    private val auditService: AuditService,
    private val securityIdentity: SecurityIdentity
) {

    @GET
    @RolesAllowed("read:audit")
    fun findAll(): List<AuditEvent> {
        val allowedTypes = if (securityIdentity.hasRole("read:all-audit")) {
            AuditEntityType.entries.toSet()
        } else {
            setOf(
                AuditEntityType.STUDENT,
                AuditEntityType.ENROLLMENT
            )
        }

        return auditService.findAll(allowedTypes)
    }
}
