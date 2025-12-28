package com.wonderfood.kitablastversion

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.lifecycle.viewmodel.compose.viewModel
import com.google.firebase.FirebaseApp
import com.wonderfood.kitablastversion.features.authentification.*
import com.wonderfood.kitablastversion.features.chat.ChatListScreen
import com.wonderfood.kitablastversion.features.chat.ChatScreen
import com.wonderfood.kitablastversion.features.chat.ChatViewModel
import com.wonderfood.kitablastversion.ui.theme.KitabLastVersionTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        
        // Initialize Firebase
        FirebaseApp.initializeApp(this)
        
        enableEdgeToEdge()
        setContent {
            KitabLastVersionTheme {
                MainAppNavigation()
            }
        }
    }
}

@Composable
fun MainAppNavigation(
    authViewModel: AuthViewModel = viewModel(),
    chatViewModel: ChatViewModel = viewModel()
) {
    var currentScreen by remember { mutableStateOf("login") }
    // Store chat arguments
    var selectedConversationId by remember { mutableStateOf<String?>(null) }
    var selectedOtherUserName by remember { mutableStateOf<String?>(null) }
    var selectedOtherUserId by remember { mutableStateOf<String?>(null) }
    
    // Navigate to profile if user is already logged in
    LaunchedEffect(Unit) {
        if (authViewModel.isLoggedIn) {
            currentScreen = "profile"
        }
    }
    
    // Listen for login/logout state changes
    LaunchedEffect(authViewModel.isLoggedIn) {
        if (authViewModel.isLoggedIn && currentScreen in listOf("login", "signup")) {
            currentScreen = "profile"
        } else if (!authViewModel.isLoggedIn) {
            currentScreen = "login"
        }
    }
    
    Scaffold(
        modifier = Modifier.fillMaxSize(),
        bottomBar = {
            if (authViewModel.isLoggedIn && currentScreen !in listOf("chat_detail")) {
                NavigationBar {
                    NavigationBarItem(
                        selected = currentScreen == "profile",
                        onClick = { currentScreen = "profile" },
                        icon = { Text("👤") },
                        label = { Text("Profile") }
                    )
                    NavigationBarItem(
                        selected = currentScreen == "chat_list",
                        onClick = { currentScreen = "chat_list" },
                        icon = { Text("💬") },
                        label = { Text("Chats") }
                    )
                }
            }
        }
    ) { innerPadding ->
        Box(modifier = Modifier.padding(innerPadding)) {
            when (currentScreen) {
                "login" -> LoginScreen(
                    viewModel = authViewModel,
                    onForgotPassword = { currentScreen = "forgotPassword" },
                    onSignUp = { currentScreen = "signup" }
                )
                
                "signup" -> SignUpScreen(
                    viewModel = authViewModel,
                    onLogin = { currentScreen = "login" }
                )
                
                "forgotPassword" -> ForgotPasswordScreen(
                    viewModel = authViewModel,
                    onBackToLogin = { currentScreen = "login" }
                )
                
                "profile" -> ProfileScreen(
                    viewModel = authViewModel,
                    onEditProfile = { currentScreen = "editProfile" }
                )
                
                "editProfile" -> EditProfileScreen(
                    viewModel = authViewModel,
                    onBack = { currentScreen = "profile" }
                )

                "chat_list" -> ChatListScreen(
                    viewModel = chatViewModel,
                    onChatClick = { conversationId, otherUserId, otherUserName ->
                        selectedConversationId = conversationId
                        selectedOtherUserName = otherUserName
                        selectedOtherUserId = otherUserId
                        currentScreen = "chat_detail"
                    },
                    onBackClick = { currentScreen = "profile" }
                )

                "chat_detail" -> {
                    if (selectedConversationId != null && selectedOtherUserName != null) {
                        ChatScreen(
                            conversationId = selectedConversationId!!,
                            otherUserName = selectedOtherUserName!!,
                            otherUserId = selectedOtherUserId ?: "",
                            viewModel = chatViewModel,
                            onBackClick = { currentScreen = "chat_list" }
                        )
                    }
                }
            }
        }
    }
}