package com.anik.chatnow.data.local.db

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.anik.chatnow.data.local.entity.MessageRemoteKeyEntity

@Dao
interface ChatRemoteKeyDao {
    @Query("SELECT * FROM message_remote_keys WHERE messageId = :id")
    suspend fun remoteKeyById(id: String): MessageRemoteKeyEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(keys: List<MessageRemoteKeyEntity>)

    @Query("DELETE FROM message_remote_keys")
    suspend fun clearRemoteKeys()
}