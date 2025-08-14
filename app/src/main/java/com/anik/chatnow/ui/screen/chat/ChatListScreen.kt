package com.anik.chatnow.ui.screen.chat

import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.HorizontalDivider
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.ui.Modifier
import androidx.hilt.navigation.compose.hiltViewModel
import com.anik.chatnow.model.User
import com.anik.chatnow.viewmodel.chats.ChatListViewModel
import com.anik.chatnow.viewmodel.chats.ChatsViewModel


@Composable
fun ChatListScreen(
    chatListViewModel: ChatListViewModel = hiltViewModel(),
) {

    val chats = chatListViewModel.chatSummaries.collectAsState().value
    val chatPartnerDetails = chatListViewModel.chatPartnerDetails.collectAsState().value

    LazyColumn(modifier = Modifier.fillMaxSize()) {
        items(chats) { chatSummary ->
            val user = chatPartnerDetails[chatSummary.receiverId]
            if (user != null) {
                ChatListItem(
                    userImage = user.imageUrl,
                    title = user.name,
                    time = "",
                    subtitle = chatSummary.lastMessage,
                    count = chatSummary.unreadCount
                ) {}
                HorizontalDivider()
            }

        }
    }

}