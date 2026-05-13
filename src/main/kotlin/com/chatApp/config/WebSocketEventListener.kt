package com.chatApp.config

import com.chatApp.repository.UserRepository
import com.chatApp.security.JwtService
import com.chatApp.service.PresenceService
import org.springframework.context.event.EventListener
import org.springframework.messaging.simp.stomp.StompHeaderAccessor
import org.springframework.stereotype.Component
import org.springframework.web.socket.messaging.SessionConnectedEvent
import org.springframework.web.socket.messaging.SessionDisconnectEvent
import java.time.Instant

@Component
class WebSocketEventListener(
    private val presenceService: PresenceService,
    private val jwtService: JwtService,
    private val userRepository: UserRepository
) {

    @EventListener
    fun handleConnect(event: SessionConnectedEvent) {
        val accessor = StompHeaderAccessor.wrap(event.message)
        val token = accessor.getFirstNativeHeader("Authorization")
            ?.removePrefix("Bearer ") ?: return
        if (jwtService.isTokenValid(token)) {
            val email = jwtService.extractEmail(token)
            userRepository.findByEmail(email).ifPresent { user ->
                presenceService.setOnline(user.id)
                user.lastSeen = Instant.now()
                userRepository.save(user)
            }
        }
    }

    @EventListener
    fun handleDisconnect(event: SessionDisconnectEvent) {
        val accessor = StompHeaderAccessor.wrap(event.message)
        val token = accessor.getFirstNativeHeader("Authorization")
            ?.removePrefix("Bearer ") ?: return
        if (jwtService.isTokenValid(token)) {
            val email = jwtService.extractEmail(token)
            userRepository.findByEmail(email).ifPresent { user ->
                presenceService.setOffline(user.id)
                user.lastSeen = Instant.now()
                userRepository.save(user)
            }
        }
    }
}