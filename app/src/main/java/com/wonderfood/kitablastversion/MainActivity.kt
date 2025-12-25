package com.wonderfood.kitablastversion

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import com.wonderfood.kitablastversion.ui.theme.KitabLastVersionTheme
import com.google.firebase.FirebaseApp
import com.google.firebase.firestore.FirebaseFirestore
import androidx.lifecycle.lifecycleScope
import kotlinx.coroutines.launch
import com.wonderfood.kitablastversion.utils.FirestoreHelper

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        
        // Initialize Firebase
        FirebaseApp.initializeApp(this)
        lifecycleScope.launch {
            // Test write
            val testData = mapOf("test" to "Hello Firestore!", "timestamp" to System.currentTimeMillis())
            val docId = FirestoreHelper.addDocument("test_collection", testData)
            
            if (docId != null) {
                println("✅ Firestore WORKING! Document ID: $docId")
            } else {
                println("❌ Firestore FAILED")
            }
        }
        enableEdgeToEdge()
        setContent {
            KitabLastVersionTheme {
                Scaffold(modifier = Modifier.fillMaxSize()) { innerPadding ->

                }
            }
        }
    }
}

