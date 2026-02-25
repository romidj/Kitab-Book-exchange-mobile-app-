package com.wonderfood.kitablastversion.features.catalogue

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.wonderfood.kitablastversion.features.booksmangement.Book
import com.wonderfood.kitablastversion.features.community.Community
import com.wonderfood.kitablastversion.ui.theme.PrimaryColor
import com.wonderfood.kitablastversion.ui.theme.SubtleGray

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CatalogueScreen(
    onCommunityClick: (String) -> Unit,
    onJoinCommunityClick: () -> Unit,
    onBookClick: (String) -> Unit,
    viewModel: CatalogueViewModel = viewModel()
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(SubtleGray)
    ) {
        // Pill Search Bar
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp, vertical = 16.dp)
        ) {
            OutlinedTextField(
                value = viewModel.searchQuery,
                onValueChange = { viewModel.onSearchQueryChange(it) },
                modifier = Modifier
                    .fillMaxWidth()
                    .shadow(4.dp, RoundedCornerShape(50.dp), ambientColor = Color(0x1A000000)),
                placeholder = { Text("Search", color = Color.Gray, fontSize = 16.sp) },
                leadingIcon = {
                    if (viewModel.isSearching) {
                        IconButton(onClick = { viewModel.onSearchQueryChange("") }) {
                            Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back", tint = Color.Gray)
                        }
                    } else {
                        Icon(Icons.Default.Search, contentDescription = null, tint = Color.Gray)
                    }
                },
                trailingIcon = {
                    if (viewModel.searchQuery.isNotEmpty()) {
                        IconButton(onClick = { viewModel.onSearchQueryChange("") }) {
                            Icon(Icons.Default.Close, contentDescription = "Clear", tint = Color.Gray)
                        }
                    }
                },
                shape = RoundedCornerShape(50.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = Color.Transparent,
                    unfocusedBorderColor = Color.Transparent,
                    focusedContainerColor = Color.White,
                    unfocusedContainerColor = Color.White
                ),
                singleLine = true
            )
        }

        if (viewModel.isSearching) {
            if (viewModel.isLoading) {
                Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator(color = PrimaryColor)
                }
            } else if (viewModel.searchResults.isEmpty()) {
                Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Text("No books found matching \"${viewModel.searchQuery}\"", color = Color.Gray)
                }
            } else {
                SearchResultsList(books = viewModel.searchResults, onBookClick = onBookClick)
            }
        } else {
            HomeContent(
                myCommunities = viewModel.myCommunities,
                availableCommunities = viewModel.availableCommunities,
                isLoading = viewModel.isLoading,
                onJoinCommunityClick = onJoinCommunityClick,
                onCommunityClick = onCommunityClick
            )
        }
    }
}

@Composable
fun HomeContent(
    myCommunities: List<Community>,
    availableCommunities: List<Community>,
    isLoading: Boolean,
    onJoinCommunityClick: () -> Unit,
    onCommunityClick: (String) -> Unit
) {
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 20.dp, end = 20.dp, bottom = 20.dp)
    ) {
        // Join Community Section
        item {
            Text(
                "Join community",
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold,
                color = Color.Black,
                modifier = Modifier.padding(bottom = 12.dp)
            )
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(72.dp)
                    .clip(RoundedCornerShape(16.dp))
                    .background(PrimaryColor)
                    .clickable { onJoinCommunityClick() }
                    .padding(horizontal = 20.dp),
                contentAlignment = Alignment.CenterStart
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        "Join community",
                        color = Color.White,
                        fontSize = 17.sp,
                        fontWeight = FontWeight.Bold
                    )
                    OverlappingCommunityAvatars(communities = availableCommunities)
                }
            }
            Spacer(Modifier.height(28.dp))
        }

        // My Communities Section
        item {
            Text(
                "My communities",
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold,
                color = Color.Black,
                modifier = Modifier.padding(bottom = 14.dp)
            )
        }

        if (isLoading) {
            item {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 32.dp),
                    contentAlignment = Alignment.Center
                ) {
                    CircularProgressIndicator(color = PrimaryColor)
                }
            }
        } else if (myCommunities.isEmpty()) {
            item {
                Text(
                    "You haven't joined any communities yet.",
                    color = Color.Gray,
                    fontSize = 14.sp,
                    modifier = Modifier.padding(vertical = 16.dp)
                )
            }
        } else {
            items(myCommunities.chunked(2)) { rowItems ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 12.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    rowItems.forEach { community ->
                        CommunityCard(
                            community = community,
                            modifier = Modifier.weight(1f),
                            onClick = { onCommunityClick(community.id) }
                        )
                    }
                    if (rowItems.size == 1) {
                        Spacer(Modifier.weight(1f))
                    }
                }
            }
        }
    }
}

