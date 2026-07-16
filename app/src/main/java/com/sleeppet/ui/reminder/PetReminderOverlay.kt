package com.sleeppet.ui.reminder

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.sleeppet.R
import com.sleeppet.demo.reminder.PetReminderPresentationState
import com.sleeppet.domain.model.PetType
import com.sleeppet.domain.pet.PetPose
import com.sleeppet.domain.pet.PetVisualState
import com.sleeppet.ui.components.PetAppearance
import com.sleeppet.ui.components.SleepPetPrimaryButton
import com.sleeppet.ui.components.SleepPetSecondaryButton
import com.sleeppet.ui.components.SleepPetTextButton
import com.sleeppet.ui.theme.SleepPetShapes
import com.sleeppet.ui.theme.SleepPetSpacing

@Composable
fun PetReminderOverlay(
    state: PetReminderPresentationState,
    petType: PetType,
    onChat: () -> Unit,
    onSnooze: () -> Unit,
    onDisableTonight: () -> Unit,
    onMinimizedPetTapped: () -> Unit,
) {
    when (state) {
        PetReminderPresentationState.Hidden -> Unit
        is PetReminderPresentationState.Expanded -> ExpandedReminder(
            state = state,
            petType = petType,
            onChat = onChat,
            onSnooze = onSnooze,
            onDisableTonight = onDisableTonight,
        )
        is PetReminderPresentationState.Minimized -> MinimizedReminder(
            state = state,
            petType = petType,
            onClick = onMinimizedPetTapped,
        )
    }
}

@Composable
private fun ExpandedReminder(
    state: PetReminderPresentationState.Expanded,
    petType: PetType,
    onChat: () -> Unit,
    onSnooze: () -> Unit,
    onDisableTonight: () -> Unit,
) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black.copy(alpha = 0.34f))
            .padding(SleepPetSpacing.Large),
        contentAlignment = Alignment.BottomCenter,
    ) {
        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = SleepPetShapes.Large,
            color = MaterialTheme.colorScheme.surface,
            tonalElevation = 6.dp,
        ) {
            Column(
                modifier = Modifier.padding(SleepPetSpacing.XLarge),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(SleepPetSpacing.Medium),
            ) {
                PetAppearance(
                    visualState = PetVisualState(petType, PetPose.WAITING_SITTING),
                    size = 116.dp,
                )
                Text(
                    text = state.model.title,
                    color = MaterialTheme.colorScheme.onSurface,
                    style = MaterialTheme.typography.headlineSmall,
                )
                Text(
                    text = state.model.message,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    style = MaterialTheme.typography.bodyLarge,
                )
                SleepPetPrimaryButton(
                    text = stringResource(R.string.reminder_chat),
                    onClick = onChat,
                    modifier = Modifier.fillMaxWidth(),
                )
                SleepPetSecondaryButton(
                    text = stringResource(R.string.reminder_snooze),
                    onClick = onSnooze,
                    modifier = Modifier.fillMaxWidth(),
                )
                SleepPetTextButton(
                    text = stringResource(R.string.reminder_disable_tonight),
                    onClick = onDisableTonight,
                    modifier = Modifier.fillMaxWidth(),
                )
            }
        }
    }
}

@Composable
private fun MinimizedReminder(
    state: PetReminderPresentationState.Minimized,
    petType: PetType,
    onClick: () -> Unit,
) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .windowInsetsPadding(WindowInsets.safeDrawing)
            .padding(SleepPetSpacing.Large),
        contentAlignment = Alignment.TopEnd,
    ) {
        Box(
            modifier = Modifier
                .semantics { contentDescription = state.model.accessibilityLabel }
                .clickable(
                    onClickLabel = stringResource(R.string.reminder_expand_accessibility),
                    onClick = onClick,
                ),
        ) {
            PetAppearance(
                visualState = PetVisualState(petType, PetPose.WAITING_WITH_BLANKET),
                size = 84.dp,
            )
        }
    }
}
