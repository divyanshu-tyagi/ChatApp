package com.chatApp.service

import org.springframework.data.redis.core.RedisTemplate
import org.springframework.stereotype.Service
import java.time.Duration

@Service
class PresenceService(
    private val redisTemplate: RedisTemplate<String, String>
) {
    private val ONLINE_PREFIX = "online:"
    private val TTL = Duration.ofMinutes(5)

    fun setOnline(userId: Long) {
        redisTemplate.opsForValue().set("$ONLINE_PREFIX$userId", "true", TTL)
    }

    fun setOffline(userId: Long) {
        redisTemplate.delete("$ONLINE_PREFIX$userId")
    }

    fun isOnline(userId: Long): Boolean {
        return redisTemplate.hasKey("$ONLINE_PREFIX$userId") == true
    }

    fun getOnlineUsers(userIds: List<Long>): Set<Long> {
        return userIds.filter { isOnline(it) }.toSet()
    }

    fun refreshPresence(userId: Long) {
        redisTemplate.expire("$ONLINE_PREFIX$userId", TTL)
    }
}