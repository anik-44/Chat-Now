package com.anik.chatnow.data.remote.paging

import android.util.Log
import androidx.paging.ExperimentalPagingApi
import androidx.paging.LoadType
import androidx.paging.PagingState
import androidx.paging.RemoteMediator
import androidx.room.withTransaction
import com.anik.chatnow.data.local.db.AppDatabase
import com.anik.chatnow.data.local.entity.MessageEntity
import com.anik.chatnow.data.local.entity.MessageRemoteKeyEntity
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.Query
import kotlinx.coroutines.tasks.await
import javax.inject.Inject

@OptIn(ExperimentalPagingApi::class)
class ChatRemoteMediator @Inject constructor(
    private val chatId: String,
    private val db: AppDatabase,
    private val firestore: FirebaseFirestore,
) : RemoteMediator<Int, MessageEntity>() {
    override suspend fun load(
        loadType: LoadType,
        state: PagingState<Int, MessageEntity>,
    ): MediatorResult {
        val chatDao = db.chatDao()
        val chatRemoteKeyDao = db.chatRemoteKeyDao()


        return try {
            val pageSize = state.config.pageSize
            val currentKey = when (loadType) {
                LoadType.REFRESH -> null
                LoadType.PREPEND -> state.firstItemOrNull()?.let {
                    chatRemoteKeyDao.remoteKeyById(it.id)?.timestamp
                }

                LoadType.APPEND -> state.lastItemOrNull()?.let {
                    chatRemoteKeyDao.remoteKeyById(it.id)?.timestamp
                }
            }

            var query =
                firestore.collection("chats").document(chatId).collection("messages").orderBy(
                    "timestamp",
                    Query.Direction.DESCENDING
                ).limit(pageSize.toLong())


            if (loadType == LoadType.PREPEND && currentKey != null) {
                query = query.endBefore(currentKey)
            } else if (loadType == LoadType.APPEND && currentKey != null) {
                query = query.startAfter(currentKey)
            }

            val snapshot = query.get().await()
            val messages = snapshot.documents.mapNotNull {
                it.toObject(MessageEntity::class.java)
            }

            db.withTransaction {
                if (loadType == LoadType.REFRESH) {
                    chatDao.clearAll()
                    chatRemoteKeyDao.clearRemoteKeys()
                }
                chatDao.insertAll(messages)
                val keys = messages.map {
                    MessageRemoteKeyEntity(it.id, it.timestamp)
                }
                chatRemoteKeyDao.insertAll(keys)
            }

            return MediatorResult.Success(messages.size < pageSize)
        } catch (e: Exception) {
            return MediatorResult.Error(e)
        }
    }
}