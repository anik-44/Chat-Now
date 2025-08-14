package com.anik.chatnow.data.local.db

import androidx.paging.PagingSource
import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.anik.chatnow.data.local.entity.ChatSummaryEntity
import com.anik.chatnow.data.local.entity.MessageEntity
import com.anik.chatnow.model.Message
import com.google.firebase.Timestamp
import kotlinx.coroutines.flow.Flow

@Dao
interface ChatDao {
    @Query("SELECT * FROM messages ORDER BY timestamp DESC")
    fun getAllMessagesPage(): PagingSource<Int, MessageEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(messages: List<MessageEntity>)

    @Query("DELETE FROM messages")
    suspend fun clearAll()

//    @Query("SELECT * FROM messages WHERE id=:messageId ORDER BY timestamp DESC LIMIT 1")
//    suspend fun getLatestMessage(messageId: String): MessageEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertMessage(message: MessageEntity)

//    @Query("SELECT * FROM messages WHERE chatId = :chatId ORDER BY timestamp")
//    fun getMessages(chatId: String): Flow<List<MessageEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertChatSummary(summary: ChatSummaryEntity)

    @Query("SELECT * FROM chat_summaries ORDER BY timestamp DESC")
    fun getChatSummaries(): Flow<List<ChatSummaryEntity>>

    @Query("UPDATE chat_summaries SET unreadCount = unreadCount + 1 WHERE chatId = :chatId")
    suspend fun incrementUnread(chatId: String)

    @Query("UPDATE chat_summaries SET unreadCount = 0 WHERE chatId = :chatId")
    suspend fun markRead(chatId: String)

    @Query("UPDATE chat_summaries SET lastMessage = :lastMessage, timestamp = :timestamp WHERE chatId = :chatId")
    suspend fun updateChatSummary(chatId: String, lastMessage: String, timestamp: Long)

    @Query("SELECT * FROM chat_summaries WHERE chatId = :chatId LIMIT 1")
    suspend fun getChatSummary(chatId: String): ChatSummaryEntity
}