@Composable
fun OverlappingCommunityAvatars(communities: List<Community>) {
    val display = communities.take(3)
    val extra = (communities.size - display.size).coerceAtLeast(0)
    val avatarSize = 42.dp
    val overlapOffset = 28.dp
    val extraCircles = if (extra > 0) 1 else 0
    val totalWidth = avatarSize + overlapOffset * ((display.size - 1).coerceAtLeast(0) + extraCircles).toFloat()

    Box(modifier = Modifier.width(totalWidth).height(avatarSize)) {
        display.forEachIndexed { index, community ->
            val bgColor = bookCoverColors[Math.abs(community.id.hashCode() % bookCoverColors.size)]
            Box(
                modifier = Modifier
                    .offset(x = (index * overlapOffset.value).dp)
                    .size(avatarSize)
                    .clip(CircleShape)
                    .background(bgColor)
                    .border(2.dp, Color.White, CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = community.name.firstOrNull()?.uppercaseChar()?.toString() ?: "?",
                    color = Color.White,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold
                )
            }
        }
        if (extra > 0) {
            Box(
                modifier = Modifier
                    .offset(x = (display.size * overlapOffset.value).dp)
                    .size(avatarSize)
                    .clip(CircleShape)
                    .background(Color.White.copy(alpha = 0.25f))
                    .border(2.dp, Color.White, CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "+$extra",
                    color = Color.White,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }
}

private val bookCoverColors = listOf(
    Color(0xFF4C0101),
    Color(0xFF2E0000),
    Color(0xFF7A0202),
    Color(0xFF6B0000),
    Color(0xFF3D0000),
    Color(0xFF8C1515),
    Color(0xFF1A0000),
    Color(0xFF5C0A0A)
)

@Composable
fun CommunityCard(
    community: Community,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    val colorSeed = community.id.hashCode()
    val coverColors = (0..3).map { i ->
        bookCoverColors[Math.abs((colorSeed + i * 31) % bookCoverColors.size)]
    }

    Card(
        modifier = modifier.clickable { onClick() },
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 3.dp)
    ) {
        Column(modifier = Modifier.padding(10.dp)) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(10.dp)),
                verticalArrangement = Arrangement.spacedBy(2.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(2.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .aspectRatio(0.7f)
                            .clip(RoundedCornerShape(topStart = 10.dp))
                            .background(coverColors[0]),
                        contentAlignment = Alignment.Center
                    ) { Text("\uD83D\uDCD6", fontSize = 18.sp) }
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .aspectRatio(0.7f)
                            .clip(RoundedCornerShape(topEnd = 10.dp))
                            .background(coverColors[1]),
                        contentAlignment = Alignment.Center
                    ) { Text("\uD83D\uDCD6", fontSize = 18.sp) }
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(2.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .aspectRatio(0.7f)
                            .clip(RoundedCornerShape(bottomStart = 10.dp))
                            .background(coverColors[2]),
                        contentAlignment = Alignment.Center
                    ) { Text("\uD83D\uDCD6", fontSize = 18.sp) }
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .aspectRatio(0.7f)
                            .clip(RoundedCornerShape(bottomEnd = 10.dp))
                            .background(coverColors[3]),
                        contentAlignment = Alignment.Center
                    ) { Text("\uD83D\uDCD6", fontSize = 18.sp) }
                }
            }
            Spacer(Modifier.height(10.dp))
            Text(
                community.name,
                fontWeight = FontWeight.Bold,
                fontSize = 15.sp,
                maxLines = 1,
                color = Color.Black
            )
            Text(
                "${community.memberIds.size} membres",
                fontSize = 13.sp,
                color = Color.Gray
            )
        }
    }
}

@Composable
fun SearchResultsList(
    books: List<Book>,
    onBookClick: (String) -> Unit
) {
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        items(books) { book ->
            BookResultCard(book = book, onClick = { onBookClick(book.id) })
        }
    }
}

@Composable
fun BookResultCard(
    book: Book,
    onClick: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() },
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
    ) {
        Row(
            modifier = Modifier
                .padding(12.dp)
                .fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(80.dp, 110.dp)
                    .clip(RoundedCornerShape(8.dp))
                    .background(Color(0xFFEEEEEE)),
                contentAlignment = Alignment.Center
            ) {
                Text("\uD83D\uDCD6", fontSize = 30.sp)
            }

            Spacer(Modifier.width(16.dp))

            Column(modifier = Modifier.weight(1f)) {
                Text(book.title, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                Text("Owner: ${book.ownerName}", fontSize = 14.sp, color = Color.Gray)
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text("\uD83D\uDCCD", fontSize = 12.sp)
                    Text(book.wilaya, fontSize = 14.sp, color = Color.Gray)
                }
                Spacer(Modifier.height(4.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Surface(
                        color = when (book.type) {
                            "Exchange" -> Color(0xFF4CAF50)
                            "Sale" -> Color(0xFF2196F3)
                            else -> Color(0xFFFF9800)
                        },
                        shape = RoundedCornerShape(4.dp)
                    ) {
                        Text(
                            book.type,
                            color = Color.White,
                            fontSize = 12.sp,
                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                        )
                    }
                    if (book.type == "Sale") {
                        Spacer(Modifier.width(8.dp))
                        Text("${book.price} DZD", fontWeight = FontWeight.Bold)
                    }
                }
                if (book.communityName.isNotEmpty()) {
                    Text(
                        "In: ${book.communityName}",
                        fontSize = 12.sp,
                        color = PrimaryColor,
                        fontWeight = FontWeight.Medium,
                        modifier = Modifier.padding(top = 4.dp)
                    )
                }
            }

            Button(
                onClick = onClick,
                shape = RoundedCornerShape(8.dp),
                contentPadding = PaddingValues(horizontal = 8.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = Color.White,
                    contentColor = PrimaryColor
                ),
                border = androidx.compose.foundation.BorderStroke(1.dp, PrimaryColor)
            ) {
                Text("View Details", fontSize = 12.sp)
            }
        }
    }
}
