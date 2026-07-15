package com.sleeppet.ui.simulatedapp

import androidx.compose.foundation.background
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
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.sleeppet.R
import com.sleeppet.app.AppContainer
import com.sleeppet.domain.model.WatchedApp
import com.sleeppet.ui.components.SleepPetTextButton
import com.sleeppet.ui.theme.SleepPetShapes
import com.sleeppet.ui.theme.SleepPetSpacing
import kotlinx.coroutines.flow.first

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
        WatchedAppScene(app = readyApp, onBack = onBack)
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
        items(cards) { card ->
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
                        modifier = Modifier.padding(SleepPetSpacing.Large),
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        style = MaterialTheme.typography.bodyMedium,
                    )
                }
            }
        }
    }
}
