package com.cursora.shared.exception

import jakarta.validation.ConstraintViolationException
import jakarta.ws.rs.BadRequestException
import jakarta.ws.rs.NotFoundException
import jakarta.ws.rs.core.Context
import jakarta.ws.rs.core.Response
import jakarta.ws.rs.core.UriInfo
import jakarta.ws.rs.ext.ExceptionMapper
import jakarta.ws.rs.ext.Provider

@Provider
class GlobalExceptionHandler(
    @Context private val uriInfo: UriInfo
) : ExceptionMapper<Throwable> {

    override fun toResponse(exception: Throwable): Response {
        val (status, error, message) = when (exception) {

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