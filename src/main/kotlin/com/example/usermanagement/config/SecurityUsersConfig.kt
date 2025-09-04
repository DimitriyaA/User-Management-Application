package com.example.usermanagement.config

import org.springframework.context.annotation.Bean
import org.springframework.context.annotation.Configuration
import org.springframework.security.core.userdetails.User
import org.springframework.security.core.userdetails.UserDetailsService
import org.springframework.security.provisioning.InMemoryUserDetailsManager
import org.springframework.security.crypto.password.NoOpPasswordEncoder
import org.springframework.security.crypto.password.PasswordEncoder

@Configuration
class SecurityUsersConfig {

    @Bean
    fun userDetailsService(): UserDetailsService {
        val admin = User.withUsername("admin")
            .password("admin123")
            .roles("ADMIN")
            .build()

        val user = User.withUsername("user")
            .password("user123")
            .roles("USER")
            .build()

        return InMemoryUserDetailsManager(admin, user)
    }

    @Bean
    fun passwordEncoder(): PasswordEncoder {
        // For demo purposes only. Replace with BCryptPasswordEncoder in production.
        @Suppress("DEPRECATION")
        return NoOpPasswordEncoder.getInstance()
    }
}
