package com.anik.chatnow.ui.screen.chat

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.wrapContentWidth
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Done
import androidx.compose.material.icons.filled.DoneAll
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.anik.chatnow.data.local.entity.MessageEntity
import com.anik.chatnow.utils.TimeHelper

@Composable
fun MessageBubble(
    message: MessageEntity,
    isSendByUser: Boolean,
) {
    Row(
        modifier = Modifier
            .padding(
                start = 16.dp, end = 16.dp, top = 4.dp, bottom = 4.dp
            )
            .fillMaxWidth()
            .statusBarsPadding()
            .navigationBarsPadding(),
        horizontalArrangement = if (isSendByUser) Arrangement.End else Arrangement.Start,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Card(
            modifier = Modifier.align(Alignment.Bottom),
            shape = RoundedCornerShape(
                topStart = 25.dp, topEnd = 25.dp, bottomEnd = if (isSendByUser)
                    0.dp else 25.dp, bottomStart =
                    if (isSendByUser) 25.dp else 0.dp
            ), colors = CardDefaults.cardColors(
                containerColor = if (isSendByUser) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.secondaryContainer
            ),

            elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
        ) {
            Column(
                modifier = Modifier
                    .padding(12.dp)
                    .wrapContentWidth(),
                Arrangement.SpaceBetween,
            ) {
                Text(
                    text = message.message,
                    style = MaterialTheme.typography.bodyMedium,
                )
                Text(
                    modifier = Modifier
                        .padding(top = 10.dp)
                        .align(Alignment.End),
                    text = TimeHelper.getTime(message.timestamp),
                    style = MaterialTheme.typography.bodySmall,
                )
            }
        }
    }
}
