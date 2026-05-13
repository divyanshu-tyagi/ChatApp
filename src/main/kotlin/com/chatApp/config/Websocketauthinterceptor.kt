package com.chatApp.config

import com.chatApp.security.JwtService
import org.springframework.messaging.Message
import org.springframework.messaging.MessageChannel
import org.springframework.messaging.simp.stomp.StompCommand
import org.springframework.messaging.simp.stomp.StompHeaderAccessor
import org.springframework.messaging.support.ChannelInterceptor
import org.springframework.messaging.support.MessageHeaderAccessor
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken
import org.springframework.security.core.userdetails.UserDetailsService
import org.springframework.stereotype.Component

@Component
class WebSocketAuthInterceptor(
    private val jwtService: JwtService,
    private val userDetailsService: UserDetailsService
) : ChannelInterceptor {

    override fun preSend(message: Message<*>, channel: MessageChannel): Message<*> {
        val accessor = MessageHeaderAccessor.getAccessor(message, StompHeaderAccessor::class.java)
            ?: return message

        when (accessor.command) {
            StompCommand.CONNECT -> {
                val token = extractToken(accessor)
                if (token != null) {
                    try {
                        if (jwtService.isTokenValid(token)) {
                            val email = jwtService.extractEmail(token)
                            val userDetails = userDetailsService.loadUserByUsername(email)
                            val auth = UsernamePasswordAuthenticationToken(
                                userDetails, null, userDetails.authorities
                            )
                            accessor.user = auth
                        }
                    } catch (e: Exception) {
                        // invalid token, leave unauthenticated
                    }
                }
            }
            StompCommand.SEND,
            StompCommand.SUBSCRIBE -> {
                // For MESSAGE frames, the session user is available via accessor.user
                // already populated by Spring from the CONNECT — but if it's null,
                // fall back to re-reading the Authorization header from the SEND frame
                if (accessor.user == null) {
                    val token = extractToken(accessor)
                    if (token != null) {
                        try {
                            if (jwtService.isTokenValid(token)) {
                                val email = jwtService.extractEmail(token)
                                val userDetails = userDetailsService.loadUserByUsername(email)
                                val auth = UsernamePasswordAuthenticationToken(
                                    userDetails, null, userDetails.authorities
                                )
                                accessor.user = auth
                            }
                        } catch (e: Exception) { }
                    }
                }
            }
            else -> {}
        }
        return message
    }

    private fun extractToken(accessor: StompHeaderAccessor): String? {
        val authHeader = accessor.getFirstNativeHeader("Authorization")
        if (authHeader != null && authHeader.startsWith("Bearer ")) {
            return authHeader.substring(7)
        }
        return accessor.getFirstNativeHeader("token")
    }
}