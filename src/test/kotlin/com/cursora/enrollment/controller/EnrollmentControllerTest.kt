package com.cursora.enrollment.controller

import io.quarkus.test.junit.QuarkusTest
import io.quarkus.test.security.TestSecurity
import io.restassured.RestAssured.given
import io.restassured.http.ContentType
import jakarta.inject.Inject
import org.hamcrest.Matchers.equalTo
import org.junit.jupiter.api.Test
import java.util.UUID
import javax.sql.DataSource

@QuarkusTest
@TestSecurity(
    user = "director",
    roles = [
        "read:enrollments",
        "create:enrollments",
        "delete:enrollments"
    ]
)class EnrollmentControllerTest {

    companion object {
        private const val ENDPOINT = "/api/v1/enrollments"
    }

    @Inject
    lateinit var dataSource: DataSource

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
                statement.setString(2, "João Silva")
                statement.setString(3, "joao-${UUID.randomUUID()}@example.com")
                statement.executeUpdate()
            }
        }

        return id
    }

    private fun createCourse(): UUID {
        val id = UUID.randomUUID()

        dataSource.connection.use { connection ->
            connection.prepareStatement(
                """
                INSERT INTO courses (id, name, description)
                VALUES (?, ?, ?)
                """.trimIndent()
            ).use { statement ->
                statement.setObject(1, id)
                statement.setString(2, "Kotlin Fundamentals")
                statement.setString(3, "Curso de introdução ao Kotlin")
                statement.executeUpdate()
            }
        }

        return id
    }

    @Test
    fun `should create enrollment successfully`() {
        val studentId = createStudent()
        val courseId = createCourse()

        given()
            .contentType(ContentType.JSON)
            .body(
                mapOf(
                    "studentId" to studentId,
                    "courseId" to courseId
                )
            )
            .post(ENDPOINT)
            .then()
            .statusCode(201)
            .body("studentId", equalTo(studentId.toString()))
            .body("courseId", equalTo(courseId.toString()))
            .body("studentName", equalTo("João Silva"))
            .body("courseName", equalTo("Kotlin Fundamentals"))
    }

    @Test
    fun `should find enrollments by student id`() {
        val studentId = createStudent()
        val courseId = createCourse()
        val enrollmentId = UUID.randomUUID()

        dataSource.connection.use { connection ->
            connection.prepareStatement(
                """
            INSERT INTO enrollments (id, student_id, course_id)
            VALUES (?, ?, ?)
            """.trimIndent()
            ).use { statement ->
                statement.setObject(1, enrollmentId)
                statement.setObject(2, studentId)
                statement.setObject(3, courseId)
                statement.executeUpdate()
            }
        }

        given()
            .get("$ENDPOINT/student/$studentId")
            .then()
            .statusCode(200)
            .body("size()", equalTo(1))
            .body("[0].id", equalTo(enrollmentId.toString()))
            .body("[0].studentId", equalTo(studentId.toString()))
            .body("[0].courseId", equalTo(courseId.toString()))
            .body("[0].studentName", equalTo("João Silva"))
            .body("[0].courseName", equalTo("Kotlin Fundamentals"))
    }

    @Test
    fun `should find enrollments by course id`() {
        val studentId = createStudent()
        val courseId = createCourse()

        val enrollmentId = UUID.randomUUID()

        dataSource.connection.use { connection ->
            connection.prepareStatement(
                """
            INSERT INTO enrollments (id, student_id, course_id)
            VALUES (?, ?, ?)
            """.trimIndent()
            ).use { statement ->
                statement.setObject(1, enrollmentId)
                statement.setObject(2, studentId)
                statement.setObject(3, courseId)
                statement.executeUpdate()
            }
        }

        given()
            .get("/api/v1/enrollments/course/$courseId")
            .then()
            .statusCode(200)
            .body("size()", equalTo(1))
            .body("[0].id", equalTo(enrollmentId.toString()))
            .body("[0].studentId", equalTo(studentId.toString()))
            .body("[0].courseId", equalTo(courseId.toString()))
            .body("[0].studentName", equalTo("João Silva"))
            .body("[0].courseName", equalTo("Kotlin Fundamentals"))
    }

    @Test
    fun `should delete enrollment successfully`() {
        val studentId = createStudent()
        val courseId = createCourse()
        val enrollmentId = UUID.randomUUID()

        dataSource.connection.use { connection ->
            connection.prepareStatement(
                """
            INSERT INTO enrollments (id, student_id, course_id)
            VALUES (?, ?, ?)
            """.trimIndent()
            ).use { statement ->
                statement.setObject(1, enrollmentId)
                statement.setObject(2, studentId)
                statement.setObject(3, courseId)
                statement.executeUpdate()
            }
        }

        given()
            .delete("$ENDPOINT/$enrollmentId")
            .then()
            .statusCode(204)

        dataSource.connection.use { connection ->
            connection.prepareStatement(
                "SELECT COUNT(*) FROM enrollments WHERE id = ?"
            ).use { statement ->
                statement.setObject(1, enrollmentId)

                statement.executeQuery().use { result ->
                    result.next()
                    org.junit.jupiter.api.Assertions.assertEquals(0, result.getInt(1))
                }
            }
        }
    }

    @Test
    fun `should return 404 when enrollment does not exist`() {
        val enrollmentId = UUID.randomUUID()

        given()
            .delete("/api/v1/enrollments/$enrollmentId")
            .then()
            .statusCode(404)
    }

    @Test
    fun `should return 409 when student is already enrolled in course`() {
        val studentId = createStudent()
        val courseId = createCourse()
        val existingEnrollmentId = UUID.randomUUID()

        dataSource.connection.use { connection ->
            connection.prepareStatement(
                """
            INSERT INTO enrollments (id, student_id, course_id)
            VALUES (?, ?, ?)
            """.trimIndent()
            ).use { statement ->
                statement.setObject(1, existingEnrollmentId)
                statement.setObject(2, studentId)
                statement.setObject(3, courseId)
                statement.executeUpdate()
            }
        }

        given()
            .contentType(ContentType.JSON)
            .body(
                mapOf(
                    "studentId" to studentId,
                    "courseId" to courseId
                )
            )
            .post("/api/v1/enrollments")
            .then()
            .statusCode(409)
    }

    @Test
    fun `should return conflict when student does not exist`() {
        val studentId = UUID.randomUUID()
        val courseId = createCourse()

        given()
            .contentType(ContentType.JSON)
            .body(
                mapOf(
                    "studentId" to studentId,
                    "courseId" to courseId
                )
            )
            .post("/api/v1/enrollments")
            .then()
            .statusCode(404)
    }

    @Test
    fun `should return conflict when course does not exist`() {
        val studentId = createStudent()
        val courseId = UUID.randomUUID()

        given()
            .contentType(ContentType.JSON)
            .body(
                mapOf(
                    "studentId" to studentId,
                    "courseId" to courseId
                )
            )
            .post("/api/v1/enrollments")
            .then()
            .statusCode(404)
    }

    @Test
    fun `should return 400 when student id is invalid`() {
        given()
            .contentType(ContentType.JSON)
            .body(
                """
            {
                "studentId": "invalid-uuid",
                "courseId": "${UUID.randomUUID()}"
            }
            """.trimIndent()
            )
            .post("/api/v1/enrollments")
            .then()
            .statusCode(400)
    }
}
