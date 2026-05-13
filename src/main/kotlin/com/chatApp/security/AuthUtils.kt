package com.chatApp.security


import com.chatApp.domain.User
import com.chatApp.repository.UserRepository
import org.springframework.security.core.context.SecurityContextHolder
import org.springframework.stereotype.Component

@Component
class AuthUtils(private val userRepository: UserRepository) {

    fun getCurrentUser(): User {
        val email = SecurityContextHolder.getContext().authentication?.principal as? String
            ?: throw RuntimeException("No authenticated user")
        return userRepository.findByEmail(email)
            .orElseThrow { RuntimeException("User not found") }
    }
}