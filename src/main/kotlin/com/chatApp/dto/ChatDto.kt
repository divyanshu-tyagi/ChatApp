package com.chatApp.dto

import com.chatApp.domain.MessageType
import java.time.Instant

data class CreateRoomRequest(
    val name: String,
    val description: String? = null
)

data class RoomResponse(
    val id: Long,
    val name: String,
    val description: String?,
    val createdBy: UserSummary,
    val memberCount: Int,
    val createdAt: Instant
)

data class MessageRequest(
    val content: String,
    val messageType: MessageType = MessageType.TEXT
)

data class MessageResponse(
    val id: Long,
    val content: String,
    val messageType: MessageType,
    val sender: UserSummary,
    val roomId: Long,
    val sentAt: Instant,
    val editedAt: Instant?,
    val isDeleted: Boolean
)

data class UserSummary(
    val id: Long,
    val username: String,
    val displayName: String?,
    val isOnline: Boolean = false
)

data class TypingEvent(
    val roomId: Long,
    val username: String,
    val isTyping: Boolean
)

data class PagedResponse<T>(
    val content: List<T>,
    val page: Int,
    val size: Int,
    val totalElements: Long,
    val totalPages: Int,
    val last: Boolean
)