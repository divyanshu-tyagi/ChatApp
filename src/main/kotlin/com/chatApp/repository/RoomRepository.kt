package com.chatApp.repository

import com.chatApp.domain.Room
import com.chatApp.domain.User
import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.data.jpa.repository.Query

interface RoomRepository: JpaRepository<Room, Long> {

    fun findByName(name: String): Room?
    fun existsByName(name: String): Boolean

    @Query("SELECT r FROM Room r JOIN r.members m WHERE m = :user")
    fun findRoomsByMember(user: User): List<Room>

    @Query("SELECT r FROM Room r WHERE r.name LIKE %:search%")
    fun searchByName(search: String): List<Room>
}