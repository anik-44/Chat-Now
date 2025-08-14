package com.anik.chatnow.model

data class User(
    val name: String,
    val uid: String,
    val imageUrl: String,
    val thumbNail: String,
    val status: String,
    val onlineStatus: Boolean,
    val lastSeen: Long,
    val chatIds: List<String>,
) {
    constructor() : this("", "", "", "", "Hey there !", false, System.currentTimeMillis(), listOf())
}