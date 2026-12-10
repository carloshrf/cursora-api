package com.cursora.student.controller

import com.cursora.student.dto.StudentRequest
import com.cursora.student.dto.StudentResponse
import com.cursora.student.service.StudentService
import jakarta.annotation.security.RolesAllowed
import jakarta.enterprise.context.ApplicationScoped
import jakarta.validation.Valid
import jakarta.ws.rs.Consumes
import jakarta.ws.rs.DELETE
import jakarta.ws.rs.GET
import jakarta.ws.rs.NotFoundException
import jakarta.ws.rs.POST
import jakarta.ws.rs.PUT
import jakarta.ws.rs.Path
import jakarta.ws.rs.PathParam
import jakarta.ws.rs.Produces
import jakarta.ws.rs.core.MediaType
import jakarta.ws.rs.core.Response
import java.util.UUID

@Path("/api/v1/students")
@ApplicationScoped
@Consumes(MediaType.APPLICATION_JSON)
@Produces(MediaType.APPLICATION_JSON)
class StudentController(
    private val studentService: StudentService
) {

    @POST
    @RolesAllowed("create:students")
    fun create(@Valid request: StudentRequest): Response {
        val student = studentService.create(
            name = request.name,
            email = request.email
        )

        return Response.status(Response.Status.CREATED)
            .entity(StudentResponse.from(student))
            .build()
    }

    @GET
    @RolesAllowed("read:students")
    fun findAll(): List<StudentResponse> {
        return studentService.findAll()
            .map(StudentResponse::from)
    }

    @GET
    @Path("/{id}")
    @RolesAllowed("read:students")
    fun findById(@PathParam("id") id: UUID): Response {
        val student = studentService.findById(id)
            ?: throw NotFoundException("Student not found")

        return Response.ok(StudentResponse.from(student)).build()
    }

    @PUT
    @Path("/{id}")
    @RolesAllowed("update:students")
    fun update(
        @PathParam("id") id: UUID,
        @Valid request: StudentRequest
    ): Response {
        val student = studentService.update(
            id = id,
            name = request.name,
            email = request.email
        ) ?: throw NotFoundException("Student not found")

        return Response.ok(StudentResponse.from(student)).build()
    }

    @DELETE
    @Path("/{id}")
    @RolesAllowed("delete:students")
    fun delete(@PathParam("id") id: UUID): Response {
        val deleted = studentService.delete(id)

        return if (deleted) {
            Response.noContent().build()
        } else {
            Response.status(Response.Status.NOT_FOUND).build()
        }
    }
}
