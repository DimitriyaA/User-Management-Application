package com.example.usermanagement.service

import com.example.usermanagement.dto.*
import com.example.usermanagement.error.BadRequestException
import com.example.usermanagement.error.NotFoundException
import com.example.usermanagement.model.User
import com.example.usermanagement.repository.UserRepository
import org.junit.jupiter.api.Assertions.*
import org.junit.jupiter.api.Test
import org.mockito.Mockito.*
import org.mockito.kotlin.any
import org.springframework.data.domain.Page
import org.springframework.data.domain.PageImpl
import org.springframework.data.domain.PageRequest
import java.time.LocalDate
import java.util.*

class UserServiceTest {

    private val userRepository: UserRepository = mock(UserRepository::class.java)
    private val userService = UserService(userRepository)

    // ---------- getUserById ----------
    @Test
    fun `should return user by id`() {
        val user = User(
            id = 1L,
            firstName = "Ivan",
            lastName = "Ivanov",
            dateOfBirth = LocalDate.of(1990, 1, 1),
            phoneNumber = "0888123456",
            email = "ivan@example.com"
        )
        `when`(userRepository.findById(1L)).thenReturn(Optional.of(user))

        val result: UserResponse = userService.getUserById(1L)

        assertEquals(1L, result.id)
        assertEquals("Ivan", result.firstName)
        assertEquals("Ivanov", result.lastName)
        assertEquals("ivan@example.com", result.email)
    }

    @Test
    fun `should throw NotFoundException when user not found`() {
        `when`(userRepository.findById(1L)).thenReturn(Optional.empty())

        assertThrows(NotFoundException::class.java) {
            userService.getUserById(1L)
        }
    }

    // ---------- create ----------
    @Test
    fun `should create a new user`() {
        val req = CreateUserRequest(
            firstName = "Maria",
            lastName = "Petrova",
            dateOfBirth = LocalDate.of(1995, 5, 5),
            phoneNumber = "0888777666",
            email = "maria@example.com"
        )
        val savedUser = User(
            id = 2L,
            firstName = req.firstName,
            lastName = req.lastName,
            dateOfBirth = req.dateOfBirth,
            phoneNumber = req.phoneNumber,
            email = req.email
        )

        `when`(userRepository.existsByEmail(req.email.lowercase())).thenReturn(false)
        `when`(userRepository.save(any(User::class.java))).thenReturn(savedUser)

        val response: UserResponse = userService.create(req)

        assertEquals(2L, response.id)
        assertEquals("Maria", response.firstName)
        assertEquals("Petrova", response.lastName)
        assertEquals("maria@example.com", response.email)
    }

    @Test
    fun `should throw BadRequestException when email already exists`() {
        val req = CreateUserRequest(
            firstName = "Maria",
            lastName = "Petrova",
            dateOfBirth = LocalDate.of(1995, 5, 5),
            phoneNumber = "0888777666",
            email = "maria@example.com"
        )

        `when`(userRepository.existsByEmail(req.email.lowercase())).thenReturn(true)

        assertThrows(BadRequestException::class.java) {
            userService.create(req)
        }
    }

    // ---------- update ----------
    @Test
    fun `should update user successfully`() {
        val existingUser = User(
            id = 3L,
            firstName = "John",
            lastName = "Doe",
            dateOfBirth = LocalDate.of(1992, 3, 3),
            phoneNumber = "0888111222",
            email = "john@example.com"
        )
        val updateReq = UpdateUserRequest(
            firstName = "Johnny",
            lastName = "Doe",
            dateOfBirth = existingUser.dateOfBirth,
            phoneNumber = existingUser.phoneNumber,
            email = "johnny@example.com"
        )

        `when`(userRepository.findById(3L)).thenReturn(Optional.of(existingUser))
        `when`(userRepository.existsByEmail(updateReq.email.lowercase())).thenReturn(false)
        `when`(userRepository.save(any(User::class.java))).thenAnswer { it.arguments[0] }

        val response = userService.update(3L, updateReq)

        assertEquals(3L, response.id)
        assertEquals("Johnny", response.firstName)
        assertEquals("Doe", response.lastName)
        assertEquals("johnny@example.com", response.email)
    }

    @Test
    fun `should throw NotFoundException when updating non-existing user`() {
        val updateReq = UpdateUserRequest(
            firstName = "Test",
            lastName = "User",
            dateOfBirth = LocalDate.now(),
            phoneNumber = "0888000000",
            email = "test@example.com"
        )
        `when`(userRepository.findById(99L)).thenReturn(Optional.empty())

        assertThrows(NotFoundException::class.java) {
            userService.update(99L, updateReq)
        }
    }

    @Test
    fun `should throw BadRequestException when updating to existing email`() {
        val existingUser = User(
            id = 4L,
            firstName = "Alice",
            lastName = "Smith",
            dateOfBirth = LocalDate.of(1990, 1, 1),
            phoneNumber = "0888999888",
            email = "alice@example.com"
        )
        val updateReq = UpdateUserRequest(
            firstName = "Alice",
            lastName = "Smith",
            dateOfBirth = existingUser.dateOfBirth,
            phoneNumber = existingUser.phoneNumber,
            email = "existing@example.com"
        )

        `when`(userRepository.findById(4L)).thenReturn(Optional.of(existingUser))
        `when`(userRepository.existsByEmail(updateReq.email.lowercase())).thenReturn(true)

        assertThrows(BadRequestException::class.java) {
            userService.update(4L, updateReq)
        }
    }

    // ---------- delete ----------
    @Test
    fun `should delete existing user`() {
        `when`(userRepository.existsById(5L)).thenReturn(true)
        doNothing().`when`(userRepository).deleteById(5L)

        userService.delete(5L)

        verify(userRepository, times(1)).deleteById(5L)
    }

    @Test
    fun `should throw NotFoundException when deleting non-existing user`() {
        `when`(userRepository.existsById(99L)).thenReturn(false)

        assertThrows(NotFoundException::class.java) {
            userService.delete(99L)
        }
    }

    // ---------- list ----------
    @Test
    fun `should list users with pagination`() {
        val user1 = User(1L, "A", "B", LocalDate.of(1990,1,1), "0888000001", "a@example.com")
        val user2 = User(2L, "C", "D", LocalDate.of(1992,2,2), "0888000002", "c@example.com")
        val page: Page<User> = PageImpl(listOf(user1, user2), PageRequest.of(0, 10), 2)

        `when`(userRepository.findAll(any(PageRequest::class.java))).thenReturn(page)

        val response = userService.list(0, 10, null, null, null)

        assertEquals(2, response.content.size)
        assertEquals("A", response.content[0].firstName)
        assertEquals("C", response.content[1].firstName)
        assertEquals(0, response.page)
        assertEquals(10, response.size)
        assertEquals(2L, response.totalElements)
    }
}
