
package com.example.usermanagement.mapper

import com.example.usermanagement.dto.CreateUserRequest
import com.example.usermanagement.dto.UpdateUserRequest
import com.example.usermanagement.dto.UserResponse
import com.example.usermanagement.model.User

object UserMapper {
    fun toEntity(req: CreateUserRequest) = User(
        firstName = req.firstName.trim(),
        lastName = req.lastName.trim(),
        dateOfBirth = req.dateOfBirth,
        phoneNumber = req.phoneNumber.trim(),
        email = req.email.trim().lowercase()
    )

    fun updateEntity(entity: User, req: UpdateUserRequest) {
        entity.firstName = req.firstName.trim()
        entity.lastName = req.lastName.trim()
        entity.dateOfBirth = req.dateOfBirth
        entity.phoneNumber = req.phoneNumber.trim()
        entity.email = req.email.trim().lowercase()
    }

    fun toResponse(u: User) = UserResponse(
        id = u.id,
        firstName = u.firstName,
        lastName = u.lastName,
        dateOfBirth = u.dateOfBirth,
        phoneNumber = u.phoneNumber,
        email = u.email
    )
}
