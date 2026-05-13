package com.chatApp.controller

import com.chatApp.dto.MessageResponse
import com.chatApp.dto.PagedResponse
import com.chatApp.service.MessageService
import io.swagger.v3.oas.annotations.Operation
import io.swagger.v3.oas.annotations.security.SecurityRequirement
import io.swagger.v3.oas.annotations.tags.Tag
import org.springframework.http.ResponseEntity
import org.springframework.web.bind.annotation.*

@RestController
@RequestMapping("/api/rooms/{roomId}/messages")
@Tag(name = "Messages")
@SecurityRequirement(name = "Bearer Authentication")
class MessageController(private val messageService: MessageService) {

    @GetMapping
    @Operation(summary = "Get message history for a room")
    fun getMessages(
        @PathVariable roomId: Long,
        @RequestParam(defaultValue = "0") page: Int,
        @RequestParam(defaultValue = "50") size: Int
    ): ResponseEntity<PagedResponse<MessageResponse>> =
        ResponseEntity.ok(messageService.getMessages(roomId, page, size))

    @DeleteMapping("/{messageId}")
    @Operation(summary = "Delete a message")
    fun deleteMessage(
        @PathVariable roomId: Long,
        @PathVariable messageId: Long
    ): ResponseEntity<Void> {
        messageService.deleteMessage(messageId)
        return ResponseEntity.noContent().build()
    }

    @PutMapping("/{messageId}")
    @Operation(summary = "Edit a message")
    fun editMessage(
        @PathVariable roomId: Long,
        @PathVariable messageId: Long,
        @RequestBody body: Map<String, String>
    ): ResponseEntity<MessageResponse> =
        ResponseEntity.ok(messageService.editMessage(messageId, body["content"] ?: ""))
}