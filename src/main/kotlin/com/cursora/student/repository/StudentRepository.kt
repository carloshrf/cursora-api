package com.cursora.student.repository

import com.cursora.student.domain.Student
import io.quarkus.hibernate.orm.panache.kotlin.PanacheRepositoryBase
import jakarta.enterprise.context.ApplicationScoped
import java.util.UUID

@ApplicationScoped
class StudentRepository : PanacheRepositoryBase<Student, UUID> {
    fun existsByEmail(email: String, excludingId: UUID? = null): Boolean {
        return if (excludingId == null) {
            count("lower(email) = ?1", email.lowercase()) > 0
        } else {
            count(
                "lower(email) = ?1 and id <> ?2",
                email.lowercase(),
                excludingId
            ) > 0
        }
    }
}
