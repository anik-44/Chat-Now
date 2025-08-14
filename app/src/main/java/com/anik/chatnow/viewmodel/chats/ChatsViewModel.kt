package com.anik.chatnow.viewmodel.chats

import android.util.Log
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.paging.cachedIn
import com.anik.chatnow.data.local.db.AppDatabase
import com.anik.chatnow.data.local.entity.MessageEntity
import com.anik.chatnow.data.local.entity.UserEntity
import com.anik.chatnow.data.repository.ChatsRepository
import com.anik.chatnow.data.repository.ContactsRepository
import com.anik.chatnow.model.Message
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.ListenerRegistration
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class ChatsViewModel @Inject constructor(
    private val chatsRepository: ChatsRepository,
    private val contactsRepository: ContactsRepository,
    savedStateHandle: SavedStateHandle,
    private val auth: FirebaseAuth,
    private val db: AppDatabase,
) : ViewModel() {

    val chatPartnerUid = checkNotNull(savedStateHandle["uid"])
    private val _chatPartnerDetails = MutableStateFlow<UserEntity>(UserEntity())
    val chatPartnerDetails = _chatPartnerDetails.asStateFlow()

    private val _messageText = MutableStateFlow<String>("")
    val messageText = _messageText.asStateFlow()

    val messages = chatsRepository.getAllMessages(
        chatPartnerUid.toString()
    ).cachedIn(viewModelScope)


    init {
        fetchChatPartnerDetails()
    }

    fun fetchChatPartnerDetails() {
        viewModelScope.launch {
            contactsRepository.getUser(uid = chatPartnerUid.toString()).collect { user ->
                _chatPartnerDetails.value = user
            }
        }
    }

    fun sendMessage() {
        if (_messageText.value.isNotBlank()) {
            viewModelScope.launch(Dispatchers.IO) {
                try {
                    val result = chatsRepository.sendMessage(
                        chatPartnerUid.toString(), message = _messageText.value
                    )
                    result.onSuccess {
                        _messageText.value = ""
                    }.onFailure {
                        Log.e("Chat", "Message send failed: ${it.message}")
                    }
                } catch (e: Exception) {
                    Log.e("Chat", "Unexpected error: ${e.message}")
                }
            }
        }
    }

    fun listenForMessages() {
        chatsRepository.listenToMessagesForChatId(chatPartnerUid.toString()) { message, chatId ->
            viewModelScope.launch(Dispatchers.IO) {
                chatsRepository.saveMessage(message, chatId)
            }
        }
    }

    fun clearListener() {
        chatsRepository.clearListeners()

    }

    fun markChatRead() {
        viewModelScope.launch {
            chatsRepository.markRead(chatPartnerUid.toString())
        }
    }

    override fun onCleared() {
        super.onCleared()
        chatsRepository.clearListeners()
    }

    fun updateMessageText(message: String) {
        _messageText.value = message
    }

    fun isSendByUser(message: MessageEntity): Boolean {
        return auth.currentUser?.uid == message.senderId
    }
}