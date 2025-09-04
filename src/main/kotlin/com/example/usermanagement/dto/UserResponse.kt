package com.example.usermanagement.dto

import com.fasterxml.jackson.annotation.JsonFormat
import java.time.LocalDate

data class UserResponse(
    val id: Long,
    val firstName: String,
    val lastName: String,

    @JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "yyyy-MM-dd")
    val dateOfBirth: LocalDate,

    val phoneNumber: String,
    val email: String
)
