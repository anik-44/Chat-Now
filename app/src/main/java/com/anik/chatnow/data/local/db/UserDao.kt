package com.anik.chatnow.data.local.db

import androidx.paging.PagingSource
import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.anik.chatnow.data.local.entity.UserEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface UserDao {

    @Query("SELECT * FROM users ORDER BY name ASC")
    fun getAllUsersPage(): PagingSource<Int, UserEntity>

    @Insert(entity = UserEntity::class, onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAllUsers(users: List<UserEntity>)

    @Query("DELETE FROM users")
    suspend fun clearAll()

    @Query("SELECT * FROM users WHERE uid = :uid LIMIT 1")
    fun getUser(uid: String): Flow<UserEntity>

    @Query("UPDATE users SET onlineStatus = :onlineStatus, lastSeen = :lastSeen WHERE uid = :uid")
    suspend fun updateUser(uid: String, onlineStatus: Boolean, lastSeen: Long)

    @Query("SELECT * FROM users WHERE uid IN (:uids)")
    suspend fun getUsersByUids(uids: List<String>): List<UserEntity>
}