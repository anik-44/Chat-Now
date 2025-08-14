package com.anik.chatnow.data.local.db

import androidx.room.Database
import androidx.room.RoomDatabase
import com.anik.chatnow.data.local.entity.ChatSummaryEntity
import com.anik.chatnow.data.local.entity.MessageEntity
import com.anik.chatnow.data.local.entity.MessageRemoteKeyEntity
import com.anik.chatnow.data.local.entity.UserEntity

@Database(
    entities = [UserEntity::class, MessageEntity::class, MessageRemoteKeyEntity::class,
        ChatSummaryEntity::class],
    version = 6
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun userDao(): UserDao

    abstract fun chatDao(): ChatDao

    abstract fun chatRemoteKeyDao(): ChatRemoteKeyDao

}
