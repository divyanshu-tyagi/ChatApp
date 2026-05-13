package com.chatApp.service

import com.chatApp.domain.Room
import com.chatApp.dto.CreateRoomRequest
import com.chatApp.dto.RoomResponse
import com.chatApp.dto.UserSummary
import com.chatApp.repository.RoomRepository
import com.chatApp.repository.UserRepository
import com.chatApp.security.AuthUtils
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional

@Service
@Transactional
class RoomService(
    private val roomRepository: RoomRepository,
    private val userRepository: UserRepository,
    private val authUtils: AuthUtils,
    private val presenceService: PresenceService
) {

    fun createRoom(request: CreateRoomRequest): RoomResponse {
        val currentUser = authUtils.getCurrentUser()
        if (roomRepository.existsByName(request.name))
            throw IllegalArgumentException("Room name already taken")

        val room = roomRepository.save(
            Room(
                name = request.name,
                description = request.description,
                createdBy = currentUser
            ).also { it.members.add(currentUser) }
        )
        return room.toResponse()
    }

    fun getAllRooms(): List<RoomResponse> {
        return roomRepository.findAll().map { it.toResponse() }
    }

    fun searchRooms(query: String): List<RoomResponse> {
        return roomRepository.searchByName(query).map { it.toResponse() }
    }

    fun joinRoom(roomId: Long): RoomResponse {
        val currentUser = authUtils.getCurrentUser()
        val room = roomRepository.findById(roomId)
            .orElseThrow { NoSuchElementException("Room not found") }
        room.members.add(currentUser)
        return roomRepository.save(room).toResponse()
    }

    fun leaveRoom(roomId: Long) {
        val currentUser = authUtils.getCurrentUser()
        val room = roomRepository.findById(roomId)
            .orElseThrow { NoSuchElementException("Room not found") }
        room.members.remove(currentUser)
        roomRepository.save(room)
    }

    fun getMyRooms(): List<RoomResponse> {
        val currentUser = authUtils.getCurrentUser()
        return roomRepository.findRoomsByMember(currentUser).map { it.toResponse() }
    }

    fun getRoomById(roomId: Long): RoomResponse {
        return roomRepository.findById(roomId)
            .orElseThrow { NoSuchElementException("Room not found") }
            .toResponse()
    }

    private fun Room.toResponse() = RoomResponse(
        id = id,
        name = name,
        description = description,
        createdBy = UserSummary(
            id = createdBy.id,
            username = createdBy.username,
            displayName = createdBy.displayName,
            isOnline = presenceService.isOnline(createdBy.id)
        ),
        memberCount = members.size,
        createdAt = createdAt
    )
}