package com.example.usermanagement.service

import com.example.usermanagement.dto.*
import com.example.usermanagement.error.BadRequestException
import com.example.usermanagement.error.NotFoundException
import com.example.usermanagement.mapper.UserMapper
import com.example.usermanagement.model.User
import com.example.usermanagement.repository.UserRepository
import org.springframework.data.domain.Page
import org.springframework.data.domain.PageRequest
import org.springframework.data.domain.Sort
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional

@Service
class UserService(
    private val repo: UserRepository
) {

    @Transactional
    fun create(req: CreateUserRequest): UserResponse {
        val email = req.email.trim().lowercase()
        if (repo.existsByEmail(email)) {
            throw BadRequestException("User with email ${req.email} already exists")
        }
        val saved = repo.save(UserMapper.toEntity(req))
        return UserMapper.toResponse(saved)
    }

    @Transactional(readOnly = true)
    fun getUserById(id: Long): UserResponse =
        UserMapper.toResponse(
            repo.findById(id).orElseThrow { NotFoundException("User $id not found") }
        )

    @Transactional
    fun update(id: Long, req: UpdateUserRequest): UserResponse {
        val entity = repo.findById(id).orElseThrow { NotFoundException("User $id not found") }
        val newEmail = req.email.trim().lowercase()
        if (!newEmail.equals(entity.email.lowercase(), ignoreCase = true) && repo.existsByEmail(newEmail)) {
            throw BadRequestException("User with email ${req.email} already exists")
        }
        UserMapper.updateEntity(entity, req)
        return UserMapper.toResponse(repo.save(entity))
    }

    @Transactional
    fun delete(id: Long) {
        if (!repo.existsById(id)) throw NotFoundException("User $id not found")
        repo.deleteById(id)
    }

    @Transactional(readOnly = true)
    fun list(
        page: Int,
        size: Int,
        sortBy: String?,
        direction: String?,
        search: String?
    ): PageResponse<UserResponse> {
        val dir = Sort.Direction.fromOptionalString(direction ?: "asc").orElse(Sort.Direction.ASC)

        val sortField = when (sortBy?.lowercase()) {
            "lastname" -> "lastName"
            "dateofbirth" -> "dateOfBirth"
            "firstname" -> "firstName"
            "email" -> "email"
            else -> "id"
        }

        val pageable = PageRequest.of(page, size, Sort.by(dir, sortField))

        val pageRes: Page<User> = if (!search.isNullOrBlank()) {
            repo.search(search.trim(), pageable)
        } else {
            repo.findAll(pageable)
        }

        return PageResponse(
            content = pageRes.content.map { UserMapper.toResponse(it) },
            page = pageRes.number,
            size = pageRes.size,
            totalElements = pageRes.totalElements,
            totalPages = pageRes.totalPages,
            sort = sortField,
            direction = dir.name.lowercase()
        )
    }
}
