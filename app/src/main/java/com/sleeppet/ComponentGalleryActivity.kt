package com.sleeppet

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.sleeppet.ui.components.SleepPetComponentGalleryScreen
import com.sleeppet.ui.theme.SleepPetTheme

class ComponentGalleryActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            SleepPetTheme {
                SleepPetComponentGalleryScreen()
            }
        }
    }
}
