package com.cursora.course.controller

import io.quarkus.test.junit.QuarkusTest
import io.restassured.RestAssured.given
import io.quarkus.test.security.TestSecurity
import io.restassured.http.ContentType
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test
import org.hamcrest.Matchers.equalTo
import java.util.UUID

@QuarkusTest
@TestSecurity(
    user = "director",
    roles = [
        "read:courses",
        "create:courses",
        "update:courses",
        "delete:courses"
    ]
)
class CourseControllerTest {

    companion object {
        private const val ENDPOINT = "/api/v1/courses"
    }

    private fun createCourse(): String {
        return given()
            .contentType(ContentType.JSON)
            .body(
                mapOf(
                    "name" to "MedVet",
                    "description" to "MedVet fundamentals"
                )
            )
            .post(ENDPOINT)
            .then()
            .statusCode(201)
            .extract()
            .path("id")
    }

    @Test
    fun `should create course`() {
        val response = given()
            .contentType(ContentType.JSON)
            .body(
                mapOf(
                    "name" to "MedVet",
                    "description" to "MedVet fundamentals"
                )
            )
            .post(ENDPOINT)
            .then()
            .statusCode(201)
            .extract()
            .response()

        assertEquals("MedVet", response.jsonPath().getString("name"))
        assertEquals(
            "MedVet fundamentals",
            response.jsonPath().getString("description")
        )
        assertTrue(response.jsonPath().getString("id").isNotBlank())
    }

    @Test
    fun `should list courses`() {
        val courseId = createCourse()

        val courses = given()
            .get(ENDPOINT)
            .then()
            .statusCode(200)
            .extract()
            .jsonPath()
            .getList<Map<String, Any>>("")

        assertTrue(courses.any {
            it["id"].toString() == courseId
        })
    }

    @Test
    fun `should find course by id`() {
        val courseId = createCourse()

        given()
            .get("$ENDPOINT/$courseId")
            .then()
            .statusCode(200)
            .body("id", equalTo(courseId))
            .body("name", equalTo("MedVet"))
    }

    @Test
    fun `should return 404 when course does not exist`() {
        given()
            .get("$ENDPOINT/${UUID.randomUUID()}")
            .then()
            .statusCode(404)
    }

    @Test
    fun `should update course`() {
        val courseId = createCourse()

        given()
            .contentType(ContentType.JSON)
            .body(
                mapOf(
                    "name" to "MedVet Intermediary",
                    "description" to "Intermediary "
                )
            )
            .put("$ENDPOINT/$courseId")
            .then()
            .statusCode(200)
            .body(
                "name",
                equalTo("MedVet Intermediary")
            )
            .body(
                "description",
                equalTo("Intermediary")
            )
    }

    @Test
    fun `should return 404 when updating nonexistent course`() {
        given()
            .contentType(ContentType.JSON)
            .body(
                mapOf(
                    "name" to "MedVet",
                    "description" to "MedVet desc"
                )
            )
            .put("$ENDPOINT/${UUID.randomUUID()}")
            .then()
            .statusCode(404)
    }

    @Test
    fun `should delete course`() {
        val courseId = createCourse()

        given()
            .delete("$ENDPOINT/$courseId")
            .then()
            .statusCode(204)
    }

    @Test
    fun `should return 404 when deleting nonexistent course`() {
        given()
            .delete("$ENDPOINT/${UUID.randomUUID()}")
            .then()
            .statusCode(404)
    }

    @Test
    fun `should reject blank course name`() {
        given()
            .contentType(ContentType.JSON)
            .body(
                mapOf(
                    "name" to "   ",
                    "description" to "MedVet desc"
                )
            )
            .post(ENDPOINT)
            .then()
            .statusCode(400)
    }

    @Test
    fun `should reject course name longer than 150 characters`() {
        given()
            .contentType(ContentType.JSON)
            .body(
                mapOf(
                    "name" to "A".repeat(151),
                    "description" to "MedVet Description"
                )
            )
            .post(ENDPOINT)
            .then()
            .statusCode(400)
    }

    @Test
    fun `should create course without description`() {
        val response = given()
            .contentType(ContentType.JSON)
            .body(
                mapOf("name" to "Java")
            )
            .post(ENDPOINT)
            .then()
            .statusCode(201)
            .extract()
            .response()

        assertEquals("Java", response.jsonPath().getString("name"))
        assertTrue(response.jsonPath().getString("id").isNotBlank())
    }
}