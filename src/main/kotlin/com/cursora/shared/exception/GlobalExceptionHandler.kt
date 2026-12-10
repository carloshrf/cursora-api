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
import org.hibernate.exception.ConstraintViolationException as HibernateConstraintViolationException

@Provider
class GlobalExceptionHandler(
    @Context private val uriInfo: UriInfo
) : ExceptionMapper<Throwable> {

    override fun toResponse(exception: Throwable): Response {
        val (status, error, message) = when (exception) {

            is PersistenceException -> {
                val constraintViolation = generateSequence(exception as Throwable?) { it.cause }
                    .filterIsInstance<HibernateConstraintViolationException>()
                    .firstOrNull()

                if (constraintViolation?.sqlException?.sqlState == "23503") {
                    Triple(
                        409,
                        "Conflict",
                        "Cannot delete resource because it is being used by another resource"
                    )
                } else {
                    Triple(
                        500,
                        "Internal Server Error",
                        "An unexpected error occurred"
                    )
                }
            }

            is BusinessException -> Triple(
                409,
                "Conflict",
                exception.message ?: "Business rule violation"
            )

            is ConstraintViolationException -> Triple(
                400,
                "Bad Request",
                exception.constraintViolations
                    .joinToString("; ") { it.message }
            )

            is BadRequestException -> Triple(
                400,
                "Bad Request",
                "Invalid request"
            )

            is NotFoundException -> Triple(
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