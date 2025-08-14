package com.anik.chatnow.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "chat_summaries")
data class ChatSummaryEntity(
    @PrimaryKey val chatId: String,
    val lastMessage: String,
    val timestamp: Long,
    val unreadCount: Int,
    val receiverId: String,
    val senderId: String,
)
