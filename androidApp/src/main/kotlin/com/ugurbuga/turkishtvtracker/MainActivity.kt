package com.ugurbuga.turkishtvtracker

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.Composable
import androidx.compose.ui.tooling.preview.Preview

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        com.ugurbuga.turkishtvtracker.util.ApplicationContextProvider.context = applicationContext
        enableEdgeToEdge()
        super.onCreate(savedInstanceState)

        setContent {
            App()
        }
    }
}

@Preview(name = "[App] [1] [AndroidApp] [Default]")
@Composable
fun AppAndroidPreview() {
    App()
}