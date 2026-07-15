package com.sleeppet.app.navigation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.ui.platform.LocalContext
import androidx.compose.material3.MaterialTheme
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.sleeppet.SleepPetApplication
import com.sleeppet.app.AppContainer
import com.sleeppet.ui.setup.SleepGuardSetupRoute
import com.sleeppet.ui.simulatedapp.WatchedAppRoute
import kotlinx.coroutines.flow.first

private object SleepPetRoute {
    const val Entry = "entry"
    const val Setup = "setup"
    const val WatchedApp = "watched-app"
    const val AppIdArgument = "appId"

    fun watchedApp(appId: String) = "$WatchedApp/$appId"
}

@Composable
fun SleepPetApp(
    container: AppContainer = (LocalContext.current.applicationContext as SleepPetApplication).appContainer,
) {
    val navController = rememberNavController()

    NavHost(
        navController = navController,
        startDestination = SleepPetRoute.Entry,
    ) {
        composable(SleepPetRoute.Entry) {
            Box(
                modifier = androidx.compose.ui.Modifier
                    .fillMaxSize()
                    .background(MaterialTheme.colorScheme.background),
            )
            LaunchedEffect(container) {
                val settings = container.settingsRepository.settings.first()
                val selectedApp = container.watchedAppRepository.watchedApps.first()
                    .firstOrNull { it.isSelected }
                val destination = if (settings.setupCompleted && selectedApp != null) {
                    SleepPetRoute.watchedApp(selectedApp.id)
                } else {
                    SleepPetRoute.Setup
                }
                navController.navigate(destination) {
                    popUpTo(SleepPetRoute.Entry) { inclusive = true }
                }
            }
        }
        composable(SleepPetRoute.Setup) {
            SleepGuardSetupRoute(
                container = container,
                onSetupCompleted = { appId ->
                    navController.navigate(SleepPetRoute.watchedApp(appId)) {
                        launchSingleTop = true
                    }
                },
            )
        }
        composable("${SleepPetRoute.WatchedApp}/{${SleepPetRoute.AppIdArgument}}") { entry ->
            val appId = entry.arguments?.getString(SleepPetRoute.AppIdArgument).orEmpty()
            WatchedAppRoute(
                container = container,
                appId = appId,
                onBack = { navController.popBackStack() },
            )
        }
    }
}
