package com.sleeppet.app.navigation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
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
import com.sleeppet.domain.model.SleepSound
import com.sleeppet.domain.model.UserSettings
import com.sleeppet.ui.audio.SleepAudioRoute
import com.sleeppet.ui.chat.BedtimeChatRoute
import com.sleeppet.ui.home.SleepPetHomeScreen
import com.sleeppet.ui.setup.SleepGuardSetupRoute
import com.sleeppet.ui.simulatedapp.WatchedAppRoute
import com.sleeppet.ui.sleepmode.SleepModeRoute
import kotlinx.coroutines.flow.first

private object SleepPetRoute {
    const val Entry = "entry"
    const val Setup = "setup"
    const val Home = "home"
    const val WatchedApp = "watched-app"
    const val Chat = "chat"
    const val Audio = "audio"
    const val Sleep = "sleep"
    const val AppIdArgument = "appId"
    const val SessionIdArgument = "sessionId"
    const val SoundArgument = "sound"

    fun watchedApp(appId: String) = "$WatchedApp/$appId"
    fun audio(sessionId: String) = "$Audio/$sessionId"
    fun sleep(sessionId: String, sound: SleepSound) = "$Sleep/$sessionId/${sound.name}"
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
                    SleepPetRoute.Home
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
        composable(SleepPetRoute.Home) {
            val settings by container.settingsRepository.settings.collectAsState(initial = UserSettings())
            val watchedApps by container.watchedAppRepository.watchedApps.collectAsState(initial = emptyList())
            SleepPetHomeScreen(
                petType = settings.petType,
                onStartBedtime = {
                    val selectedAppId = watchedApps.firstOrNull { it.isSelected }?.id
                    if (selectedAppId != null) {
                        navController.navigate(SleepPetRoute.watchedApp(selectedAppId))
                    }
                },
                onEditSetup = { navController.navigate(SleepPetRoute.Setup) },
            )
        }
        composable("${SleepPetRoute.WatchedApp}/{${SleepPetRoute.AppIdArgument}}") { entry ->
            val appId = entry.arguments?.getString(SleepPetRoute.AppIdArgument).orEmpty()
            WatchedAppRoute(
                container = container,
                appId = appId,
                onBack = {
                    if (!navController.popBackStack(SleepPetRoute.Home, inclusive = false)) {
                        navController.navigate(SleepPetRoute.Home) { launchSingleTop = true }
                    }
                },
                onChat = { navController.navigate(SleepPetRoute.Chat) },
            )
        }
        composable(SleepPetRoute.Chat) {
            BedtimeChatRoute(
                container = container,
                onBack = { navController.popBackStack() },
                onCompleted = { sessionId ->
                    navController.navigate(SleepPetRoute.audio(sessionId)) {
                        popUpTo(SleepPetRoute.Chat) { inclusive = true }
                    }
                },
            )
        }
        composable("${SleepPetRoute.Audio}/{${SleepPetRoute.SessionIdArgument}}") { entry ->
            val sessionId = entry.arguments?.getString(SleepPetRoute.SessionIdArgument).orEmpty()
            SleepAudioRoute(
                container = container,
                sessionId = sessionId,
                onBack = { navController.popBackStack() },
                onContinue = { id, sound ->
                    navController.navigate(SleepPetRoute.sleep(id, sound)) {
                        popUpTo(SleepPetRoute.Audio) { inclusive = true }
                    }
                },
            )
        }
        composable(
            "${SleepPetRoute.Sleep}/{${SleepPetRoute.SessionIdArgument}}/{${SleepPetRoute.SoundArgument}}",
        ) { entry ->
            val sessionId = entry.arguments?.getString(SleepPetRoute.SessionIdArgument).orEmpty()
            val sound = entry.arguments?.getString(SleepPetRoute.SoundArgument)
                ?.let { value -> runCatching { SleepSound.valueOf(value) }.getOrNull() }
                ?: SleepSound.SILENT
            SleepModeRoute(
                container = container,
                sessionId = sessionId,
                sound = sound,
            )
        }
    }
}
