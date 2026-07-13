package com.sleeppet.app.navigation

import androidx.compose.runtime.Composable
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.sleeppet.ui.launch.LaunchScreen

private object SleepPetRoute {
    const val Launch = "launch"
}

@Composable
fun SleepPetApp() {
    val navController = rememberNavController()

    NavHost(
        navController = navController,
        startDestination = SleepPetRoute.Launch,
    ) {
        composable(SleepPetRoute.Launch) {
            LaunchScreen()
        }
    }
}
