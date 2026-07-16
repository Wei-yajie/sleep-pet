package com.sleeppet.ui.sleepmode

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.sleeppet.R
import com.sleeppet.app.AppContainer
import com.sleeppet.domain.model.SleepSound
import com.sleeppet.domain.model.UserSettings
import com.sleeppet.domain.pet.PetPose
import com.sleeppet.domain.pet.PetVisualState
import com.sleeppet.ui.components.PetAppearance
import com.sleeppet.ui.components.SleepPetTextButton
import com.sleeppet.ui.theme.SleepPetSpacing
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

@Composable
fun SleepModeRoute(
    container: AppContainer,
    sessionId: String,
    sound: SleepSound,
) {
    val settings by container.settingsRepository.settings.collectAsState(initial = UserSettings())
    val scope = rememberCoroutineScope()
    var messageVisible by rememberSaveable { mutableStateOf(true) }
    var soundStopped by rememberSaveable { mutableStateOf(sound == SleepSound.SILENT) }

    LaunchedEffect(container, sessionId, sound) {
        container.nightSessionLifecycle.complete(sessionId)
        if (sound == SleepSound.SILENT) {
            container.sleepAudioPlayer.stop()
        } else {
            container.sleepAudioPlayer.play(sound)
        }
        delay(MESSAGE_VISIBLE_MILLIS)
        messageVisible = false
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(SleepModeBackground)
            .windowInsetsPadding(WindowInsets.safeDrawing)
            .padding(SleepPetSpacing.XLarge),
    ) {
        Column(
            modifier = Modifier.align(Alignment.Center),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(SleepPetSpacing.XLarge),
        ) {
            PetAppearance(
                visualState = PetVisualState(settings.petType, PetPose.SLEEPING_CURLED),
                size = 176.dp,
            )
            AnimatedVisibility(
                visible = messageVisible,
                exit = fadeOut(),
            ) {
                Text(
                    text = stringResource(R.string.sleep_mode_message),
                    color = SleepModeText,
                    style = MaterialTheme.typography.headlineSmall,
                    textAlign = TextAlign.Center,
                )
            }
        }
        if (!soundStopped) {
            SleepPetTextButton(
                text = stringResource(R.string.sleep_mode_stop_sound),
                onClick = {
                    soundStopped = true
                    scope.launch { container.sleepAudioPlayer.stop() }
                },
                modifier = Modifier.align(Alignment.BottomCenter),
            )
        }
    }
}

private val SleepModeBackground = Color(0xFF05070D)
private val SleepModeText = Color(0xFFD8DCEE)
private const val MESSAGE_VISIBLE_MILLIS = 10_000L
