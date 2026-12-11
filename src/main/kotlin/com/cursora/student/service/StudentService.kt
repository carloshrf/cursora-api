package com.cursora.student.service

import com.cursora.student.domain.Student
import com.cursora.shared.exception.BusinessException
import com.cursora.student.repository.StudentRepository
import com.cursora.audit.domain.AuditAction
import com.cursora.audit.domain.AuditEntityType
import com.cursora.audit.service.AuditService
import org.eclipse.microprofile.jwt.JsonWebToken
import jakarta.enterprise.context.ApplicationScoped
import jakarta.transaction.Transactional
import java.time.OffsetDateTime
import java.time.ZoneOffset
import java.util.UUID

@ApplicationScoped
class StudentService(
    private val studentRepository: StudentRepository,
    private val auditService: AuditService,
    private val jwt: JsonWebToken
) {

    @Transactional
    fun create(name: String, email: String): Student {
        val normalizedName = name.trim()
        val normalizedEmail = email.trim().lowercase()

        if (normalizedName.isBlank()) {
            throw BusinessException("Student name cannot be blank")
        }

        if (normalizedEmail.isBlank()) {
            throw BusinessException("Student email cannot be blank")
        }

        if (studentRepository.existsByEmail(normalizedEmail)) {
            throw BusinessException("Email is already registered")
        }

        val now = OffsetDateTime.now(ZoneOffset.UTC)

        val student = Student(
            id = UUID.randomUUID(),
            name = normalizedName,
            email = normalizedEmail,
            createdAt = now,
            updatedAt = now
        )

        studentRepository.persist(student)

        auditService.register(
            entityType = AuditEntityType.STUDENT,
            entityId = student.id,
            description = student.name,
            action = AuditAction.CREATE,
            userId = jwt.getClaim<String>("https://cursora.local/name")
        )

        return student
    }

    fun findAll(): List<Student> {
        return studentRepository.listAll()
    }

    fun findById(id: UUID): Student? {
        return studentRepository.findById(id)
    }

    @Transactional
    fun update(id: UUID, name: String, email: String): Student? {
        val student = studentRepository.findById(id) ?: return null

        val normalizedName = name.trim()
        val normalizedEmail = email.trim().lowercase()

        if (normalizedName.isBlank()) {
            throw BusinessException("Student name cannot be blank")
        }

        if (normalizedEmail.isBlank()) {
            throw BusinessException("Student email cannot be blank")
        }

        if (studentRepository.existsByEmail(normalizedEmail, id)) {
            throw BusinessException("Email is already registered")
        }

        student.name = normalizedName
        student.email = normalizedEmail
        student.updatedAt = OffsetDateTime.now(ZoneOffset.UTC)

        auditService.register(
            entityType = AuditEntityType.STUDENT,
            entityId = student.id,
            description = student.name,
            action = AuditAction.UPDATE,
            userId = jwt.getClaim<String>("https://cursora.local/name")
        )

        return student
    }

    @Transactional
    fun delete(id: UUID): Boolean {
        val student = studentRepository.findById(id);

        val deleted = studentRepository.deleteById(id)

        studentRepository.flush();

        if (deleted && student != null) {
            auditService.register(
                entityType = AuditEntityType.STUDENT,
                entityId = student.id,
                description = student.name,
                action = AuditAction.DELETE,
                userId = jwt.getClaim<String>("https://cursora.local/name")
            )
        }

        return deleted;
    }

}
