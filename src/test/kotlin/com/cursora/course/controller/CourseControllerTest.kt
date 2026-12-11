package com.cursora.course.controller

import io.quarkus.test.junit.QuarkusTest
import io.quarkus.test.security.TestSecurity
import io.restassured.RestAssured.given
import io.restassured.http.ContentType
import jakarta.inject.Inject
import org.hamcrest.Matchers.equalTo
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test
import java.util.UUID
import javax.sql.DataSource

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

    @Inject
    lateinit var dataSource: DataSource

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

    private fun createStudent(): UUID {
        val id = UUID.randomUUID()

        dataSource.connection.use { connection ->
            connection.prepareStatement(
                """
                INSERT INTO students (id, name, email)
                VALUES (?, ?, ?)
                """.trimIndent()
            ).use { statement ->
                statement.setObject(1, id)
                statement.setString(2, "Student ${id.toString().take(8)}")
                statement.setString(3, "${id}@example.com")
                statement.executeUpdate()
            }
        }

        return id
    }

    private fun createEnrollment(studentId: UUID, courseId: String) {
        dataSource.connection.use { connection ->
            connection.prepareStatement(
                """
                INSERT INTO enrollments (id, student_id, course_id)
                VALUES (?, ?, ?)
                """.trimIndent()
            ).use { statement ->
                statement.setObject(1, UUID.randomUUID())
                statement.setObject(2, studentId)
                statement.setObject(3, UUID.fromString(courseId))
                statement.executeUpdate()
            }
        }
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
    fun `should list courses with enrolled students count`() {
        val courseId = createCourse()
        val studentId = createStudent()
        createEnrollment(studentId, courseId)

        val courses = given()
            .get(ENDPOINT)
            .then()
            .statusCode(200)
            .extract()
            .jsonPath()
            .getList<Map<String, Any>>("")

        val course = courses.first { it["id"].toString() == courseId }

        assertEquals(courseId, course["id"].toString())
        assertEquals(1L, (course["studentsCount"] as Number).toLong())
    }

    @Test
    fun `should return zero students count for course without enrollments`() {
        val courseId = createCourse()

        val courses = given()
            .get(ENDPOINT)
            .then()
            .statusCode(200)
            .extract()
            .jsonPath()
            .getList<Map<String, Any>>("")

        val course = courses.first { it["id"].toString() == courseId }

        assertEquals(0L, (course["studentsCount"] as Number).toLong())
    }

    @Test
    fun `should list students enrolled in course`() {
        val courseId = createCourse()
        val firstStudentId = createStudent()
        val secondStudentId = createStudent()

        createEnrollment(firstStudentId, courseId)
        createEnrollment(secondStudentId, courseId)

        val students = given()
            .get("$ENDPOINT/$courseId/students")
            .then()
            .statusCode(200)
            .extract()
            .jsonPath()
            .getList<Map<String, Any>>("")

        assertEquals(2, students.size)
        assertTrue(students.any { it["id"].toString() == firstStudentId.toString() })
        assertTrue(students.any { it["id"].toString() == secondStudentId.toString() })
        assertTrue(students.all { it["name"] != null && it["email"] != null })
    }

    @Test
    fun `should return empty student list when course has no enrollments`() {
        val courseId = createCourse()

        given()
            .get("$ENDPOINT/$courseId/students")
            .then()
            .statusCode(200)
            .body("size()", equalTo(0))
    }

    @Test
    fun `should return 404 when listing students for nonexistent course`() {
        given()
            .get("$ENDPOINT/${UUID.randomUUID()}/students")
            .then()
            .statusCode(404)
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
            .body("name", equalTo("MedVet Intermediary"))
            .body("description", equalTo("Intermediary"))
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
            .body(mapOf("name" to "Java"))
            .post(ENDPOINT)
            .then()
            .statusCode(201)
            .extract()
            .response()

        assertEquals("Java", response.jsonPath().getString("name"))
        assertTrue(response.jsonPath().getString("id").isNotBlank())
    }
}
