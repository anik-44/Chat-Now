package com.anik.chatnow.data.remote.paging

import androidx.paging.ExperimentalPagingApi
import androidx.paging.LoadType
import androidx.paging.PagingState
import androidx.paging.RemoteMediator
import androidx.room.withTransaction
import com.anik.chatnow.data.local.db.AppDatabase
import com.anik.chatnow.data.local.db.UserDao
import com.anik.chatnow.data.local.entity.UserEntity
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.model.Document
import kotlinx.coroutines.tasks.await
import javax.inject.Inject

//
@OptIn(ExperimentalPagingApi::class)
class ContactsRemoteMediator @Inject constructor(
    private val db: AppDatabase,
    private val auth: FirebaseAuth,
    private val userDao: UserDao,
    private val firestore: FirebaseFirestore,
) : RemoteMediator<Int, UserEntity>() {

    override suspend fun load(
        loadType: LoadType,
        state: PagingState<Int, UserEntity>,
    ): MediatorResult {

        try {
            val lastItem = state.lastItemOrNull()
            val currentUserUid = auth.currentUser?.uid

            val query =
                firestore.collection("users").whereNotEqualTo("uid", currentUserUid).orderBy("name")
                    .apply {
                        when (loadType) {
                            LoadType.REFRESH -> {
                                limit(state.config.pageSize.toLong())
                            }

                            LoadType.PREPEND -> return MediatorResult.Success(endOfPaginationReached = true)
                            LoadType.APPEND -> {
                                if (lastItem == null) {
                                    return MediatorResult.Success(endOfPaginationReached = true)
                                }
                                startAfter(lastItem.uid).limit(state.config.pageSize.toLong())
                            }
                        }

                    }

            val snapshot = query.get().await()
            val users = snapshot.documents.mapNotNull {
                it.toObject(UserEntity::class.java)
            }

            db.withTransaction {
                userDao.insertAllUsers(users)
            }

            return MediatorResult.Success(endOfPaginationReached = users.isEmpty())
        } catch (e: Exception) {
            return MediatorResult.Error(e)
        }
    }

//    fun DocumentSnapshot.toUserEntity() {
//
//
//    }

}