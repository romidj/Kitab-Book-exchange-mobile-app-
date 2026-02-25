package com.wonderfood.kitablastversion.features.userProfile

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.ExitToApp
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import coil.compose.AsyncImage
import com.wonderfood.kitablastversion.features.authentification.AuthViewModel
import com.wonderfood.kitablastversion.features.booksmangement.Book
import com.wonderfood.kitablastversion.features.chat.Conversation
import com.wonderfood.kitablastversion.features.transaction.Transaction
import com.wonderfood.kitablastversion.features.transaction.TransactionStatus
import com.wonderfood.kitablastversion.ui.theme.PrimaryColor
import java.text.SimpleDateFormat
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProfileScreen(
    viewModel: UserProfileViewModel = viewModel(),
    authViewModel: AuthViewModel = viewModel(),
    onEditProfile: () -> Unit = {},
    onChatClick: (String, String, String) -> Unit = { _, _, _ -> },
    onBookClick: (String) -> Unit = {}
) {
    val state = viewModel.state

    LaunchedEffect(Unit) {
        viewModel.loadData()
    }

    val bannerBrush = Brush.verticalGradient(
        colors = listOf(Color(0xFF2C1810), Color(0xFF4A2C1A), Color(0xFF6B3F28))
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.White)
            .verticalScroll(rememberScrollState())
    ) {
        // ── Banner ────────────────────────────────────────────────────────────
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(210.dp)
        ) {
            if (state.userProfile.profileImageUrl.isNotBlank()) {
                AsyncImage(
                    model = state.userProfile.profileImageUrl,
                    contentDescription = "Cover",
                    modifier = Modifier.fillMaxSize(),
                    contentScale = ContentScale.Crop
                )
            } else {
                Box(modifier = Modifier.fillMaxSize().background(bannerBrush))
            }
            // Action buttons top-right
            Row(
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .statusBarsPadding()
                    .padding(8.dp),
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                IconButton(onClick = onEditProfile) {
                    Icon(Icons.Default.Edit, contentDescription = "Edit Profile", tint = Color.White)
                }
                IconButton(onClick = { authViewModel.signOut() }) {
                    Icon(Icons.Default.ExitToApp, contentDescription = "Sign Out", tint = Color.White)
                }
            }
        }

        // ── Overlapping avatar ────────────────────────────────────────────────
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .offset(y = (-45).dp),
            contentAlignment = Alignment.TopCenter
        ) {
            Box(
                modifier = Modifier
                    .size(90.dp)
                    .clip(CircleShape)
                    .background(Color.White),
                contentAlignment = Alignment.Center
            ) {
                Box(
                    modifier = Modifier
                        .size(84.dp)
                        .clip(CircleShape)
                        .background(Color.LightGray),
                    contentAlignment = Alignment.Center
                ) {
                    if (state.userProfile.profileImageUrl.isNotBlank()) {
                        AsyncImage(
                            model = state.userProfile.profileImageUrl,
                            contentDescription = "Avatar",
                            modifier = Modifier.fillMaxSize(),
                            contentScale = ContentScale.Crop
                        )
                    } else {
                        Icon(
                            Icons.Default.Person,
                            contentDescription = null,
                            modifier = Modifier.size(44.dp),
                            tint = Color.White
                        )
                    }
                }
            }
        }

        // ── Name & address ────────────────────────────────────────────────────
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .offset(y = (-28).dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = state.userProfile.displayName.ifBlank { "User" },
                fontSize = 22.sp,
                fontWeight = FontWeight.Bold,
                color = Color(0xFF1A1A1A)
            )
            if (state.userProfile.address.isNotBlank()) {
                Spacer(Modifier.height(4.dp))
                Text(
                    text = state.userProfile.address,
                    fontSize = 13.sp,
                    color = Color.Gray
                )
            }
        }

        // ── Stats pills ────────────────────────────────────────────────────────
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .offset(y = (-12).dp)
                .padding(horizontal = 24.dp),
            horizontalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            val bookCount  = state.myBooks.size.toString().padStart(2, '0')
            val tradeCount = state.myTransactions
                .count { it.status != TransactionStatus.CANCELLED }
                .toString().padStart(2, '0')

            OutlinedButton(
                onClick = {},
                modifier = Modifier.weight(1f).height(48.dp),
                shape = RoundedCornerShape(50.dp),
                border = BorderStroke(2.dp, PrimaryColor)
            ) {
                Text(
                    "$bookCount Books",
                    color = PrimaryColor,
                    fontWeight = FontWeight.Bold,
                    fontSize = 15.sp
                )
            }
            OutlinedButton(
                onClick = {},
                modifier = Modifier.weight(1f).height(48.dp),
                shape = RoundedCornerShape(50.dp),
                border = BorderStroke(2.dp, PrimaryColor)
            ) {
                Text(
                    "$tradeCount Trades",
                    color = PrimaryColor,
                    fontWeight = FontWeight.Bold,
                    fontSize = 15.sp
                )
            }
        }

        Spacer(Modifier.height(12.dp))

        // ── My Collection ─────────────────────────────────────────────────────
        Text(
            text = "My Collection",
            fontSize = 20.sp,
            fontWeight = FontWeight.Bold,
            color = Color(0xFF1A1A1A),
            modifier = Modifier.padding(horizontal = 24.dp)
        )
        Spacer(Modifier.height(12.dp))

        if (state.myBooks.isNotEmpty()) {
            LazyRow(
                contentPadding = PaddingValues(horizontal = 24.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                items(state.myBooks) { book ->
                    ProfileBookCard(book = book, onClick = onBookClick)
                }
            }
        } else {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 24.dp)
                    .height(120.dp)
                    .clip(RoundedCornerShape(16.dp))
                    .background(Color(0xFFF8F8F8)),
                contentAlignment = Alignment.Center
            ) {
                Text("No books yet", color = Color.Gray)
            }
        }

        Spacer(Modifier.height(24.dp))

        // ── Conversations ─────────────────────────────────────────────────────
        Text(
            text = "Conversations",
            fontSize = 20.sp,
            fontWeight = FontWeight.Bold,
            color = Color(0xFF1A1A1A),
            modifier = Modifier.padding(horizontal = 24.dp)
        )
        Spacer(Modifier.height(12.dp))

        if (state.myConversations.isNotEmpty()) {
            Column(
                modifier = Modifier.padding(horizontal = 16.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                state.myConversations.take(5).forEach { conversation ->
                    ProfileChatCard(
                        conversation = conversation,
                        myId = state.userProfile.id,
                        onChatClick = onChatClick
                    )
                }
            }
        } else {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 24.dp)
                    .height(80.dp)
                    .clip(RoundedCornerShape(16.dp))
                    .background(Color(0xFFF8F8F8)),
                contentAlignment = Alignment.Center
            ) {
                Text("No conversations yet", color = Color.Gray)
            }
        }

        Spacer(Modifier.height(100.dp))
    }
}

