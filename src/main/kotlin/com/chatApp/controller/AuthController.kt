package com.chatApp.controller

import com.chatApp.domain.User
import com.chatApp.dto.AuthResponse
import com.chatApp.dto.LoginRequest
import com.chatApp.dto.RegisterRequest
import com.chatApp.repository.UserRepository
import com.chatApp.security.JwtService
import org.springframework.web.bind.annotation.RestController

import io.swagger.v3.oas.annotations.Operation
import io.swagger.v3.oas.annotations.tags.Tag
import jakarta.validation.Valid
import org.springframework.http.ResponseEntity
import org.springframework.security.authentication.AuthenticationManager
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken
import org.springframework.security.crypto.password.PasswordEncoder
import org.springframework.web.bind.annotation.*

@RestController
@RequestMapping("/api/auth")
@Tag(name = "Authentication")
class AuthController(
    private val userRepository: UserRepository,
    private val passwordEncoder: PasswordEncoder,
    private val jwtService: JwtService,
    private val authenticationManager: AuthenticationManager
) {

    @PostMapping("/register")
    @Operation(summary = "Register a new user")
    fun register(@Valid @RequestBody request: RegisterRequest): ResponseEntity<AuthResponse> {
        if (userRepository.existsByEmail(request.email))
            throw IllegalArgumentException("Email already registered")
        if (userRepository.existsByUsername(request.username))
            throw IllegalArgumentException("Username already taken")

        val user = userRepository.save(
            User(
                username = request.username,
                email = request.email,
                password = passwordEncoder.encode(request.password),
                displayName = request.displayName ?: request.username
            )
        )

        val token = jwtService.generateToken(user.email)
        return ResponseEntity.ok(user.toResponse(token))
    }

    @PostMapping("/login")
    @Operation(summary = "Login and get JWT token")
    fun login(@Valid @RequestBody request: LoginRequest): ResponseEntity<AuthResponse> {
        authenticationManager.authenticate(
            UsernamePasswordAuthenticationToken(request.email, request.password)
        )

        val user = userRepository.findByEmail(request.email)
            .orElseThrow { RuntimeException("User not found") }

        val token = jwtService.generateToken(user.email)
        return ResponseEntity.ok(user.toResponse(token))
    }

    private fun User.toResponse(token: String) = AuthResponse(
        token = token,
        id = id,
        username = username,
        email = email,
        displayName = displayName
    )
}