package com.anik.chatnow.data.repository

import android.util.Log
import androidx.paging.ExperimentalPagingApi
import androidx.paging.Pager
import androidx.paging.PagingConfig
import androidx.paging.PagingData
import androidx.room.withTransaction
import com.anik.chatnow.data.local.db.AppDatabase
import com.anik.chatnow.data.local.entity.ChatSummaryEntity
import com.anik.chatnow.data.local.entity.MessageEntity
import com.anik.chatnow.data.local.entity.MessageRemoteKeyEntity
import com.anik.chatnow.data.remote.paging.ChatRemoteMediator
import com.anik.chatnow.model.Message
import com.anik.chatnow.model.toEntity
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.database.ChildEventListener
import com.google.firebase.database.DataSnapshot
import com.google.firebase.database.DatabaseError
import com.google.firebase.database.FirebaseDatabase
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.SetOptions
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.tasks.await
import javax.inject.Inject

class ChatsRepositoryImpl @Inject constructor(
    private val auth: FirebaseAuth,
    private val firestore: FirebaseFirestore,
    private val db: AppDatabase,
    private val realtimeDB: FirebaseDatabase,
) : ChatsRepository {

    private var messageListener: ChildEventListener? = null
    private val databaseRef = FirebaseDatabase.getInstance().reference

    override fun getChatId(senderId: String, receiverId: String): String {
        return if (senderId < receiverId) {
            "${senderId}_${receiverId}"
        } else {
            "${receiverId}_${senderId}"
        }
    }

    override suspend fun sendMessage(
        receiverId: String,
        message: String,
    ): Result<String> {
        try {
            val senderId = auth.currentUser?.uid

            if (senderId != null) {
                val chatId = getChatId(senderId, receiverId)

                val messagesRef =
                    firestore.collection("chats").document(chatId)
                        .collection("messages")

                val newMessageDoc = messagesRef.document()

                val messageObj = Message(
                    id = newMessageDoc.id,
                    chatId = chatId,
                    senderId = senderId,
                    receiverId = receiverId,
                    message = message,
                )

                val messageMap = messageObj.toMap()

                val realtimeDBRef =
                    realtimeDB.reference.child("chats").child(chatId).child("messages")
                        .child(messageMap["id"].toString())

                Log.d("TAG", realtimeDBRef.toString())

                // realtime
                realtimeDBRef.setValue(messageMap).await()
                Log.d("TAG", messageMap.toString())
                // firestore
                newMessageDoc.set(messageMap).await()


                val chatSummaryMap = mapOf(
                    "timestamp" to messageObj.timestamp,
                    "lastMessage" to messageObj.message,
                    "senderId" to senderId,
                    "receiverId" to receiverId
                )
                firestore.collection("chats").document(chatId).set(
                    chatSummaryMap,
                    SetOptions.merge()
                ).await()

                db.withTransaction {
                    val newMessageEntity = messageObj.toEntity()
                    db.chatDao().insertAll(listOf(newMessageEntity))
                    db.chatRemoteKeyDao().insertAll(
                        listOf(
                            MessageRemoteKeyEntity(
                                messageId = newMessageEntity.id,
                                timestamp = newMessageEntity.timestamp
                            )
                        )
                    )
                    db.chatDao().insertChatSummary(
                        ChatSummaryEntity(
                            chatId,
                            newMessageEntity.message,
                            newMessageEntity.timestamp,
                            0,
                            receiverId,
                            senderId
                        )
                    )
                }

                Log.d("TAG", "Success")
                return Result.success("sent")
            } else {
                return Result.failure(Exception("User not Found"))
            }

        } catch (e: Exception) {
            Log.e("TAG", e.message.toString())
            return Result.failure<String>(e)
        }
    }


    override suspend fun markRead(receiverId: String) {
        val userId = auth.currentUser?.uid
        val chatId = getChatId(userId!!, receiverId)
        db.chatDao().markRead(chatId)

        val messages = firestore.collection("chats").document(chatId).collection("messages")
            .whereEqualTo("read", false).get().await()

        for (doc in messages.documents) {
            doc.reference.update("read", true)
        }
    }


    override fun listenToMessagesForChatId(
        receiverId: String,
        onMessage: (message: Message, chatId: String) -> Unit,
    ) {
        val userId = auth.currentUser?.uid

        val chatId = getChatId(userId!!, receiverId)
        val ref = realtimeDB.reference.child("chats").child(chatId).child("messages")

        messageListener = (object : ChildEventListener {
            override fun onChildAdded(snapshot: DataSnapshot, previousChildName: String?) {
                val msg = snapshot.getValue(Message::class.java)
                if (msg != null && msg.receiverId == userId && !msg.read) {
                    onMessage(msg, chatId)
                }
            }

            override fun onCancelled(error: DatabaseError) {}
            override fun onChildChanged(snapshot: DataSnapshot, previousChildName: String?) {}
            override fun onChildRemoved(snapshot: DataSnapshot) {}
            override fun onChildMoved(snapshot: DataSnapshot, previousChildName: String?) {}
        })
        ref.addChildEventListener(messageListener!!)
    }

    override suspend fun saveMessage(message: Message, chatId: String) {
        val userId = auth.currentUser?.uid
        db.withTransaction {
            db.chatDao().insertMessage(message.toEntity())
            db.chatRemoteKeyDao().insertAll(
                listOf(
                    MessageRemoteKeyEntity(
                        message.id,
                        message.timestamp
                    )
                )
            )
            db.chatDao().incrementUnread(chatId)
            if (message.receiverId == userId && !message.read) {
                db.chatDao().updateChatSummary(
                    chatId = chatId,
                    lastMessage = message.message,
                    timestamp = message.timestamp,
                )
            }


        }
    }

    override fun clearListeners() {
        messageListener?.let {
            databaseRef.removeEventListener(it)
            messageListener = null
        }
    }

    @OptIn(ExperimentalPagingApi::class)
    override fun getAllMessages(chatPartnerUid: String): Flow<PagingData<MessageEntity>> {
        val senderId = auth.currentUser?.uid
        val chatId = getChatId(senderId.toString(), chatPartnerUid)

        return Pager(
            config = PagingConfig(pageSize = 20),
            remoteMediator = ChatRemoteMediator(chatId, db, firestore),
            pagingSourceFactory = { db.chatDao().getAllMessagesPage() }).flow
    }


    override fun getChatSummaries(): Flow<List<ChatSummaryEntity>> = db.chatDao().getChatSummaries()
}