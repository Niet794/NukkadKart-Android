package com.nukkadkart.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.nukkadkart.app.presentation.home.HomeScreen
import com.nukkadkart.app.ui.theme.NukkadKartTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            NukkadKartTheme {
                HomeScreen()
            }
        }
    }
}
