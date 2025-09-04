package com.example.usermanagement.controller

import com.example.usermanagement.dto.*
import com.example.usermanagement.service.UserService
import org.junit.jupiter.api.Test
import org.mockito.Mockito.`when`
import org.mockito.Mockito.verify
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest
import org.springframework.boot.test.mock.mockito.MockBean
import org.springframework.http.MediaType
import org.springframework.test.web.servlet.MockMvc
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*
import org.springframework.test.web.servlet.result.MockMvcResultMatchers.*
import org.springframework.test.web.servlet.result.MockMvcResultHandlers.print
import java.time.LocalDate

@WebMvcTest(UserController::class)
@AutoConfigureMockMvc(addFilters = false) // Изключва Spring Security за тестовете
class UserControllerTest {

    @Autowired
    private lateinit var mockMvc: MockMvc

    @MockBean
    private lateinit var userService: UserService

    @Test
    fun `should return user by id`() {
        val user = UserResponse(
            id = 1L,
            firstName = "Ivan",
            lastName = "Ivanov",
            dateOfBirth = LocalDate.of(1990, 1, 1),
            phoneNumber = "0888123456",
            email = "ivan@example.com"
        )

        `when`(userService.getUserById(1L)).thenReturn(user)

        mockMvc.perform(get("/api/users/1").contentType(MediaType.APPLICATION_JSON))
            .andDo(print())
            .andExpect(status().isOk)
            .andExpect(jsonPath("$.id").value(1))
            .andExpect(jsonPath("$.firstName").value("Ivan"))
            .andExpect(jsonPath("$.lastName").value("Ivanov"))
            .andExpect(jsonPath("$.email").value("ivan@example.com"))
    }

    @Test
    fun `should create a new user`() {
        val req = CreateUserRequest(
            firstName = "Maria",
            lastName = "Petrova",
            dateOfBirth = LocalDate.of(1995,5,5),
            phoneNumber = "0888777666",
            email = "maria@example.com"
        )
        val res = UserResponse(2L, "Maria", "Petrova", req.dateOfBirth, req.phoneNumber, req.email)

        `when`(userService.create(req)).thenReturn(res)

        val json = """
            {
                "firstName": "Maria",
                "lastName": "Petrova",
                "dateOfBirth": "1995-05-05",
                "phoneNumber": "0888777666",
                "email": "maria@example.com"
            }
        """.trimIndent()

        mockMvc.perform(post("/api/users")
            .contentType(MediaType.APPLICATION_JSON)
            .content(json))
            .andDo(print())
            .andExpect(status().isCreated)
            .andExpect(jsonPath("$.id").value(2))
            .andExpect(jsonPath("$.firstName").value("Maria"))
    }

    @Test
    fun `should update user`() {
        val req = UpdateUserRequest(
            firstName = "Johnny",
            lastName = "Doe",
            dateOfBirth = LocalDate.of(1992,3,3),
            phoneNumber = "0888111222",
            email = "johnny@example.com"
        )
        val res = UserResponse(3L, "Johnny", "Doe", req.dateOfBirth, req.phoneNumber, req.email)

        `when`(userService.update(3L, req)).thenReturn(res)

        val json = """
            {
                "firstName": "Johnny",
                "lastName": "Doe",
                "dateOfBirth": "1992-03-03",
                "phoneNumber": "0888111222",
                "email": "johnny@example.com"
            }
        """.trimIndent()

        mockMvc.perform(put("/api/users/3")
            .contentType(MediaType.APPLICATION_JSON)
            .content(json))
            .andDo(print())
            .andExpect(status().isOk)
            .andExpect(jsonPath("$.id").value(3))
            .andExpect(jsonPath("$.firstName").value("Johnny"))
    }

    @Test
    fun `should delete user`() {
        mockMvc.perform(delete("/api/users/4"))
            .andDo(print())
            .andExpect(status().isNoContent)

        verify(userService).delete(4L)
    }

    @Test
    fun `should list users`() {
        val users = listOf(
            UserResponse(1L, "A", "B", LocalDate.of(1990,1,1), "0888000001","a@example.com"),
            UserResponse(2L, "C", "D", LocalDate.of(1992,2,2), "0888000002","c@example.com")
        )
        val pageResponse = PageResponse(users, 0, 10, 2, 1, "id", "asc")

        `when`(userService.list(0,10,null,null,null)).thenReturn(pageResponse)

        mockMvc.perform(get("/api/users"))
            .andDo(print())
            .andExpect(status().isOk)
            .andExpect(jsonPath("$.content.length()").value(2))
            .andExpect(jsonPath("$.content[0].firstName").value("A"))
            .andExpect(jsonPath("$.content[1].firstName").value("C"))
    }
}
