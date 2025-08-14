package com.anik.chatnow.data.repository

import android.util.Log
import androidx.paging.ExperimentalPagingApi
import androidx.paging.Pager
import androidx.paging.PagingConfig
import androidx.paging.PagingData
import com.anik.chatnow.data.local.db.AppDatabase
import com.anik.chatnow.data.local.db.UserDao
import com.anik.chatnow.data.local.entity.UserEntity
import com.anik.chatnow.data.remote.paging.ContactsRemoteMediator
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.ListenerRegistration
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import javax.inject.Inject


class ContactsRepositoryImpl @Inject constructor(
    private val db: AppDatabase,
    private val auth: FirebaseAuth,
    private val userDao: UserDao,
    private val firestore: FirebaseFirestore,
) : ContactsRepository {

    private val users = firestore.collection("users")


    override suspend fun updateUserEntity(uid: String, onlineStatus: Boolean, lastSeen: Long?) {
        userDao.updateUser(uid = uid, onlineStatus = onlineStatus, lastSeen!!)
    }

    override fun observeAllUsersStatus(onChange: (String, Boolean, Long?) -> Unit): ListenerRegistration {
        return users.addSnapshotListener { snapshot, _ ->
            snapshot?.documents?.forEach { document ->
                val uid = document.id
                val onlineStatus = document.getBoolean("onlineStatus") == true
                val lastSeen = document.getLong("lastSeen")
                onChange(uid, onlineStatus, lastSeen)
            }
        }
    }

    @OptIn(ExperimentalPagingApi::class)
    override fun getAllUsers(): Flow<PagingData<UserEntity>> {
        return Pager(
            config = PagingConfig(pageSize = 20), remoteMediator = ContactsRemoteMediator(
                db, auth, userDao, firestore
            ), pagingSourceFactory = { db.userDao().getAllUsersPage() }).flow
    }


    override suspend fun getUser(uid: String): Flow<UserEntity> {
        return try {
            val user = db.userDao().getUser(uid)
            return user
        } catch (e: Exception) {
            Log.e("Chat", e.message.toString())
            flow { emit(UserEntity()) }
        }

    }


}