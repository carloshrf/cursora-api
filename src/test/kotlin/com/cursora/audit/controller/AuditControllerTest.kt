package com.cursora.audit.controller

import com.cursora.audit.domain.AuditAction
import com.cursora.audit.domain.AuditEntityType
import com.cursora.audit.domain.AuditEvent
import com.cursora.audit.repository.AuditRepository
import io.quarkus.test.junit.QuarkusTest
import io.quarkus.test.security.TestSecurity
import io.restassured.RestAssured.given
import jakarta.inject.Inject
import org.junit.jupiter.api.Test
import java.time.OffsetDateTime
import java.time.ZoneOffset
import java.util.UUID

@QuarkusTest
class AuditControllerTest {

    @Inject
    lateinit var auditRepository: AuditRepository

    private fun createEvent(entityType: AuditEntityType): AuditEvent {
        val event = AuditEvent(
            id = UUID.randomUUID(),
            entityType = entityType,
            entityId = UUID.randomUUID(),
            description = "Test event",
            action = AuditAction.CREATE,
            timestamp = OffsetDateTime.now(ZoneOffset.UTC),
            userId = null
        )

        auditRepository.save(event)
        return event
    }

    @Test
    @TestSecurity(user = "coordinator", roles = ["read:audit"])
    fun `coordinator should only see student and enrollment events`() {
        val studentEvent = createEvent(AuditEntityType.STUDENT)
        val enrollmentEvent = createEvent(AuditEntityType.ENROLLMENT)
        val courseEvent = createEvent(AuditEntityType.COURSE)

        given()
            .`when`()
            .get("/api/v1/audit")
            .then()
            .statusCode(200)
            .body("id", org.hamcrest.Matchers.hasItem(studentEvent.id.toString()))
            .body("id", org.hamcrest.Matchers.hasItem(enrollmentEvent.id.toString()))
            .body("id", org.hamcrest.Matchers.not(
                org.hamcrest.Matchers.hasItem(courseEvent.id.toString())
            ))
    }

    @Test
    @TestSecurity(
        user = "director",
        roles = ["read:audit", "read:all-audit"]
    )
    fun `director should see all audit events`() {
        val studentEvent = createEvent(AuditEntityType.STUDENT)
        val enrollmentEvent = createEvent(AuditEntityType.ENROLLMENT)
        val courseEvent = createEvent(AuditEntityType.COURSE)

        given()
            .`when`()
            .get("/api/v1/audit")
            .then()
            .statusCode(200)
            .body("id", org.hamcrest.Matchers.hasItem(studentEvent.id.toString()))
            .body("id", org.hamcrest.Matchers.hasItem(enrollmentEvent.id.toString()))
            .body("id", org.hamcrest.Matchers.hasItem(courseEvent.id.toString()))
    }

    @Test
    @TestSecurity(user = "unauthorized")
    fun `user without audit permission should receive forbidden`() {
        given()
            .`when`()
            .get("/api/v1/audit")
            .then()
            .statusCode(403)
    }
}
