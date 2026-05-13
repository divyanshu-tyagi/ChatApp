package com.chatApp.controller

import com.chatApp.dto.MessageRequest
import com.chatApp.dto.TypingEvent
import com.chatApp.service.MessageService
import com.chatApp.service.PresenceService
import org.springframework.messaging.handler.annotation.DestinationVariable
import org.springframework.messaging.handler.annotation.MessageMapping
import org.springframework.messaging.handler.annotation.Payload
import org.springframework.messaging.simp.SimpMessagingTemplate
import org.springframework.messaging.simp.annotation.SubscribeMapping
import org.springframework.messaging.simp.SimpMessageHeaderAccessor
import org.springframework.messaging.Message
import org.springframework.stereotype.Controller

@Controller
class ChatController(
    private val messagingTemplate: SimpMessagingTemplate,
    private val messageService: MessageService,
    private val presenceService: PresenceService
) {

    @MessageMapping("/chat/{roomId}/send")
    fun sendMessage(
        @DestinationVariable roomId: Long,
        @Payload request: MessageRequest,
        message: Message<*>           // ← inject the raw message instead
    ) {
        val accessor = SimpMessageHeaderAccessor.wrap(message)
        val email = accessor.user?.name ?: return
        val msg = messageService.sendMessage(roomId, request, email)
        messagingTemplate.convertAndSend("/topic/chat/$roomId", msg)
    }

    @MessageMapping("/chat/{roomId}/typing")
    fun typing(
        @DestinationVariable roomId: Long,
        @Payload event: TypingEvent,
        message: Message<*>           // ← inject the raw message instead
    ) {
        val accessor = SimpMessageHeaderAccessor.wrap(message)
        accessor.user?.name ?: return
        messagingTemplate.convertAndSend("/topic/chat/$roomId/typing", event)
    }

    @SubscribeMapping("/presence/{userId}")
    fun userPresence(@DestinationVariable userId: Long): Map<String, Any> {
        return mapOf(
            "userId" to userId,
            "isOnline" to presenceService.isOnline(userId)
        )
    }
}