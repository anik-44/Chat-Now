package com.anik.chatnow.data.repository

import androidx.paging.PagingData
import com.anik.chatnow.data.local.entity.ChatSummaryEntity
import com.anik.chatnow.data.local.entity.MessageEntity
import com.anik.chatnow.model.Message
import kotlinx.coroutines.flow.Flow

interface ChatsRepository {
    fun getChatId(senderId: String, receiverId: String): String

    suspend fun sendMessage(
        receiverId: String,
        message: String,
    ): Result<String>

    fun getAllMessages(chatId: String): Flow<PagingData<MessageEntity>>

    suspend fun markRead(receiverId: String)

    fun listenToMessagesForChatId(
        receiverId: String,
        onMessage: (message: Message, chatId: String) -> Unit,
    )
    suspend fun saveMessage(message: Message, chatId: String)

    fun clearListeners()

    fun getChatSummaries(): Flow<List<ChatSummaryEntity>>
}