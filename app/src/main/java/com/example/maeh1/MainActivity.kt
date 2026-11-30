package com.example.maeh1

import android.util.Log
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.ui.Modifier
import com.google.firebase.FirebaseApp

class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        Log.d("APP_DEBUG", "MainActivity onCreate")

        FirebaseApp.initializeApp(this)

        setContent {
            MidlandsApp()
        }
    }

    override fun onResume() {
        super.onResume()
        Log.d("APP_DEBUG", "MainActivity onResume")
    }

    override fun onPause() {
        super.onPause()
        Log.d("APP_DEBUG", "MainActivity onPause")
    }

    override fun onDestroy() {
        super.onDestroy()
        Log.d("APP_DEBUG", "MainActivity onDestroy")
    }}
