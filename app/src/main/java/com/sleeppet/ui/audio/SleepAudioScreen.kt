package com.sleeppet.ui.audio

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.sleeppet.R
import com.sleeppet.app.AppContainer
import com.sleeppet.domain.model.SleepSound
import com.sleeppet.domain.model.UserSettings
import com.sleeppet.domain.pet.PetPose
import com.sleeppet.domain.pet.PetVisualState
import com.sleeppet.ui.components.PetAppearance
import com.sleeppet.ui.components.SleepPetPrimaryButton
import com.sleeppet.ui.components.SleepPetSelectableCard
import com.sleeppet.ui.components.SleepPetTextButton
import com.sleeppet.ui.theme.SleepPetSpacing
import kotlinx.coroutines.launch

@Composable
fun SleepAudioRoute(
    container: AppContainer,
    sessionId: String,
    onBack: () -> Unit,
    onContinue: (String, SleepSound) -> Unit,
) {
    val settings by container.settingsRepository.settings.collectAsState(initial = UserSettings())
    val scope = rememberCoroutineScope()
    var selected by remember { mutableStateOf(SleepSound.SILENT) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .windowInsetsPadding(WindowInsets.safeDrawing)
            .verticalScroll(rememberScrollState())
            .padding(horizontal = SleepPetSpacing.Large),
        verticalArrangement = Arrangement.spacedBy(SleepPetSpacing.Medium),
    ) {
        SleepPetTextButton(text = stringResource(R.string.audio_back), onClick = onBack)
        PetAppearance(
            visualState = PetVisualState(settings.petType, PetPose.NORMAL),
            size = 96.dp,
            modifier = Modifier.fillMaxWidth(),
        )
        Text(
            text = stringResource(R.string.audio_title),
            color = MaterialTheme.colorScheme.onBackground,
            style = MaterialTheme.typography.headlineMedium,
        )
        Text(
            text = stringResource(R.string.audio_subtitle),
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            style = MaterialTheme.typography.bodyLarge,
        )
        sleepSoundOptions().forEach { option ->
            val title = stringResource(option.titleResource)
            val subtitle = stringResource(option.subtitleResource)
            SleepPetSelectableCard(
                title = title,
                subtitle = subtitle,
                selected = selected == option.sound,
                onClick = {
                    selected = option.sound
                    scope.launch {
                        if (selected == SleepSound.SILENT) {
                            container.sleepAudioPlayer.stop()
                        } else {
                            container.sleepAudioPlayer.play(selected)
                        }
                    }
                },
            )
        }
        SleepPetPrimaryButton(
            text = stringResource(R.string.audio_enter_sleep),
            onClick = { onContinue(sessionId, selected) },
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = SleepPetSpacing.XLarge),
        )
    }
}

private data class SleepSoundOption(
    val sound: SleepSound,
    val titleResource: Int,
    val subtitleResource: Int,
)

private fun sleepSoundOptions() = listOf(
    SleepSoundOption(SleepSound.RAIN, R.string.audio_rain, R.string.audio_rain_note),
    SleepSoundOption(SleepSound.WHITE_NOISE, R.string.audio_white_noise, R.string.audio_white_noise_note),
    SleepSoundOption(SleepSound.OCEAN, R.string.audio_ocean, R.string.audio_ocean_note),
    SleepSoundOption(SleepSound.PET_GOODNIGHT, R.string.audio_pet_goodnight, R.string.audio_pet_goodnight_note),
    SleepSoundOption(SleepSound.SILENT, R.string.audio_silent, R.string.audio_silent_note),
)
