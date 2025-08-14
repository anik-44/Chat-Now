package com.anik.chatnow.model

data class ChatSummary(
    val chatId: String = "",
    val lastMessage: String = "",
    val timestamp: Long = 0,
    val unreadCount: Int = 0,
    val receiverId: String = "",
    val senderId: String = "",
)