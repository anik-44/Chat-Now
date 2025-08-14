package com.anik.chatnow.ui.screen.chat

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.Send
import androidx.compose.material.icons.filled.SentimentSatisfied
import androidx.compose.material3.Card
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.paging.compose.collectAsLazyPagingItems
import coil.compose.AsyncImage
import com.anik.chatnow.R
import com.anik.chatnow.utils.TimeHelper
import com.anik.chatnow.viewmodel.chats.ChatsViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ChatScreen(
    modifier: Modifier = Modifier,
    navigateBack: () -> Unit,
    chatsViewModel: ChatsViewModel = hiltViewModel(),
) {

    val chatPartnerDetails by chatsViewModel.chatPartnerDetails.collectAsState()
    val messageText by chatsViewModel.messageText.collectAsState()

    LaunchedEffect(chatPartnerDetails.uid) {
        chatsViewModel.markChatRead()
        chatsViewModel.listenForMessages()
    }

    DisposableEffect(chatPartnerDetails.uid) {
        onDispose {
            chatsViewModel.clearListener()
        }
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .statusBarsPadding()
            .navigationBarsPadding()
            .imePadding(),
        verticalArrangement = Arrangement.SpaceBetween
    ) {
        TopAppBar(
            title = {

                Row(verticalAlignment = Alignment.CenterVertically) {
                    AsyncImage(
                        model = chatPartnerDetails.thumbNail,
                        contentDescription = null,
                        modifier = Modifier
                            .size(40.dp)
                            .clip(CircleShape)
                            .border(1.dp, Color.Gray, CircleShape),
                        contentScale = ContentScale.Crop
                    )
                    Spacer(modifier = Modifier.width(10.dp))
                    Column {
                        Text(
                            text = chatPartnerDetails.name,
                            color = MaterialTheme.colorScheme.primary,
                            fontSize = 24.sp,
                            fontWeight = FontWeight.Bold
                        )

                        Text(
                            text = if (chatPartnerDetails.onlineStatus) "online" else {
                                TimeHelper.getTimeAgo(chatPartnerDetails.lastSeen).toString()
                            },
                            color = MaterialTheme.colorScheme.secondary,
                            fontSize = 12.sp
                        )
                    }
                }
            },
            navigationIcon = {
                IconButton(onClick = {
                    navigateBack()
                }) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = stringResource(R.string.back_button_icon),
                        modifier = Modifier.padding(horizontal = 12.dp),
                        tint = MaterialTheme.colorScheme.onBackground
                    )
                }
            },
        )
        HorizontalDivider()

        MessagesContainer(
            modifier = Modifier.weight(1f),
            chatsViewModel = chatsViewModel,
        )

        ChatInputBox(
            message = messageText,
            onMessageChange = { chatsViewModel.updateMessageText(it) },
            onSendClick = { chatsViewModel.sendMessage() })
    }
}

@Composable
fun MessagesContainer(
    modifier: Modifier,
    chatsViewModel: ChatsViewModel,
) {
    val messages = chatsViewModel.messages.collectAsLazyPagingItems()

    LazyColumn(
        modifier = modifier
            .fillMaxWidth()
            .padding(bottom = 8.dp), reverseLayout = true
    ) {
        items(messages.itemCount) { index ->
            val message = messages[index]
            if (message != null) {
                MessageBubble(
                    message = message,
                    isSendByUser = chatsViewModel.isSendByUser(message)
                )
            }
        }
    }
}

@Composable
fun ChatInputBox(
    message: String,
    onMessageChange: (String) -> Unit,
    onSendClick: () -> Unit,
) {

    val isDarkTheme = isSystemInDarkTheme()
    val textColor = if (isDarkTheme) Color.White else Color.Black

    Surface(
        tonalElevation = 4.dp,
        shadowElevation = 2.dp,
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier
                .padding(horizontal = 10.dp, vertical = 5.dp)
                .fillMaxWidth(),
        ) {
            Card(
                shape = RoundedCornerShape(30.dp), modifier = Modifier.weight(1f)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Start,
                    modifier = Modifier.padding(horizontal = 0.dp, vertical = 4.dp)
                ) {
                    // Emoji Selector
                    IconButton(
                        onClick = {},
                    ) {
                        Icon(
                            imageVector = Icons.Filled.SentimentSatisfied,
                            contentDescription = stringResource(R.string.emoji)
                        )

                    }

                    BasicTextField(
                        value = message,
                        onValueChange = onMessageChange,
                        modifier = Modifier
                            .weight(1f)
                            .align(Alignment.CenterVertically),
                        textStyle = MaterialTheme.typography.bodyMedium.copy(color = textColor),
                        cursorBrush = SolidColor(MaterialTheme.colorScheme.primary),
                        decorationBox = { innerTextField ->
                            if (message.isEmpty()) {
                                Text(stringResource(R.string.type_your_message), color = Color.Gray)
                            }
                            innerTextField()
                        },
                    )
                }
            }

            IconButton(
                onClick = onSendClick, modifier = Modifier
                    .padding(start = 8.dp)
                    .size(70.dp)
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Rounded.Send,
                    tint = MaterialTheme.colorScheme.primary,
                    contentDescription = stringResource(R.string.send)
                )
            }
        }
    }
}
