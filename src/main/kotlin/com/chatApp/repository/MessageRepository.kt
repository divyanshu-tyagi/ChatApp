package com.chatApp.repository

import com.chatApp.domain.Message
import com.chatApp.domain.Room
import org.springframework.data.domain.Page
import org.springframework.data.domain.Pageable
import org.springframework.data.jpa.repository.JpaRepository

interface MessageRepository: JpaRepository<Message, Long> {
    fun findByRoomAndIsDeletedFalseOrderBySentAtDesc(
        room: Room,
        pageable: Pageable
    ): Page<Message>

    fun countByRoomAndIsDeletedFalse(room: Room): Long
}