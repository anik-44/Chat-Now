package com.anik.chatnow.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity("message_remote_keys")
data class MessageRemoteKeyEntity(
    @PrimaryKey
    val messageId: String,
    val timestamp: Long?,
)
