package com.chatApp.service

import com.chatApp.domain.Message
import com.chatApp.dto.MessageRequest
import com.chatApp.dto.MessageResponse
import com.chatApp.dto.PagedResponse
import com.chatApp.dto.UserSummary
import com.chatApp.repository.MessageRepository
import com.chatApp.repository.RoomRepository
import com.chatApp.repository.UserRepository
import com.chatApp.security.AuthUtils
import org.springframework.data.domain.PageRequest
import org.springframework.data.domain.Sort
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import java.time.Instant

@Service
@Transactional
class MessageService(
    private val messageRepository: MessageRepository,
    private val roomRepository: RoomRepository,
    private val authUtils: AuthUtils,
    private val presenceService: PresenceService,
    private val userRepository: UserRepository
) {

//    fun sendMessage(roomId: Long, request: MessageRequest): MessageResponse {
//        val currentUser = authUtils.getCurrentUser()
//        val room = roomRepository.findById(roomId)
//            .orElseThrow { NoSuchElementException("Room not found") }
//
//        if (!room.members.contains(currentUser))
//            throw IllegalArgumentException("You are not a member of this room")
//
//        val message = messageRepository.save(
//            Message(
//                room = room,
//                sender = currentUser,
//                content = request.content,
//                messageType = request.messageType
//            )
//        )
//
//        return message.toResponse()
//    }
fun sendMessage(roomId: Long, request: MessageRequest, senderEmail: String): MessageResponse {
    val currentUser = userRepository.findByEmail(senderEmail)
        .orElseThrow { RuntimeException("User not found: $senderEmail") }
    val room = roomRepository.findById(roomId)
        .orElseThrow { NoSuchElementException("Room not found") }

    if (!room.members.contains(currentUser))
        throw IllegalArgumentException("You are not a member of this room")

    val message = messageRepository.save(
        Message(
            room = room,
            sender = currentUser,
            content = request.content,
            messageType = request.messageType
        )
    )
    return message.toResponse()
}

    fun getMessages(roomId: Long, page: Int, size: Int): PagedResponse<MessageResponse> {
        val room = roomRepository.findById(roomId)
            .orElseThrow { NoSuchElementException("Room not found") }

        val pageable = PageRequest.of(page, size, Sort.by(Sort.Direction.DESC, "sentAt"))
        val result = messageRepository.findByRoomAndIsDeletedFalseOrderBySentAtDesc(room, pageable)

        return PagedResponse(
            content = result.content.map { it.toResponse() },
            page = result.number,
            size = result.size,
            totalElements = result.totalElements,
            totalPages = result.totalPages,
            last = result.isLast
        )
    }

    fun deleteMessage(messageId: Long) {
        val currentUser = authUtils.getCurrentUser()
        val message = messageRepository.findById(messageId)
            .orElseThrow { NoSuchElementException("Message not found") }

        if (message.sender.id != currentUser.id)
            throw IllegalAccessException("You can only delete your own messages")

        message.isDeleted = true
        messageRepository.save(message)
    }

    fun editMessage(messageId: Long, content: String): MessageResponse {
        val currentUser = authUtils.getCurrentUser()
        val message = messageRepository.findById(messageId)
            .orElseThrow { NoSuchElementException("Message not found") }

        if (message.sender.id != currentUser.id)
            throw IllegalAccessException("You can only edit your own messages")

        message.content = content
        message.editedAt = Instant.now()
        return messageRepository.save(message).toResponse()
    }

    private fun Message.toResponse() = MessageResponse(
        id = id,
        content = if (isDeleted) "This message was deleted" else content,
        messageType = messageType,
        sender = UserSummary(
            id = sender.id,
            username = sender.username,
            displayName = sender.displayName,
            isOnline = presenceService.isOnline(sender.id)
        ),
        roomId = room.id,
        sentAt = sentAt,
        editedAt = editedAt,
        isDeleted = isDeleted
    )
}