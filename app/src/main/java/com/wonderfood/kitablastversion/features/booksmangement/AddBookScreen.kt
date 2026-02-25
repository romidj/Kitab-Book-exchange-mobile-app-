package com.wonderfood.kitablastversion.features.booksmangement

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.wonderfood.kitablastversion.features.community.CommunityViewModel
import com.wonderfood.kitablastversion.ui.theme.PrimaryColor

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddBookScreen(
    onDone: () -> Unit,
    onBack: () -> Unit,
    viewModel: BooksViewModel = viewModel(),
    communityViewModel: CommunityViewModel = viewModel()
) {
    var title by remember { mutableStateOf("") }
    var description by remember { mutableStateOf("") }
    var condition by remember { mutableStateOf("Good") }
    var type by remember { mutableStateOf("Exchange") }
    var price by remember { mutableStateOf("") }
    var wilaya by remember { mutableStateOf("") }
    var selectedCommunityId by remember { mutableStateOf("") }
    var selectedCommunityName by remember { mutableStateOf("") }

    var showConditionMenu by remember { mutableStateOf(false) }
    var showTypeMenu by remember { mutableStateOf(false) }
    var showCommunityMenu by remember { mutableStateOf(false) }

    var titleError by remember { mutableStateOf<String?>(null) }
    var wilayaError by remember { mutableStateOf<String?>(null) }
    var priceError by remember { mutableStateOf<String?>(null) }
    var communityError by remember { mutableStateOf<String?>(null) }

    val conditions = listOf("New", "Good", "Used")
    val types = listOf("Exchange", "Sale", "Donation")

    LaunchedEffect(type) { if (type != "Sale") price = "0" }

    fun validateAndSubmit() {
        titleError = null; wilayaError = null; priceError = null; communityError = null
        var ok = true
        if (title.isBlank()) { titleError = "Required"; ok = false }
        if (wilaya.isBlank()) { wilayaError = "Required"; ok = false }
        if (selectedCommunityId.isBlank()) { communityError = "Required"; ok = false }
        val priceVal = if (type == "Sale") {
            price.toDoubleOrNull()?.takeIf { it > 0 } ?: run { priceError = "Enter a valid price"; ok = false; null }
        } else 0.0
        if (ok && priceVal != null) {
            viewModel.addBook(title.trim(), description.trim(), condition, type, priceVal, wilaya.trim(), selectedCommunityId, onSuccess = onDone)
        }
    }

    Scaffold(
        containerColor = Color.White,
        topBar = {
            TopAppBar(
                title = { Text("Add Book", fontWeight = FontWeight.Bold) },
                navigationIcon = { IconButton(onClick = onBack) { Icon(Icons.AutoMirrored.Filled.ArrowBack, "Back", tint = PrimaryColor) } },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = Color.White)
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier.fillMaxSize().padding(padding).verticalScroll(rememberScrollState()).padding(horizontal = 20.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // Title
            FormField(label = "Title", value = title, onValueChange = { title = it }, error = titleError)

            // Description
            FormField(label = "Description", value = description, onValueChange = { description = it }, singleLine = false, minLines = 3)

            // Wilaya
            FormField(label = "Wilaya", value = wilaya, onValueChange = { wilaya = it }, error = wilayaError)

            // Condition dropdown
            FormDropdown(
                label = "Condition", selected = condition, options = conditions,
                expanded = showConditionMenu, onExpandToggle = { showConditionMenu = it },
                onSelect = { condition = it; showConditionMenu = false }
            )

            // Type dropdown
            FormDropdown(
                label = "Type", selected = type, options = types,
                expanded = showTypeMenu, onExpandToggle = { showTypeMenu = it },
                onSelect = { type = it; showTypeMenu = false }
            )

            // Price (only for Sale)
            if (type == "Sale") {
                FormField(
                    label = "Price (DZD)", value = price, onValueChange = { price = it },
                    error = priceError, keyboardType = KeyboardType.Number
                )
            }

            // Community dropdown
            ExposedDropdownMenuBox(expanded = showCommunityMenu, onExpandedChange = { showCommunityMenu = it }) {
                Column {
                    Text("Community", fontSize = 13.sp, fontWeight = FontWeight.Medium, color = PrimaryColor)
                    Spacer(Modifier.height(4.dp))
                    OutlinedTextField(
                        value = selectedCommunityName.ifBlank { "Select a community" },
                        onValueChange = {},
                        readOnly = true,
                        trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = showCommunityMenu) },
                        modifier = Modifier.fillMaxWidth().menuAnchor(),
                        shape = RoundedCornerShape(12.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = PrimaryColor, unfocusedBorderColor = Color(0xFFE0E0E0),
                            focusedContainerColor = Color.White, unfocusedContainerColor = Color(0xFFFAFAFA)
                        )
                    )
                    communityError?.let { Text(it, color = MaterialTheme.colorScheme.error, fontSize = 12.sp) }
                }
                ExposedDropdownMenu(expanded = showCommunityMenu, onDismissRequest = { showCommunityMenu = false }) {
                    communityViewModel.communities.forEach { community ->
                        DropdownMenuItem(
                            text = { Text(community.name) },
                            onClick = {
                                selectedCommunityId = community.id
                                selectedCommunityName = community.name
                                showCommunityMenu = false
                            }
                        )
                    }
                }
            }

            viewModel.errorMessage?.let { Text(it, color = MaterialTheme.colorScheme.error, fontSize = 13.sp) }

            Spacer(Modifier.height(8.dp))
            Button(
                onClick = ::validateAndSubmit,
                modifier = Modifier.fillMaxWidth().height(54.dp),
                shape = RoundedCornerShape(50.dp),
                colors = ButtonDefaults.buttonColors(containerColor = PrimaryColor),
                enabled = !viewModel.isLoading
            ) {
                if (viewModel.isLoading) CircularProgressIndicator(Modifier.size(22.dp), color = Color.White)
                else Text("Add Book", fontWeight = FontWeight.Bold, fontSize = 16.sp, color = Color.White)
            }
            Spacer(Modifier.height(24.dp))
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun FormField(
    label: String, value: String, onValueChange: (String) -> Unit,
    error: String? = null, singleLine: Boolean = true, minLines: Int = 1,
    keyboardType: KeyboardType = KeyboardType.Text
) {
    Column {
        Text(label, fontSize = 13.sp, fontWeight = FontWeight.Medium, color = PrimaryColor)
        Spacer(Modifier.height(4.dp))
        OutlinedTextField(
            value = value, onValueChange = onValueChange,
            modifier = Modifier.fillMaxWidth(),
            singleLine = singleLine, minLines = minLines,
            isError = error != null,
            keyboardOptions = KeyboardOptions(keyboardType = keyboardType),
            shape = RoundedCornerShape(12.dp),
            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = PrimaryColor, unfocusedBorderColor = Color(0xFFE0E0E0),
                focusedContainerColor = Color.White, unfocusedContainerColor = Color(0xFFFAFAFA)
            )
        )
        error?.let { Text(it, color = MaterialTheme.colorScheme.error, fontSize = 12.sp) }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun FormDropdown(
    label: String, selected: String, options: List<String>,
    expanded: Boolean, onExpandToggle: (Boolean) -> Unit, onSelect: (String) -> Unit
) {
    ExposedDropdownMenuBox(expanded = expanded, onExpandedChange = onExpandToggle) {
        Column {
            Text(label, fontSize = 13.sp, fontWeight = FontWeight.Medium, color = PrimaryColor)
            Spacer(Modifier.height(4.dp))
            OutlinedTextField(
                value = selected, onValueChange = {},
                readOnly = true,
                trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expanded) },
                modifier = Modifier.fillMaxWidth().menuAnchor(),
                shape = RoundedCornerShape(12.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = PrimaryColor, unfocusedBorderColor = Color(0xFFE0E0E0),
                    focusedContainerColor = Color.White, unfocusedContainerColor = Color(0xFFFAFAFA)
                )
            )
        }
        ExposedDropdownMenu(expanded = expanded, onDismissRequest = { onExpandToggle(false) }) {
            options.forEach { option ->
                DropdownMenuItem(text = { Text(option) }, onClick = { onSelect(option) })
            }
        }
    }
}
