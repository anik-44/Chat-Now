package com.anik.chatnow.data.repository

import android.net.Uri

interface UserRepository {
    suspend fun uploadProfileImage(uri: Uri): Result<String>

    suspend fun createProfile(
        name: String,
        imageUrl: String,
        thumbnail: String,
        status: String,
        onlineStatus: Boolean,
    )

    suspend fun setOnlineStatus(isOnline: Boolean)
}