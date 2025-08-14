package com.anik.chatnow.data.local.entity

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    "messages",
    indices = [Index(value = ["timestamp"])]
)

data class MessageEntity(
    @PrimaryKey
    val id: String = "",
    val chatId: String = "",
    val senderId: String = "",
    val receiverId: String = "",
    val message: String = "",
    val read: Boolean = false,
    val timestamp: Long = System.currentTimeMillis(),
)
