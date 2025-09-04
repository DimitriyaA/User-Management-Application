package com.example.usermanagement.controller

import com.example.usermanagement.dto.*
import com.example.usermanagement.service.UserService
import jakarta.validation.Valid
import org.springframework.http.HttpStatus
import org.springframework.web.bind.annotation.*

@RestController
@RequestMapping("/api/users")
class UserController(
    private val service: UserService
) {

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    fun create(@Valid @RequestBody req: CreateUserRequest): UserResponse =
        service.create(req)

    @GetMapping("/{id}")
    fun get(@PathVariable id: Long): UserResponse = service.getUserById(id)

    @PutMapping("/{id}")
    fun update(@PathVariable id: Long, @Valid @RequestBody req: UpdateUserRequest): UserResponse =
        service.update(id, req)

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    fun delete(@PathVariable id: Long) = service.delete(id)

    @GetMapping
    fun list(
        @RequestParam(defaultValue = "0") page: Int,
        @RequestParam(defaultValue = "10") size: Int,
        @RequestParam(required = false) sortBy: String?,
        @RequestParam(required = false) direction: String?,
        @RequestParam(required = false) search: String?
    ): PageResponse<UserResponse> = service.list(page, size, sortBy, direction, search)
}
