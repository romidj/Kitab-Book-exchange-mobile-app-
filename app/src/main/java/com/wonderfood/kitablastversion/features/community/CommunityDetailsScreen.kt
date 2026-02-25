package com.wonderfood.kitablastversion.features.community

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.People
import androidx.compose.material.icons.filled.Public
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
import com.wonderfood.kitablastversion.features.booksmangement.BooksViewModel
import com.wonderfood.kitablastversion.ui.theme.PrimaryColor

private val detailBgColors = listOf(
    Color(0xFF4C0101), Color(0xFF1B3A5C), Color(0xFF1A4731),
    Color(0xFF5C3D00), Color(0xFF2C1A5C), Color(0xFF8B4513)
)
private val bookSpineColors2 = listOf(
    Color(0xFF4C0101), Color(0xFF1B3A5C), Color(0xFF1A4731),
    Color(0xFF5C3D00), Color(0xFF2C1A5C), Color(0xFF5C1A1A)
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CommunityDetailsScreen(
    communityId: String,
    onBack: () -> Unit,
    onBookClick: (String) -> Unit = {},
    viewModel: CommunityViewModel = viewModel(),
    booksViewModel: BooksViewModel = viewModel()
) {
    val community = viewModel.selectedCommunity

    LaunchedEffect(communityId) {
        viewModel.loadCommunity(communityId)
        booksViewModel.fetchBooksForCommunity(communityId)
    }

    Scaffold(
        containerColor = Color.White,
        topBar = {
            TopAppBar(
                title = { Text("Community", fontWeight = FontWeight.Bold) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, "Back", tint = PrimaryColor)
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = Color.White)
            )
        }
    ) { padding ->
        if (viewModel.isLoading || community == null) {
            Box(Modifier.fillMaxSize().padding(padding), contentAlignment = Alignment.Center) {
                CircularProgressIndicator(color = PrimaryColor)
            }
        } else {
            val bgIndex = (communityId.hashCode() and 0x7FFFFFFF) % detailBgColors.size
            val bgColor = detailBgColors[bgIndex]
            val isMember = viewModel.isCurrentUserMember(community)

            LazyColumn(modifier = Modifier.fillMaxSize().padding(padding)) {
                // Header banner
                item {
                    Box(
                        modifier = Modifier.fillMaxWidth().height(180.dp).background(bgColor),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text(community.name.take(1).uppercase(), color = Color.White, fontSize = 60.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                }

                // Info card
                item {
                    Column(modifier = Modifier.padding(horizontal = 20.dp, vertical = 16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text(community.name, fontSize = 22.sp, fontWeight = FontWeight.Bold, color = Color(0xFF1A1A1A))
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                if (community.type == CommunityType.PRIVATE) Icons.Default.Lock else Icons.Default.Public,
                                null, modifier = Modifier.size(14.dp), tint = Color.Gray
                            )
                            Text(community.type.name.lowercase().replaceFirstChar { it.uppercase() }, fontSize = 13.sp, color = Color.Gray)
                            Text("·", color = Color.LightGray)
                            Icon(Icons.Default.People, null, modifier = Modifier.size(14.dp), tint = Color.Gray)
                            Text("${community.memberIds.size} members", fontSize = 13.sp, color = Color.Gray)
                        }
                        if (community.description.isNotBlank()) {
                            Text(community.description, fontSize = 14.sp, color = Color(0xFF555555), lineHeight = 20.sp)
                        }

                        Spacer(Modifier.height(4.dp))

                        // Join / Leave button
                        if (isMember) {
                            OutlinedButton(
                                onClick = { viewModel.leaveCommunity(community.id) },
                                modifier = Modifier.fillMaxWidth().height(48.dp),
                                shape = RoundedCornerShape(50.dp),
                                border = androidx.compose.foundation.BorderStroke(2.dp, PrimaryColor)
                            ) { Text("Leave Community", color = PrimaryColor, fontWeight = FontWeight.Bold) }
                        } else {
                            Button(
                                onClick = { viewModel.joinCommunity(community.id) },
                                modifier = Modifier.fillMaxWidth().height(48.dp),
                                shape = RoundedCornerShape(50.dp),
                                colors = ButtonDefaults.buttonColors(containerColor = PrimaryColor)
                            ) { Text("Join Community", fontWeight = FontWeight.Bold, color = Color.White) }
                        }
                    }
                    Divider(color = Color(0xFFF0F0F0))
                }

                // Books section
                if (booksViewModel.communityBooks.isNotEmpty()) {
                    item {
                        Text("Books", fontSize = 18.sp, fontWeight = FontWeight.Bold, color = Color(0xFF1A1A1A),
                            modifier = Modifier.padding(horizontal = 20.dp, vertical = 12.dp))
                    }
                    items(booksViewModel.communityBooks) { book ->
                        val cIdx = (book.id.hashCode() and 0x7FFFFFFF) % bookSpineColors2.size
                        Row(
                            modifier = Modifier.fillMaxWidth().clickable { onBookClick(book.id) }.padding(horizontal = 20.dp, vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(
                                modifier = Modifier.width(44.dp).height(60.dp).clip(RoundedCornerShape(6.dp)).background(bookSpineColors2[cIdx]),
                                contentAlignment = Alignment.Center
                            ) { Text(book.title.take(1), color = Color.White, fontWeight = FontWeight.Bold, fontSize = 18.sp) }
                            Spacer(Modifier.width(12.dp))
                            Column {
                                Text(book.title, fontWeight = FontWeight.Bold, fontSize = 14.sp, color = Color(0xFF1A1A1A), maxLines = 1, overflow = TextOverflow.Ellipsis)
                                Text("${book.type} · ${book.wilaya}", fontSize = 12.sp, color = Color.Gray)
                            }
                        }
                        Divider(color = Color(0xFFF8F8F8), modifier = Modifier.padding(horizontal = 20.dp))
                    }
                }

                // Members section
                if (viewModel.communityMembers.isNotEmpty()) {
                    item {
                        Text("Members", fontSize = 18.sp, fontWeight = FontWeight.Bold, color = Color(0xFF1A1A1A),
                            modifier = Modifier.padding(horizontal = 20.dp, vertical = 12.dp))
                    }
                    items(viewModel.communityMembers) { member ->
                        Row(
                            modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp, vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(
                                modifier = Modifier.size(40.dp).clip(CircleShape).background(PrimaryColor.copy(0.12f)),
                                contentAlignment = Alignment.Center
                            ) { Text(member.displayName.take(1).uppercase(), color = PrimaryColor, fontWeight = FontWeight.Bold) }
                            Spacer(Modifier.width(12.dp))
                            Column {
                                Text(member.displayName, fontWeight = FontWeight.Medium, fontSize = 14.sp)
                                Text(member.email, fontSize = 12.sp, color = Color.Gray)
                            }
                        }
                        Divider(color = Color(0xFFF8F8F8), modifier = Modifier.padding(horizontal = 20.dp))
                    }
                }

                item { Spacer(Modifier.height(40.dp)) }
            }
        }
    }
}
