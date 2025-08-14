package com.anik.chatnow.model

import com.anik.chatnow.data.local.entity.MessageEntity
import com.google.firebase.firestore.FieldValue

data class Message(
    val id: String = "",
    val chatId: String = "",
    val senderId: String = "",
    val receiverId: String = "",
    val message: String = "",
    val read: Boolean = false,
    val timestamp: Long = System.currentTimeMillis(),
) {
    fun toMap(): Map<String, Any> {
        val data = mutableMapOf<String, Any>(
            "id" to id,
            "chatId" to chatId,
            "senderId" to senderId,
            "receiverId" to receiverId,
            "message" to message,
            "read" to read
        )
        if (timestamp == null) {
            data["timestamp"] = FieldValue.serverTimestamp()
        } else {
            data["timestamp"] = timestamp
        }

        return data
    }
}

fun Message.toEntity() = MessageEntity(
    id, chatId, senderId, receiverId, message, read, timestamp
)
