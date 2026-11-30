package com.qasim.servermsgapp

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.qasim.servermsgapp.ui.AppNavigation
import com.qasim.servermsgapp.ui.theme.SecureAppTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            SecureAppTheme {
                AppNavigation()
            }
        }
    }
}
