package com.anik.chatnow.data.repository

import androidx.paging.PagingData
import com.anik.chatnow.data.local.entity.UserEntity
import com.google.firebase.firestore.ListenerRegistration
import kotlinx.coroutines.flow.Flow

interface ContactsRepository {
    fun getAllUsers(): Flow<PagingData<UserEntity>>

    suspend fun getUser(uid: String): Flow<UserEntity>

    fun observeAllUsersStatus(onChange: (String, Boolean, Long?) -> Unit): ListenerRegistration

    suspend fun updateUserEntity(uid: String, onlineStatus: Boolean, lastSeen: Long?)

}