package com.wonderfood.kitablastversion

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import com.wonderfood.kitablastversion.ui.theme.KitabLastVersionTheme
import com.google.firebase.FirebaseApp
import com.wonderfood.kitablastversion.features.authentification.*
import androidx.lifecycle.viewmodel.compose.viewModel

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        
        // Initialize Firebase
        FirebaseApp.initializeApp(this)
        
        enableEdgeToEdge()
        setContent {
            KitabLastVersionTheme {
                AuthNavigationApp()
            }
        }
    }
}

@Composable
fun AuthNavigationApp(viewModel: EnhancedAuthViewModel = viewModel()) {
    var currentScreen by remember { mutableStateOf("login") }
    
    // Navigate to profile if user is already logged in
    LaunchedEffect(Unit) {
        if (viewModel.isLoggedIn) {
            currentScreen = "profile"
        }
    }
    
    // Listen for login/logout state changes
    LaunchedEffect(viewModel.isLoggedIn) {
        if (viewModel.isLoggedIn && currentScreen in listOf("login", "signup")) {
            currentScreen = "profile"
        } else if (!viewModel.isLoggedIn && currentScreen in listOf("profile", "editProfile")) {
            currentScreen = "login"
        }
    }
    
    Scaffold(modifier = Modifier.fillMaxSize()) { innerPadding ->
        Box(modifier = Modifier.padding(innerPadding)) {
            when (currentScreen) {
                "login" -> EnhancedLoginScreen(
                    viewModel = viewModel,
                    onForgotPassword = { currentScreen = "forgotPassword" },
                    onSignUp = { currentScreen = "signup" }
                )
                
                "signup" -> EnhancedSignUpScreen(
                    viewModel = viewModel,
                    onLogin = { currentScreen = "login" }
                )
                
                "forgotPassword" -> ForgotPasswordScreen(
                    viewModel = viewModel,
                    onBackToLogin = { currentScreen = "login" }
                )
                
                "profile" -> EnhancedProfileScreen(
                    viewModel = viewModel,
                    onEditProfile = { currentScreen = "editProfile" }
                )
                
                "editProfile" -> EditProfileScreen(
                    viewModel = viewModel,
                    onBack = { currentScreen = "profile" }
                )
            }
        }
    }
}