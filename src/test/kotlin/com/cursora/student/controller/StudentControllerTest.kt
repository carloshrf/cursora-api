package com.cursora.student.controller

import org.junit.jupiter.api.Assertions.assertTrue
import io.quarkus.test.junit.QuarkusTest
import io.quarkus.test.security.TestSecurity
import io.restassured.RestAssured.given
import io.restassured.http.ContentType
import org.hamcrest.Matchers.*
import org.junit.jupiter.api.Test
import java.util.UUID

@QuarkusTest
@TestSecurity(
    user = "coordinator",
    roles = [
        "read:students",
        "create:students",
        "update:students",
        "delete:students"
    ]
)
class StudentControllerTest {

    companion object {
        private const val ENDPOINT = "/api/v1/students"
    }

    private fun createStudent(
        name: String = "John Doe",
        email: String = "${UUID.randomUUID()}@email.com"
    ): String {
        return given()
            .contentType(ContentType.JSON)
            .body(
                mapOf(
                    "name" to name,
                    "email" to email
                )
            )
            .post(ENDPOINT)
            .then()
            .statusCode(201)
            .extract()
            .path("id")
    }

    @Test
    fun `should create student`() {
        given()
            .contentType(ContentType.JSON)
            .body(
                mapOf(
                    "name" to "John Doe",
                    "email" to "john-${UUID.randomUUID()}@email.com"
                )
            )
            .post(ENDPOINT)
            .then()
            .statusCode(201)
            .body("id", notNullValue())
            .body("name", equalTo("John Doe"))
    }

    @Test
    fun `should list students`() {
        createStudent()

        val students = given()
            .get(ENDPOINT)
            .then()
            .statusCode(200)
            .extract()
            .jsonPath()
            .getList<Map<String, Any>>("$")

        assertTrue(students.isNotEmpty(), "Student list should not be empty")
    }

    @Test
    fun `should find student by id`() {
        val id = createStudent()

        given()
            .get("$ENDPOINT/$id")
            .then()
            .statusCode(200)
            .body("id", equalTo(id))
    }

    @Test
    fun `should return 404 when student does not exist`() {
        given()
            .get("$ENDPOINT/${UUID.randomUUID()}")
            .then()
            .statusCode(404)
    }

    @Test
    fun `should update student`() {
        val id = createStudent()

        given()
            .contentType(ContentType.JSON)
            .body(
                mapOf(
                    "name" to "Jane Doe",
                    "email" to "jane-${UUID.randomUUID()}@email.com"
                )
            )
            .put("$ENDPOINT/$id")
            .then()
            .statusCode(200)
            .body("name", equalTo("Jane Doe"))
    }

    @Test
    fun `should return 404 when updating nonexistent student`() {
        given()
            .contentType(ContentType.JSON)
            .body(
                mapOf(
                    "name" to "Jane Doe",
                    "email" to "jane@email.com"
                )
            )
            .put("$ENDPOINT/${UUID.randomUUID()}")
            .then()
            .statusCode(404)
    }

    @Test
    fun `should delete student`() {
        val id = createStudent()

        given()
            .delete("$ENDPOINT/$id")
            .then()
            .statusCode(204)
    }

    @Test
    fun `should return 404 when deleting nonexistent student`() {
        given()
            .delete("$ENDPOINT/${UUID.randomUUID()}")
            .then()
            .statusCode(404)
    }

    @Test
    fun `should reject blank student name`() {
        given()
            .contentType(ContentType.JSON)
            .body(
                mapOf(
                    "name" to "",
                    "email" to "john@email.com"
                )
            )
            .post(ENDPOINT)
            .then()
            .statusCode(400)
    }

    @Test
    fun `should reject invalid email`() {
        given()
            .contentType(ContentType.JSON)
            .body(
                mapOf(
                    "name" to "John Doe",
                    "email" to "invalid-email"
                )
            )
            .post(ENDPOINT)
            .then()
            .statusCode(400)
    }

    @Test
    fun `should reject duplicate email`() {
        val email = "duplicate-${UUID.randomUUID()}@email.com"

        createStudent(email = email)

        given()
            .contentType(ContentType.JSON)
            .body(
                mapOf(
                    "name" to "Another Student",
                    "email" to email
                )
            )
            .post(ENDPOINT)
            .then()
            .statusCode(409)
    }
}
