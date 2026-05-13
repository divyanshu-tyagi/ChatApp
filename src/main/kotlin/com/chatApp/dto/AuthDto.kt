package com.chatApp.dto

import jakarta.validation.constraints.Email
import jakarta.validation.constraints.NotBlank
import jakarta.validation.constraints.Size

data class RegisterRequest(
    @field:NotBlank val username: String,
    @field:Email val email: String,
    @field:Size(min = 6) val password: String,
    val displayName: String? = null
)

data class LoginRequest(
    @field:Email val email: String,
    @field:NotBlank val password: String
)

data class AuthResponse(
    val token: String,
    val id: Long,
    val username: String,
    val email: String,
    val displayName: String?
)