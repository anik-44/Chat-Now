package com.anik.chatnow.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "users")
data class UserEntity(
    @PrimaryKey val uid: String,
    val name: String,
    val imageUrl: String,
    val thumbNail: String,
    val status: String,
    val onlineStatus: Boolean,
    val lastSeen: Long,
) {
    constructor() : this("", "", "", "", "", false, 0)
}
