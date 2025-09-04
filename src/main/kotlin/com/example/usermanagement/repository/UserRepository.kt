
package com.example.usermanagement.repository

import com.example.usermanagement.model.User
import org.springframework.data.domain.Page
import org.springframework.data.domain.Pageable
import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.data.jpa.repository.Query

interface UserRepository : JpaRepository<User, Long> {

    @Query(
        "SELECT u FROM User u " +
        "WHERE lower(u.firstName) LIKE lower(concat('%', :term, '%')) " +
        "OR lower(u.lastName) LIKE lower(concat('%', :term, '%')) " +
        "OR lower(u.email) LIKE lower(concat('%', :term, '%')) " +
        "OR lower(u.phoneNumber) LIKE lower(concat('%', :term, '%'))"
    )
    fun search(term: String, pageable: Pageable): Page<User>

    fun existsByEmail(email: String): Boolean
}
