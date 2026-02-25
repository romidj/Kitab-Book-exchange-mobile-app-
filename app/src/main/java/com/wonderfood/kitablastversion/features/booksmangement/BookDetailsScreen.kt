package com.wonderfood.kitablastversion.features.booksmangement

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.wonderfood.kitablastversion.ui.theme.PrimaryColor

private val bookDetailColors = listOf(
    Color(0xFF4C0101), Color(0xFF1B3A5C), Color(0xFF1A4731),
    Color(0xFF5C3D00), Color(0xFF2C1A5C), Color(0xFF5C1A1A)
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BookDetailsScreen(
    bookId: String,
    onEdit: (String) -> Unit,
    onBack: () -> Unit,
    viewModel: BooksViewModel = viewModel()
) {
    var showDeleteDialog by remember { mutableStateOf(false) }

    LaunchedEffect(bookId) { viewModel.fetchBookById(bookId) }

    val book = viewModel.currentBook
    val isOwner = book?.let { viewModel.isCurrentUserOwner(it) } ?: false

    if (showDeleteDialog && book != null) {
        AlertDialog(
            onDismissRequest = { showDeleteDialog = false },
            title = { Text("Delete Book") },
            text = { Text("Are you sure you want to delete \"${book.title}\"?") },
            confirmButton = {
                TextButton(onClick = {
                    viewModel.deleteBook(book.id) {
                        showDeleteDialog = false
                        onBack()
                    }
                }) { Text("Delete", color = MaterialTheme.colorScheme.error) }
            },
            dismissButton = {
                TextButton(onClick = { showDeleteDialog = false }) { Text("Cancel") }
            }
        )
    }

    Scaffold(
        containerColor = Color.White,
        topBar = {
            TopAppBar(
                title = { Text("Book Details", fontWeight = FontWeight.Bold) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, "Back", tint = PrimaryColor)
                    }
                },
                actions = {
                    if (isOwner && book != null) {
                        IconButton(onClick = { onEdit(bookId) }) {
                            Icon(Icons.Default.Edit, "Edit", tint = PrimaryColor)
                        }
                        IconButton(onClick = { showDeleteDialog = true }) {
                            Icon(Icons.Default.Delete, "Delete", tint = MaterialTheme.colorScheme.error)
                        }
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = Color.White)
            )
        }
    ) { padding ->
        when {
            viewModel.isLoading -> Box(Modifier.fillMaxSize().padding(padding), contentAlignment = Alignment.Center) {
                CircularProgressIndicator(color = PrimaryColor)
            }
            book == null -> Box(Modifier.fillMaxSize().padding(padding), contentAlignment = Alignment.Center) {
                Text("Book not found", color = Color.Gray)
            }
            else -> {
                val colorIndex = (book.id.hashCode() and 0x7FFFFFFF) % bookDetailColors.size
                val spineColor = bookDetailColors[colorIndex]
                val typeColor = when (book.type) {
                    "Exchange" -> Color(0xFF1B6B2F)
                    "Sale"     -> Color(0xFF1B3A8C)
                    "Donation" -> Color(0xFFBF6000)
                    else       -> Color.Gray
                }

                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(padding)
                        .verticalScroll(rememberScrollState())
                ) {
                    // Hero cover
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(240.dp)
                            .background(spineColor),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(book.title.take(1), color = Color.White, fontSize = 80.sp, fontWeight = FontWeight.Bold)
                    }

                    Column(modifier = Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        Text(book.title, fontSize = 24.sp, fontWeight = FontWeight.Bold, color = Color(0xFF1A1A1A))

                        // Type + condition chips
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Surface(shape = RoundedCornerShape(50.dp), color = typeColor.copy(0.15f)) {
                                Text(book.type, modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp),
                                    fontSize = 13.sp, color = typeColor, fontWeight = FontWeight.Bold)
                            }
                            Surface(shape = RoundedCornerShape(50.dp), color = Color(0xFFF0F0F0)) {
                                Text(book.condition, modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp),
                                    fontSize = 13.sp, color = Color.DarkGray, fontWeight = FontWeight.Medium)
                            }
                            if (!book.isAvailable) {
                                Surface(shape = RoundedCornerShape(50.dp), color = Color(0xFFFFEEEE)) {
                                    Text("Unavailable", modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp),
                                        fontSize = 13.sp, color = Color.Red, fontWeight = FontWeight.Medium)
                                }
                            }
                        }

                        if (book.type == "Sale" && book.price > 0) {
                            Text("${book.price.toInt()} DZD", fontSize = 22.sp, fontWeight = FontWeight.Bold, color = PrimaryColor)
                        }

                        Divider(color = Color(0xFFF0F0F0))

                        // Description
                        if (book.description.isNotBlank()) {
                            Text("Description", fontSize = 13.sp, fontWeight = FontWeight.Bold, color = Color.Gray)
                            Text(book.description, fontSize = 15.sp, color = Color(0xFF333333), lineHeight = 22.sp)
                        }

                        Divider(color = Color(0xFFF0F0F0))

                        // Details
                        DetailRow(label = "Owner", value = book.ownerName)
                        DetailRow(label = "Location", value = book.wilaya, icon = true)
                        if (book.communityName.isNotBlank()) {
                            DetailRow(label = "Community", value = book.communityName)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun DetailRow(label: String, value: String, icon: Boolean = false) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Text("$label: ", fontSize = 14.sp, fontWeight = FontWeight.Medium, color = Color.Gray)
        if (icon) Icon(Icons.Default.LocationOn, null, modifier = Modifier.size(14.dp), tint = PrimaryColor)
        Text(value.ifBlank { "—" }, fontSize = 14.sp, color = Color(0xFF1A1A1A))
    }
}
