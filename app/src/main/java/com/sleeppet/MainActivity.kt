package com.sleeppet

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.sleeppet.app.navigation.SleepPetApp
import com.sleeppet.ui.theme.SleepPetTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            SleepPetTheme {
                SleepPetApp()
            }
        }
    }
}
