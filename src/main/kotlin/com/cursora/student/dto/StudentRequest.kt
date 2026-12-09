package com.cursora.student.dto

import jakarta.validation.constraints.Email
import jakarta.validation.constraints.NotBlank
import jakarta.validation.constraints.Size

data class StudentRequest(

    @field:NotBlank(message = "Name is required")
    @field:Size(max = 150, message = "Name must have at most 150 characters")
    val name: String,

    @field:NotBlank(message = "Email is required")
    @field:Email(message = "Invalid email format")
    @field:Size(max = 255, message = "Email must have at most 255 characters")
    val email: String
)