package com.wonderfood.kitablastversion.features.booksmangement

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import coil.compose.AsyncImage
import com.wonderfood.kitablastversion.ui.theme.PrimaryColor

private val bookCardColors = listOf(
    Color(0xFF4C0101), Color(0xFF1B3A5C), Color(0xFF1A4731),
    Color(0xFF5C3D00), Color(0xFF2C1A5C), Color(0xFF5C1A1A)
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BooksListScreen(
    onBookClick: (String) -> Unit,
    onRequest: (Book) -> Unit,
    onAddBook: () -> Unit,
    onBack: () -> Unit,
    viewModel: BooksViewModel = viewModel()
) {
    var searchQuery by remember { mutableStateOf("") }
    var selectedType by remember { mutableStateOf("All") }
    val typeFilters = listOf("All", "Exchange", "Sale", "Donation")

    val filtered = remember(viewModel.books, searchQuery, selectedType) {
        viewModel.books.filter { book ->
            val matchSearch = searchQuery.isBlank() ||
                book.title.contains(searchQuery, ignoreCase = true) ||
                book.ownerName.contains(searchQuery, ignoreCase = true)
            val matchType = selectedType == "All" || book.type == selectedType
            matchSearch && matchType
        }
    }

    Scaffold(
        containerColor = Color.White,
        floatingActionButton = {
            FloatingActionButton(
                onClick = onAddBook,
                containerColor = PrimaryColor,
                contentColor = Color.White,
                shape = CircleShape
            ) {
                Icon(Icons.Default.Add, "Add Book")
            }
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(horizontal = 16.dp)
        ) {
            Spacer(Modifier.height(16.dp))

            // Search bar
            OutlinedTextField(
                value = searchQuery,
                onValueChange = { searchQuery = it },
                placeholder = { Text("Search", color = Color.Gray) },
                leadingIcon = { Icon(Icons.Default.Search, null, tint = Color.Gray) },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true,
                shape = RoundedCornerShape(50.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = PrimaryColor,
                    unfocusedBorderColor = Color(0xFFE0E0E0),
                    focusedContainerColor = Color.White,
                    unfocusedContainerColor = Color.White
                )
            )

            Spacer(Modifier.height(12.dp))

            // Type filter chips
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(typeFilters) { type ->
                    val selected = type == selectedType
                    FilterChip(
                        selected = selected,
                        onClick = { selectedType = type },
                        label = { Text(type, fontWeight = if (selected) FontWeight.Bold else FontWeight.Normal) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = PrimaryColor,
                            selectedLabelColor = Color.White,
                            containerColor = Color(0xFFF8F8F8),
                            labelColor = Color.DarkGray
                        ),
                        border = FilterChipDefaults.filterChipBorder(
                            enabled = true,
                            selected = selected,
                            selectedBorderColor = PrimaryColor,
                            borderColor = Color(0xFFE0E0E0)
                        )
                    )
                }
            }

            Spacer(Modifier.height(12.dp))

            if (viewModel.isLoading) {
                Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator(color = PrimaryColor)
                }
            } else {
                LazyColumn(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    items(filtered) { book ->
                        BookListCard(book = book, onClick = { onBookClick(book.id) })
                    }
                    item { Spacer(Modifier.height(80.dp)) }
                }
            }
        }
    }
}

@Composable
fun BookListCard(book: Book, onClick: () -> Unit) {
    val colorIndex = (book.id.hashCode() and 0x7FFFFFFF) % bookCardColors.size
    val spineColor = bookCardColors[colorIndex]

    val typeColor = when (book.type) {
        "Exchange" -> Color(0xFF1B6B2F)
        "Sale"     -> Color(0xFF1B3A8C)
        "Donation" -> Color(0xFFBF6000)
        else       -> Color.Gray
    }

    Card(
        modifier = Modifier.fillMaxWidth().clickable(onClick = onClick),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 3.dp)
    ) {
        Row(modifier = Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
            // Book cover
            Box(
                modifier = Modifier
                    .width(64.dp)
                    .height(88.dp)
                    .clip(RoundedCornerShape(8.dp))
                    .background(spineColor),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = book.title.take(1),
                    color = Color.White,
                    fontWeight = FontWeight.Bold,
                    fontSize = 22.sp
                )
            }

            Spacer(Modifier.width(12.dp))

            Column(modifier = Modifier.weight(1f)) {
                Text(book.title, fontWeight = FontWeight.Bold, fontSize = 15.sp, color = Color(0xFF1A1A1A), maxLines = 1, overflow = TextOverflow.Ellipsis)
                Spacer(Modifier.height(2.dp))
                Text("Author: ${book.ownerName}", fontSize = 13.sp, color = Color.Gray, maxLines = 1, overflow = TextOverflow.Ellipsis)
                Spacer(Modifier.height(6.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.LocationOn, null, modifier = Modifier.size(14.dp), tint = Color.Gray)
                    Text(" ${book.wilaya}", fontSize = 12.sp, color = Color.Gray)
                    Spacer(Modifier.width(8.dp))
                    Surface(shape = RoundedCornerShape(50.dp), color = typeColor.copy(alpha = 0.15f)) {
                        Text(
                            book.type,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 3.dp),
                            fontSize = 12.sp,
                            color = typeColor,
                            fontWeight = FontWeight.Bold
                        )
                    }
                    if (book.type == "Sale" && book.price > 0) {
                        Spacer(Modifier.width(6.dp))
                        Text("${book.price.toInt()} DZD", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = Color(0xFF1B3A8C))
                    }
                }
                if (!book.isAvailable) {
                    Spacer(Modifier.height(4.dp))
                    Text("Unavailable", fontSize = 11.sp, color = Color.Red)
                }
            }
        }
    }
}
