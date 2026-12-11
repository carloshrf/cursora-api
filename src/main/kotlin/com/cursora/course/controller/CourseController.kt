package com.cursora.course.controller

import com.cursora.course.dto.CourseRequest
import com.cursora.course.dto.CourseResponse
import com.cursora.course.service.CourseService
import com.cursora.course.dto.CourseListResponse
import com.cursora.student.dto.StudentResponse
import jakarta.annotation.security.RolesAllowed
import jakarta.enterprise.context.ApplicationScoped
import jakarta.validation.Valid
import jakarta.ws.rs.*
import jakarta.ws.rs.core.MediaType
import jakarta.ws.rs.core.Response
import java.util.UUID

@Path("/api/v1/courses")
@ApplicationScoped
@Consumes(MediaType.APPLICATION_JSON)
@Produces(MediaType.APPLICATION_JSON)
class CourseController(
    private val courseService: CourseService
) {

    @POST
    @RolesAllowed("create:courses")
    fun create(@Valid request: CourseRequest): Response {
        val course = courseService.create(
            name = request.name,
            description = request.description
        )

        return Response.status(Response.Status.CREATED)
            .entity(CourseResponse.from(course))
            .build()
    }

    @GET
    @RolesAllowed("read:courses")
    fun findAll(): List<CourseListResponse> {
        return courseService.findAllWithStudentsCount()
    }

    @GET
    @Path("/{id}")
    @RolesAllowed("read:courses")
    fun findById(@PathParam("id") id: UUID): CourseResponse {
        val course = courseService.findById(id)
            ?: throw NotFoundException("Course not found")

        return CourseResponse.from(course)
    }

    @GET
    @Path("/{id}/students")
    @RolesAllowed("read:courses")
    fun findStudentsByCourseId(
        @PathParam("id") id: UUID
    ): List<StudentResponse> {
        return courseService.findStudentsByCourseId(id)
            ?: throw NotFoundException("Course not found")
    }

    @PUT
    @Path("/{id}")
    @RolesAllowed("update:courses")
    fun update(
        @PathParam("id") id: UUID,
        @Valid request: CourseRequest
    ): CourseResponse {
        val course = courseService.update(
            id = id,
            name = request.name,
            description = request.description
        ) ?: throw NotFoundException("Course not found")

        return CourseResponse.from(course)
    }

    @DELETE
    @Path("/{id}")
    @RolesAllowed("delete:courses")
    fun delete(@PathParam("id") id: UUID): Response {
        val deleted = courseService.delete(id)

        if (!deleted) {
            throw NotFoundException("Course not found")
        }

        return Response.noContent().build()
    }
}