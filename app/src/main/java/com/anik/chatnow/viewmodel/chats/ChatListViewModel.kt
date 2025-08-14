package com.anik.chatnow.viewmodel.chats

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.anik.chatnow.data.local.db.AppDatabase
import com.anik.chatnow.data.local.entity.UserEntity
import com.anik.chatnow.data.repository.ChatsRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class ChatListViewModel @Inject constructor(
    private val chatsRepository: ChatsRepository,
    private val db: AppDatabase,
) : ViewModel() {

    val chatSummaries = chatsRepository.getChatSummaries()
        .stateIn(viewModelScope, SharingStarted.Eagerly, emptyList())

    private val _chatPartnerDetails = MutableStateFlow<Map<String, UserEntity>>(emptyMap())
    val chatPartnerDetails: StateFlow<Map<String, UserEntity>> = _chatPartnerDetails

    fun getUserDetails() {
        viewModelScope.launch(Dispatchers.IO) {
            chatSummaries.collect { summaries ->
                val uids = summaries.map { it.receiverId }.distinct()

                val users = db.userDao().getUsersByUids(uids) // You need this query defined
                _chatPartnerDetails.value = users.associateBy { it.uid }
            }
        }
    }

}