// ── Book spine card ─────────────────────────────────────────────────────────

private val bookSpineColors = listOf(
    Color(0xFF4C0101), Color(0xFF1B3A5C), Color(0xFF1A4731),
    Color(0xFF5C3D00), Color(0xFF2C1A5C), Color(0xFF5C1A1A),
    Color(0xFF0D3B4F), Color(0xFF3B2A0D)
)

@Composable
fun ProfileBookCard(book: Book, onClick: (String) -> Unit) {
    val colorIndex = (book.id.hashCode() and 0x7FFFFFFF) % bookSpineColors.size
    val spineColor = bookSpineColors[colorIndex]

    Box(
        modifier = Modifier
            .width(80.dp)
            .height(120.dp)
            .clip(RoundedCornerShape(8.dp))
            .background(spineColor)
            .clickable { onClick(book.id) },
        contentAlignment = Alignment.BottomStart
    ) {
        Text(
            text = book.title,
            color = Color.White.copy(alpha = 0.9f),
            fontSize = 10.sp,
            fontWeight = FontWeight.Bold,
            maxLines = 3,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.padding(6.dp)
        )
    }
}

// ── Conversation card ────────────────────────────────────────────────────────

@Composable
fun ProfileChatCard(
    conversation: Conversation,
    myId: String,
    onChatClick: (String, String, String) -> Unit
) {
    val otherId   = conversation.participantIds.find { it != myId } ?: return
    val otherName = conversation.participantNames[otherId] ?: "User"

    val timeStr = remember(conversation.lastMessageTimestamp) {
        runCatching {
            SimpleDateFormat("HH:mm", Locale.getDefault())
                .format(conversation.lastMessageTimestamp.toDate())
        }.getOrDefault("")
    }

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onChatClick(conversation.id, otherId, otherName) },
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Row(
            modifier = Modifier.padding(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(48.dp)
                    .clip(CircleShape)
                    .background(PrimaryColor.copy(alpha = 0.12f)),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = otherName.take(1).uppercase(),
                    fontWeight = FontWeight.Bold,
                    color = PrimaryColor,
                    fontSize = 18.sp
                )
            }
            Spacer(Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = otherName,
                        fontWeight = FontWeight.Bold,
                        fontSize = 15.sp,
                        color = Color(0xFF1A1A1A)
                    )
                    Text(text = timeStr, fontSize = 12.sp, color = Color.Gray)
                }
                Spacer(Modifier.height(2.dp))
                Text(
                    text = conversation.lastMessage,
                    fontSize = 13.sp,
                    color = Color.Gray,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

// ── Backward-compat stubs (used by nothing, kept to avoid refactor) ──────────

@Composable
fun FuturisticChatCard(conversation: Conversation, onClick: (String, String, String) -> Unit, myId: String) {
    ProfileChatCard(conversation = conversation, myId = myId, onChatClick = onClick)
}

@Composable
fun FuturisticBookCard(book: Book, onClick: (String) -> Unit) {
    ProfileBookCard(book = book, onClick = onClick)
}

@Composable
fun StatCard(title: String, value: String, modifier: Modifier = Modifier, color: Color) {}

@Composable
fun FuturisticTransactionCard(transaction: Transaction, isMeRequester: Boolean) {}

@Composable
fun EmptyStateCard(message: String) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 24.dp)
            .height(80.dp)
            .clip(RoundedCornerShape(16.dp))
            .background(Color(0xFFF8F8F8)),
        contentAlignment = Alignment.Center
    ) {
        Text(message, color = Color.Gray, fontSize = 14.sp)
    }
}

private fun launchMaps(address: String, context: android.content.Context) {
    if (address.isBlank()) return
    val uri = "geo:0,0?q=${android.net.Uri.encode(address)}"
    val intent = android.content.Intent(android.content.Intent.ACTION_VIEW, android.net.Uri.parse(uri))
    intent.setPackage("com.google.android.apps.maps")
    if (intent.resolveActivity(context.packageManager) != null) {
        context.startActivity(intent)
    } else {
        val webUri = "https://www.google.com/maps/search/?api=1&query=${android.net.Uri.encode(address)}"
        context.startActivity(android.content.Intent(android.content.Intent.ACTION_VIEW, android.net.Uri.parse(webUri)))
    }
}
