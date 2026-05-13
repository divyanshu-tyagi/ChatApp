package com.chatApp.controller

import com.chatApp.dto.CreateRoomRequest
import com.chatApp.dto.RoomResponse
import com.chatApp.service.RoomService
import io.swagger.v3.oas.annotations.Operation
import io.swagger.v3.oas.annotations.security.SecurityRequirement
import io.swagger.v3.oas.annotations.tags.Tag
import org.springframework.http.ResponseEntity
import org.springframework.web.bind.annotation.*

@RestController
@RequestMapping("/api/rooms")
@Tag(name = "Rooms")
@SecurityRequirement(name = "Bearer Authentication")
class RoomController(private val roomService: RoomService) {

    @PostMapping
    @Operation(summary = "Create a new chat room")
    fun createRoom(@RequestBody request: CreateRoomRequest): ResponseEntity<RoomResponse> =
        ResponseEntity.ok(roomService.createRoom(request))

    @GetMapping
    @Operation(summary = "Get all rooms")
    fun getAllRooms(): ResponseEntity<List<RoomResponse>> =
        ResponseEntity.ok(roomService.getAllRooms())

    @GetMapping("/search")
    @Operation(summary = "Search rooms by name")
    fun searchRooms(@RequestParam q: String): ResponseEntity<List<RoomResponse>> =
        ResponseEntity.ok(roomService.searchRooms(q))

    @GetMapping("/my")
    @Operation(summary = "Get my rooms")
    fun getMyRooms(): ResponseEntity<List<RoomResponse>> =
        ResponseEntity.ok(roomService.getMyRooms())

    @GetMapping("/{id}")
    @Operation(summary = "Get room by ID")
    fun getRoom(@PathVariable id: Long): ResponseEntity<RoomResponse> =
        ResponseEntity.ok(roomService.getRoomById(id))

    @PostMapping("/{id}/join")
    @Operation(summary = "Join a room")
    fun joinRoom(@PathVariable id: Long): ResponseEntity<RoomResponse> =
        ResponseEntity.ok(roomService.joinRoom(id))

    @DeleteMapping("/{id}/leave")
    @Operation(summary = "Leave a room")
    fun leaveRoom(@PathVariable id: Long): ResponseEntity<Void> {
        roomService.leaveRoom(id)
        return ResponseEntity.noContent().build()
    }
}