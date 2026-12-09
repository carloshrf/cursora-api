package com.cursora.course.dto

import jakarta.validation.constraints.NotBlank
import jakarta.validation.constraints.Size

data class CourseRequest(
    @field:NotBlank(message = "Name is required")
    @field:Size(max = 150, message = "Name must have at most 150 characters")
    val name: String,

    val description: String?
)