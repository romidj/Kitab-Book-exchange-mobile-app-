package com.wonderfood.kitablastversion.features.chat

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.wonderfood.kitablastversion.ui.theme.PrimaryColor
import java.text.SimpleDateFormat
import java.util.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ChatListScreen(
    viewModel: ChatViewModel = viewModel(),
    onChatClick: (String, String, String) -> Unit,
    onBackClick: () -> Unit
) {
    val conversations by viewModel.conversations.collectAsState()
    val users by viewModel.users.collectAsState()
    val isLoadingUsers = viewModel.isLoading
    var showNewChatSheet by remember { mutableStateOf(false) }
    val currentUserId = viewModel.getUserId()

    LaunchedEffect(currentUserId) {
        if (currentUserId != null) viewModel.refreshConversations()
    }
    LaunchedEffect(showNewChatSheet) {
        if (showNewChatSheet) viewModel.loadUsers()
    }

    if (showNewChatSheet) {
        ModalBottomSheet(
            onDismissRequest = { showNewChatSheet = false },
            containerColor = Color.White
        ) {
            Column(modifier = Modifier.fillMaxWidth().padding(16.dp)) {
                Text("New Message", fontWeight = FontWeight.Bold, fontSize = 18.sp, color = Color(0xFF1A1A1A), modifier = Modifier.padding(bottom = 16.dp))
                if (isLoadingUsers) {
                    Box(Modifier.fillMaxWidth().height(200.dp), contentAlignment = Alignment.Center) {
                        CircularProgressIndicator(color = PrimaryColor)
                    }
                } else if (users.isEmpty()) {
                    Box(Modifier.fillMaxWidth().height(100.dp), contentAlignment = Alignment.Center) {
                        Text("No users found", color = Color.Gray)
                    }
                } else {
                    users.forEach { user ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable {
                                    viewModel.startConversation(user.id, user.displayName) { convId ->
                                        showNewChatSheet = false
                                        onChatClick(convId, user.id, user.displayName)
                                    }
                                }
                                .padding(vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(
                                modifier = Modifier.size(42.dp).clip(CircleShape).background(PrimaryColor.copy(alpha = 0.12f)),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(user.displayName.take(1).uppercase(), fontWeight = FontWeight.Bold, color = PrimaryColor, fontSize = 16.sp)
                            }
                            Spacer(Modifier.width(12.dp))
                            Column {
                                Text(user.displayName, fontWeight = FontWeight.Medium, fontSize = 15.sp)
                                Text(user.email, fontSize = 12.sp, color = Color.Gray)
                            }
                        }
                        Divider(color = Color(0xFFF0F0F0))
                    }
                }
                Spacer(Modifier.height(24.dp))
            }
        }
    }

    Scaffold(
        containerColor = Color.White,
        floatingActionButton = {
            FloatingActionButton(
                onClick = { showNewChatSheet = true },
                containerColor = PrimaryColor,
                contentColor = Color.White,
                shape = CircleShape
            ) {
                Icon(Icons.Default.Add, "New Chat")
            }
        }
    ) { padding ->
        Column(modifier = Modifier.fillMaxSize().padding(padding).padding(horizontal = 16.dp)) {
            Spacer(Modifier.height(16.dp))
            Text("Messages", fontWeight = FontWeight.Bold, fontSize = 22.sp, color = Color(0xFF1A1A1A))
            Spacer(Modifier.height(12.dp))

            if (conversations.isEmpty()) {
                Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text("No conversations yet", color = Color.Gray, fontSize = 16.sp)
                        Spacer(Modifier.height(8.dp))
                        Text("Tap + to start one", color = Color.LightGray, fontSize = 13.sp)
                    }
                }
            } else {
                LazyColumn(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    items(conversations) { conversation ->
                        val otherId = conversation.participantIds.find { it != currentUserId } ?: return@items
                        val otherName = conversation.participantNames[otherId] ?: "User"
                        val timeStr = runCatching {
                            SimpleDateFormat("HH:mm", Locale.getDefault()).format(conversation.lastMessageTimestamp.toDate())
                        }.getOrDefault("")

                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { onChatClick(conversation.id, otherId, otherName) }
                                .padding(vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(
                                modifier = Modifier.size(50.dp).clip(CircleShape).background(PrimaryColor.copy(alpha = 0.12f)),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(otherName.take(1).uppercase(), fontWeight = FontWeight.Bold, color = PrimaryColor, fontSize = 20.sp)
                            }
                            Spacer(Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                    Text(otherName, fontWeight = FontWeight.Bold, fontSize = 15.sp, color = Color(0xFF1A1A1A))
                                    Text(timeStr, fontSize = 12.sp, color = Color.Gray)
                                }
                                Spacer(Modifier.height(2.dp))
                                Text(conversation.lastMessage, fontSize = 13.sp, color = Color.Gray, maxLines = 1, overflow = TextOverflow.Ellipsis)
                            }
                        }
                        Divider(color = Color(0xFFF5F5F5))
                    }
                    item { Spacer(Modifier.height(80.dp)) }
                }
            }
        }
    }
}
