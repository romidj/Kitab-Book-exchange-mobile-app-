package com.wonderfood.kitablastversion

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.wonderfood.kitablastversion.ui.theme.KitabLastVersionTheme
import com.google.firebase.FirebaseApp
import com.wonderfood.kitablastversion.examples.LoginScreen
import com.wonderfood.kitablastversion.examples.SignUpScreen
import com.wonderfood.kitablastversion.examples.ProfileScreen
import com.wonderfood.kitablastversion.examples.AuthViewModel
import androidx.lifecycle.viewmodel.compose.viewModel
import com.wonderfood.kitablastversion.utils.AuthHelper

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        
        // Initialize Firebase
        FirebaseApp.initializeApp(this)
        
        enableEdgeToEdge()
        setContent {
            KitabLastVersionTheme {
                AuthTestApp()
            }
        }
    }
}

@Composable
fun AuthTestApp(viewModel: AuthViewModel = viewModel()) {
    var currentScreen by remember { mutableStateOf("login") }
    
    // Check login status
    LaunchedEffect(viewModel.isLoggedIn) {
        if (viewModel.isLoggedIn) {
            currentScreen = "profile"
        }
    }
    
    Scaffold(modifier = Modifier.fillMaxSize()) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            when (currentScreen) {
                "login" -> {
                    LoginScreen(
                        viewModel = viewModel,
                        onLoginSuccess = { currentScreen = "profile" }
                    )
                    
                    // Switch to Sign Up button - positioned at bottom
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .align(Alignment.BottomCenter)
                            .padding(16.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        TextButton(onClick = { currentScreen = "signup" }) {
                            Text("Don't have an account? Sign Up")
                        }
                    }
                }
                
                "signup" -> {
                    SignUpScreen(
                        viewModel = viewModel,
                        onSignUpSuccess = { currentScreen = "profile" }
                    )
                    
                    // Switch to Login button - positioned at bottom
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .align(Alignment.BottomCenter)
                            .padding(16.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        TextButton(onClick = { currentScreen = "login" }) {
                            Text("Already have an account? Login")
                        }
                    }
                }
                
                "profile" -> {
                    ProfileScreen(viewModel = viewModel)
                    
                    // Listen for sign out
                    LaunchedEffect(viewModel.isLoggedIn) {
                        if (!viewModel.isLoggedIn) {
                            currentScreen = "login"
                        }
                    }
                }
            }
        }
    }
}