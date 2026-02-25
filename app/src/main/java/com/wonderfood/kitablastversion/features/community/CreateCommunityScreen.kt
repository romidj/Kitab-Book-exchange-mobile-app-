package com.wonderfood.kitablastversion.features.community

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.wonderfood.kitablastversion.ui.theme.PrimaryColor

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CreateCommunityScreen(
    onSuccess: () -> Unit,
    onBack: () -> Unit,
    viewModel: CommunityViewModel = viewModel()
) {
    var name by remember { mutableStateOf("") }
    var description by remember { mutableStateOf("") }
    var type by remember { mutableStateOf(CommunityType.PUBLIC) }
    var emailDomain by remember { mutableStateOf("") }

    LaunchedEffect(viewModel.successMessage) {
        if (viewModel.successMessage != null) {
            viewModel.clearMessages()
            onSuccess()
        }
    }

    Scaffold(
        containerColor = Color.White,
        topBar = {
            TopAppBar(
                title = { Text("Create Community", fontWeight = FontWeight.Bold) },
                navigationIcon = { IconButton(onClick = onBack) { Icon(Icons.AutoMirrored.Filled.ArrowBack, "Back", tint = PrimaryColor) } },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = Color.White)
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier.fillMaxSize().padding(padding).verticalScroll(rememberScrollState()).padding(horizontal = 24.dp, vertical = 16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            CommunityField(label = "Community Name", value = name, onValueChange = { name = it })
            CommunityField(label = "Description", value = description, onValueChange = { description = it }, singleLine = false, minLines = 3)

            // Type selector
            Text("Type", fontSize = 13.sp, fontWeight = FontWeight.Medium, color = PrimaryColor)
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                CommunityType.entries.forEach { t ->
                    FilterChip(
                        selected = type == t,
                        onClick = { type = t },
                        label = { Text(t.name.lowercase().replaceFirstChar { it.uppercase() }) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = PrimaryColor,
                            selectedLabelColor = Color.White,
                            containerColor = Color(0xFFF8F8F8),
                            labelColor = Color.DarkGray
                        ),
                        border = FilterChipDefaults.filterChipBorder(
                            enabled = true, selected = type == t,
                            selectedBorderColor = PrimaryColor, borderColor = Color(0xFFE0E0E0)
                        )
                    )
                }
            }

            if (type == CommunityType.PRIVATE) {
                CommunityField(label = "Allowed Email Domain (e.g. estin.dz)", value = emailDomain, onValueChange = { emailDomain = it })
            }

            viewModel.errorMessage?.let { Text(it, color = MaterialTheme.colorScheme.error, fontSize = 13.sp) }

            Spacer(Modifier.height(8.dp))

            Button(
                onClick = { viewModel.createCommunity(name.trim(), description.trim(), type, if (type == CommunityType.PRIVATE) emailDomain.trim() else "") },
                modifier = Modifier.fillMaxWidth().height(54.dp),
                shape = RoundedCornerShape(50.dp),
                colors = ButtonDefaults.buttonColors(containerColor = PrimaryColor),
                enabled = !viewModel.isLoading && name.isNotBlank()
            ) {
                if (viewModel.isLoading) CircularProgressIndicator(Modifier.size(22.dp), color = Color.White)
                else Text("Create Community", fontWeight = FontWeight.Bold, fontSize = 16.sp, color = Color.White)
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun CommunityField(
    label: String, value: String, onValueChange: (String) -> Unit,
    singleLine: Boolean = true, minLines: Int = 1
) {
    Column {
        Text(label, fontSize = 13.sp, fontWeight = FontWeight.Medium, color = PrimaryColor)
        Spacer(Modifier.height(4.dp))
        OutlinedTextField(
            value = value, onValueChange = onValueChange,
            modifier = Modifier.fillMaxWidth(),
            singleLine = singleLine, minLines = minLines,
            shape = RoundedCornerShape(12.dp),
            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = PrimaryColor, unfocusedBorderColor = Color(0xFFE0E0E0),
                focusedContainerColor = Color.White, unfocusedContainerColor = Color(0xFFFAFAFA)
            )
        )
    }
}
