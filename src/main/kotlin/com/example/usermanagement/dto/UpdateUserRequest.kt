package com.example.usermanagement.dto

import com.fasterxml.jackson.annotation.JsonFormat
import jakarta.validation.constraints.Email
import jakarta.validation.constraints.NotBlank
import jakarta.validation.constraints.PastOrPresent
import jakarta.validation.constraints.Pattern
import java.time.LocalDate

data class UpdateUserRequest(
    @field:NotBlank(message = "First name is required")
    val firstName: String,

    @field:NotBlank(message = "Last name is required")
    val lastName: String,

    @field:PastOrPresent(message = "Date of birth must be in the past or today")
    @JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "yyyy-MM-dd")
    val dateOfBirth: LocalDate,

    @field:NotBlank(message = "Phone number is required")
    @field:Pattern(regexp = "^[+]?\\d{7,15}$", message = "Invalid phone number")
    val phoneNumber: String,

    @field:NotBlank(message = "Email is required")
    @field:Email(message = "Email must be valid")
    val email: String
)
