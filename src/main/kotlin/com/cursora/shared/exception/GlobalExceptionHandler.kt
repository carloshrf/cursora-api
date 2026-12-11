package com.cursora.shared.exception

import jakarta.validation.ConstraintViolationException
import jakarta.ws.rs.BadRequestException
import jakarta.ws.rs.NotFoundException
import jakarta.ws.rs.core.Context
import jakarta.ws.rs.core.Response
import jakarta.ws.rs.core.UriInfo
import jakarta.ws.rs.ext.ExceptionMapper
import jakarta.ws.rs.ext.Provider
import jakarta.persistence.PersistenceException
import java.sql.SQLException
import org.hibernate.exception.ConstraintViolationException as HibernateConstraintViolationException

@Provider
class GlobalExceptionHandler(
    @Context private val uriInfo: UriInfo
) : ExceptionMapper<Throwable> {
    private fun hasForeignKeyViolation(exception: Throwable): Boolean {
        var cause: Throwable? = exception

        while (cause != null) {
            if (cause is HibernateConstraintViolationException) {
                var sqlException: SQLException? = cause.sqlException

                while (sqlException != null) {
                    if (sqlException.sqlState == "23503") {
                        return true
                    }

                    sqlException = sqlException.nextException
                }
            }

            if (cause is SQLException) {
                var sqlException: SQLException? = cause

                while (sqlException != null) {
                    if (sqlException.sqlState == "23503") {
                        return true
                    }

                    sqlException = sqlException.nextException
                }
            }

            cause = cause.cause
        }

        return false
    }

    override fun toResponse(exception: Throwable): Response {
        val (status, error, message) = when {
            hasForeignKeyViolation(exception) -> Triple(
                409,
                "Conflict",
                "Não é possível excluir este registro porque existem matrículas vinculadas."
            )

            exception is PersistenceException -> Triple(
                500,
                "Internal Server Error",
                "An unexpected error occurred"
            )

            exception is BusinessException -> Triple(
                409,
                "Conflict",
                exception.message ?: "Business rule violation"
            )

            exception is ConstraintViolationException -> Triple(
                400,
                "Bad Request",
                exception.constraintViolations
                    .joinToString("; ") { it.message }
            )

            exception is BadRequestException -> Triple(
                400,
                "Bad Request",
                "Invalid request"
            )

            exception is NotFoundException -> Triple(
                404,
                "Not Found",
                exception.message ?: "Resource not found"
            )

            else -> Triple(
                500,
                "Internal Server Error",
                "An unexpected error occurred"
            )
        }

        val body = ApiError(
            status = status,
            error = error,
            message = message,
            path = uriInfo.path
        )

        return Response.status(status)
            .entity(body)
            .build()
    }
}