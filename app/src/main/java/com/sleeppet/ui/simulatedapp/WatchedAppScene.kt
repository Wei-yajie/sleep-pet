package com.sleeppet.ui.simulatedapp

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.sleeppet.R
import com.sleeppet.app.AppContainer
import com.sleeppet.domain.model.WatchedApp
import com.sleeppet.domain.model.UserSettings
import com.sleeppet.demo.reminder.PetReminderPresentationState
import com.sleeppet.ui.reminder.PetReminderOverlay
import com.sleeppet.domain.pet.PetPose
import com.sleeppet.domain.pet.PetVisualState
import com.sleeppet.ui.components.PetAppearance
import com.sleeppet.ui.components.SleepPetTextButton
import com.sleeppet.ui.theme.SleepPetShapes
import com.sleeppet.ui.theme.SleepPetSpacing
import kotlinx.coroutines.NonCancellable
import kotlinx.coroutines.awaitCancellation
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

private data class FeedCard(
    val titleResource: Int,
    val bodyResource: Int,
    val colors: List<Color>,
)

@Composable
fun WatchedAppRoute(
    container: AppContainer,
    appId: String,
    onBack: () -> Unit,
    onChat: () -> Unit,
) {
    var app by remember(appId) { mutableStateOf<WatchedApp?>(null) }
    LaunchedEffect(container, appId) {
        val savedApps = container.watchedAppRepository.watchedApps.first()
        app = savedApps.firstOrNull { it.id == appId }
            ?: savedApps.firstOrNull(WatchedApp::isSelected)
            ?: savedApps.firstOrNull()
    }

    val readyApp = app
    if (readyApp == null) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(MaterialTheme.colorScheme.background),
        )
    } else {
        val reminderState by container.demoReminderController.presentationState.collectAsState()
        val settings by container.settingsRepository.settings.collectAsState(initial = UserSettings())
        val scope = rememberCoroutineScope()
        LaunchedEffect(container, readyApp.id) {
            container.demoWatchedAppSession.enter(readyApp.id)
            try {
                awaitCancellation()
            } finally {
                withContext(NonCancellable) {
                    container.demoWatchedAppSession.leave()
                }
            }
        }
        Box(modifier = Modifier.fillMaxSize()) {
            WatchedAppScene(app = readyApp, onBack = onBack)
            if (reminderState is PetReminderPresentationState.Hidden) {
                AmbientWaitingPet(
                    petType = settings.petType,
                    onClick = container.sleepGuardReminderCoordinator::onMinimizedPetTapped,
                )
            }
            PetReminderOverlay(
                state = reminderState,
                petType = settings.petType,
                onChat = {
                    container.sleepGuardReminderCoordinator.dismissForChatHandoff()
                    onChat()
                },
                onSnooze = {
                    scope.launch { container.sleepGuardReminderCoordinator.snooze() }
                },
                onDisableTonight = {
                    scope.launch { container.sleepGuardReminderCoordinator.disableTonight() }
                },
                onMinimizedPetTapped = container.sleepGuardReminderCoordinator::onMinimizedPetTapped,
            )
        }
    }
}

@Composable
private fun AmbientWaitingPet(
    petType: com.sleeppet.domain.model.PetType,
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
                .semantics {
                    contentDescription = "安静等你的宠物"
                }
                .clickable(
                    onClickLabel = stringResource(R.string.reminder_expand_accessibility),
                    onClick = onClick,
                ),
        ) {
            PetAppearance(
                visualState = PetVisualState(petType, PetPose.WAITING_WITH_BLANKET),
                size = 88.dp,
            )
        }
    }
}

@Composable
private fun WatchedAppScene(
    app: WatchedApp,
    onBack: () -> Unit,
) {
    val cards = listOf(
        FeedCard(
            R.string.watched_scene_card_title_1,
            R.string.watched_scene_card_body_1,
            listOf(MaterialTheme.colorScheme.primary.copy(alpha = 0.55f), MaterialTheme.colorScheme.surface),
        ),
        FeedCard(
            R.string.watched_scene_card_title_2,
            R.string.watched_scene_card_body_2,
            listOf(MaterialTheme.colorScheme.tertiary.copy(alpha = 0.48f), MaterialTheme.colorScheme.surfaceVariant),
        ),
        FeedCard(
            R.string.watched_scene_card_title_3,
            R.string.watched_scene_card_body_3,
            listOf(MaterialTheme.colorScheme.secondary.copy(alpha = 0.50f), MaterialTheme.colorScheme.surface),
        ),
        FeedCard(
            R.string.watched_scene_card_title_4,
            R.string.watched_scene_card_body_4,
            listOf(MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.65f), MaterialTheme.colorScheme.surfaceVariant),
        ),
        FeedCard(
            R.string.watched_scene_card_title_5,
            R.string.watched_scene_card_body_5,
            listOf(MaterialTheme.colorScheme.tertiaryContainer.copy(alpha = 0.65f), MaterialTheme.colorScheme.surface),
        ),
    )

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .windowInsetsPadding(WindowInsets.safeDrawing),
        contentPadding = androidx.compose.foundation.layout.PaddingValues(
            start = SleepPetSpacing.Large,
            end = SleepPetSpacing.Large,
            bottom = SleepPetSpacing.XXLarge,
        ),
        verticalArrangement = Arrangement.spacedBy(SleepPetSpacing.Large),
    ) {
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                SleepPetTextButton(
                    text = stringResource(R.string.watched_scene_back),
                    onClick = onBack,
                )
                Column(modifier = Modifier.weight(1f), horizontalAlignment = Alignment.End) {
                    Text(
                        text = stringResource(R.string.watched_scene_title, app.displayName),
                        color = MaterialTheme.colorScheme.onBackground,
                        style = MaterialTheme.typography.titleLarge,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                    Text(
                        text = stringResource(R.string.watched_scene_topic),
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        style = MaterialTheme.typography.labelMedium,
                    )
                }
            }
        }
        item {
            Text(
                text = stringResource(R.string.watched_scene_subtitle),
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                style = MaterialTheme.typography.bodyLarge,
            )
        }
        items(items = cards, key = { it.titleResource }) { card ->
            Surface(
                shape = SleepPetShapes.Large,
                color = MaterialTheme.colorScheme.surface,
            ) {
                Column {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .aspectRatio(1.35f)
                            .background(Brush.linearGradient(card.colors)),
                        contentAlignment = Alignment.BottomStart,
                    ) {
                        Text(
                            text = stringResource(card.titleResource),
                            modifier = Modifier.padding(SleepPetSpacing.Large),
                            color = MaterialTheme.colorScheme.onBackground,
                            style = MaterialTheme.typography.headlineSmall,
                        )
                    }
                    Text(
                        text = stringResource(card.bodyResource),
                        modifier = Modifier.padding(
                            start = SleepPetSpacing.Large,
                            top = SleepPetSpacing.Large,
                            end = SleepPetSpacing.Large,
                        ),
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        style = MaterialTheme.typography.bodyMedium,
                    )
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(SleepPetSpacing.Large),
                        horizontalArrangement = Arrangement.spacedBy(SleepPetSpacing.XLarge),
                    ) {
                        Text(
                            text = stringResource(R.string.watched_scene_like),
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            style = MaterialTheme.typography.labelLarge,
                        )
                        Text(
                            text = stringResource(R.string.watched_scene_comment),
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            style = MaterialTheme.typography.labelLarge,
                        )
                        Text(
                            text = stringResource(R.string.watched_scene_share),
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            style = MaterialTheme.typography.labelLarge,
                        )
                    }
                }
            }
        }
    }
}
