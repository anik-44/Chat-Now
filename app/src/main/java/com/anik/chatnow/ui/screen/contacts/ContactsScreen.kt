package com.anik.chatnow.ui.screen.contacts

import android.util.Log
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.ListItem
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.paging.LoadState
import androidx.paging.compose.collectAsLazyPagingItems
import coil.compose.AsyncImage
import com.anik.chatnow.viewmodel.contacts.ContactsViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ContactsScreen(
    navigateToChats: (uid: String) -> Unit,
    contactsViewModel: ContactsViewModel = hiltViewModel<ContactsViewModel>(),
) {
    LaunchedEffect(Unit) {
        contactsViewModel.trackPresence()
    }

    val users = contactsViewModel.users.collectAsLazyPagingItems()

    when (users.loadState.refresh) {
        is LoadState.Loading -> {
            Box(
                modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center
            ) {
                CircularProgressIndicator()
            }

        }

        is LoadState.Error -> {
            Log.d("Chat", ((users.loadState.refresh as LoadState.Error).error.toString()))
        }

        else -> {
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(vertical = 1.dp)
            ) {
                items(users.itemCount) { index ->
                    val user = users[index]
                    user?.apply {
                        ListItem(
                            modifier = Modifier.clickable(
                                onClick = {
                                    navigateToChats(user.uid)
                                }), leadingContent = {
                                AsyncImage(
                                    model = user.imageUrl,
                                    contentDescription = "${user.name}'s profile picture",
                                    modifier = Modifier
                                        .size(48.dp)
                                        .clip(CircleShape)
                                        .border(0.5.dp, Color.Gray, CircleShape),
                                    contentScale = ContentScale.Crop
                                )
                            }, headlineContent = {
                                Text(
                                    user.name, style = MaterialTheme.typography.titleMedium
                                )
                            }, supportingContent = { Text(user.status) },

                            trailingContent = {
                                Box(
                                    modifier = Modifier
                                        .size(12.dp)
                                        .background(
                                            color = if (user.onlineStatus) Color(0xFF4CAF50) else Color.Gray,
                                            shape = CircleShape
                                        )
                                )
                            })
                        HorizontalDivider()
                    }
                }
            }
        }
    }

}



