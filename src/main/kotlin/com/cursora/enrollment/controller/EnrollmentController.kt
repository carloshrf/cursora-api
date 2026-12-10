package com.cursora.enrollment.controller

import com.cursora.enrollment.dto.EnrollmentRequest
import com.cursora.enrollment.dto.EnrollmentResponse
import com.cursora.enrollment.service.EnrollmentService
import jakarta.annotation.security.RolesAllowed
import jakarta.enterprise.context.ApplicationScoped
import jakarta.validation.Valid
import jakarta.ws.rs.DELETE
import jakarta.ws.rs.GET
import jakarta.ws.rs.NotFoundException
import jakarta.ws.rs.POST
import jakarta.ws.rs.Path
import jakarta.ws.rs.PathParam
import jakarta.ws.rs.Produces
import jakarta.ws.rs.Consumes
import jakarta.ws.rs.core.MediaType
import jakarta.ws.rs.core.Response
import java.util.UUID

@Path("/api/v1/enrollments")
@ApplicationScoped
@Consumes(MediaType.APPLICATION_JSON)
@Produces(MediaType.APPLICATION_JSON)
class EnrollmentController(
    private val enrollmentService: EnrollmentService
) {

    @POST
    @RolesAllowed("create:enrollments")
    fun create(@Valid request: EnrollmentRequest): Response {
        val enrollment = enrollmentService.create(
            studentId = request.studentId,
            courseId = request.courseId
        )

        return Response.status(Response.Status.CREATED)
            .entity(EnrollmentResponse.from(enrollment))
            .build()
    }

    @GET
    @Path("/course/{courseId}")
    @RolesAllowed("read:enrollments")
    fun findByCourseId(
        @PathParam("courseId") courseId: UUID
    ): List<EnrollmentResponse> {
        return enrollmentService.findByCourseId(courseId)
            .map(EnrollmentResponse::from)
    }

    @GET
    @Path("/student/{studentId}")
    @RolesAllowed("read:enrollments")
    fun findByStudentId(
        @PathParam("studentId") studentId: UUID
    ): List<EnrollmentResponse> {
        return enrollmentService.findByStudentId(studentId)
            .map(EnrollmentResponse::from)
    }

    @DELETE
    @Path("/{id}")
    @RolesAllowed("delete:enrollments")
    fun delete(@PathParam("id") id: UUID): Response {
        val deleted = enrollmentService.delete(id)

        if (!deleted) {
            throw NotFoundException("Enrollment not found")
        }

        return Response.noContent().build()
    }
}