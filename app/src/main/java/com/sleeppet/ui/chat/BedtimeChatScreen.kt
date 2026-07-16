package com.sleeppet.ui.chat

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.Alignment
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp
import com.sleeppet.R
import com.sleeppet.app.AppContainer
import com.sleeppet.domain.chat.BedtimeChatEvent
import com.sleeppet.domain.chat.BedtimeChatState
import com.sleeppet.domain.chat.CannotStopReason
import com.sleeppet.domain.chat.ChatContent
import com.sleeppet.domain.chat.ChatInteraction
import com.sleeppet.domain.model.ChatPath
import com.sleeppet.domain.model.UserSettings
import com.sleeppet.ui.components.ChatBubbleSide
import com.sleeppet.ui.components.PetAppearance
import com.sleeppet.ui.components.SleepPetChatBubble
import com.sleeppet.ui.components.SleepPetPrimaryButton
import com.sleeppet.ui.components.SleepPetSecondaryButton
import com.sleeppet.domain.pet.PetPose
import com.sleeppet.domain.pet.PetVisualState
import com.sleeppet.ui.theme.SleepPetSpacing
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

private data class ChatLine(
    val text: String,
    val side: ChatBubbleSide,
    val content: ChatContent? = null,
)

@Composable
fun BedtimeChatRoute(
    container: AppContainer,
    onBack: () -> Unit,
    onCompleted: (String) -> Unit,
) {
    var sessionId by rememberSaveable { mutableStateOf<String?>(null) }
    val settings by container.settingsRepository.settings.collectAsState(initial = UserSettings())

    LaunchedEffect(container, sessionId) {
        if (sessionId != null) return@LaunchedEffect
        val runtimeNightDate = container.settingsRepository.sleepGuardRuntimeState.first().nightDate
        val resolvedNightDate = runtimeNightDate
            ?: container.appClock.now().atZone(container.appClock.zoneId()).toLocalDate()
        sessionId = container.nightSessionLifecycle.start(resolvedNightDate).id
    }

    BedtimeChatScreen(
        container = container,
        sessionId = sessionId,
        petType = settings.petType,
        onBack = onBack,
        onCompleted = onCompleted,
    )
}

@Composable
private fun BedtimeChatScreen(
    container: AppContainer,
    sessionId: String?,
    petType: com.sleeppet.domain.model.PetType,
    onBack: () -> Unit,
    onCompleted: (String) -> Unit,
) {
    val engine = container.bedtimeChatEngine
    var state by remember(engine) { mutableStateOf(engine.initialState()) }
    var input by remember { mutableStateOf("") }
    val scope = rememberCoroutineScope()
    val focusManager = LocalFocusManager.current
    val listState = rememberLazyListState()
    val entryText = stringResource(R.string.chat_entry)
    val lines = remember {
        mutableStateListOf(ChatLine(entryText, ChatBubbleSide.PET, ChatContent.ENTRY))
    }

    fun move(event: BedtimeChatEvent, userText: String? = null) {
        val transition = engine.transition(state, event)
        if (!transition.accepted) return
        userText?.let { lines += ChatLine(it, ChatBubbleSide.USER) }
        state = transition.state
        if (state.completed) {
            sessionId?.let(onCompleted)
        }
    }

    val currentContentText = chatContentText(state.content, state.countdownSecondsRemaining)
    LaunchedEffect(state.content, state.countdownSecondsRemaining) {
        if (lines.lastOrNull()?.text != currentContentText && !state.completed) {
            if (lines.lastOrNull()?.content == state.content) {
                lines[lines.lastIndex] = ChatLine(currentContentText, ChatBubbleSide.PET, state.content)
            } else {
                lines += ChatLine(currentContentText, ChatBubbleSide.PET, state.content)
            }
        }
        if (state.interaction == ChatInteraction.COUNTDOWN) {
            delay(1_000)
            val transition = engine.transition(state, BedtimeChatEvent.CountdownTick)
            if (transition.accepted) state = transition.state
        }
    }
    LaunchedEffect(lines.size) {
        if (lines.isNotEmpty()) listState.animateScrollToItem(lines.lastIndex)
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .windowInsetsPadding(WindowInsets.safeDrawing)
            .imePadding()
            .padding(horizontal = SleepPetSpacing.Large),
    ) {
        Box(
            modifier = Modifier.fillMaxWidth(),
            contentAlignment = Alignment.TopCenter,
        ) {
            PetAppearance(
                visualState = PetVisualState(petType, PetPose.NORMAL),
                size = 96.dp,
            )
        }
        LazyColumn(
            state = listState,
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(SleepPetSpacing.Medium),
        ) {
            items(lines.size, key = { it }) { index ->
                val line = lines[index]
                SleepPetChatBubble(text = line.text, side = line.side)
            }
        }
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = SleepPetSpacing.Large),
            verticalArrangement = Arrangement.spacedBy(SleepPetSpacing.Small),
        ) {
            when (state.interaction) {
                ChatInteraction.CHOOSE_PATH -> ChatPathChoices(
                    enabled = sessionId != null,
                    onBack = onBack,
                    onChoose = { path, label ->
                        move(BedtimeChatEvent.ChoosePath(path), label)
                        sessionId?.let { id ->
                            scope.launch { container.nightSessionLifecycle.recordChatPath(id, path) }
                        }
                    },
                )
                ChatInteraction.ENTER_TEXT -> {
                    OutlinedTextField(
                        value = input,
                        onValueChange = { input = it.take(MAX_INPUT_LENGTH) },
                        modifier = Modifier.fillMaxWidth(),
                        label = { Text(stringResource(R.string.chat_input_label)) },
                        supportingText = { Text(stringResource(R.string.chat_input_privacy)) },
                        maxLines = 2,
                        keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done),
                        keyboardActions = KeyboardActions(onDone = {
                            if (input.isNotBlank()) {
                                val submitted = input.trim()
                                input = ""
                                focusManager.clearFocus()
                                move(BedtimeChatEvent.SubmitText(submitted), submitted)
                            }
                        }),
                    )
                    SleepPetPrimaryButton(
                        text = stringResource(R.string.chat_send),
                        onClick = {
                            val submitted = input.trim()
                            input = ""
                            focusManager.clearFocus()
                            move(BedtimeChatEvent.SubmitText(submitted), submitted)
                        },
                        enabled = input.isNotBlank(),
                        modifier = Modifier.fillMaxWidth(),
                    )
                }
                ChatInteraction.CHOOSE_STOP_REASON -> {
                    val keepWatchingLabel = stringResource(R.string.chat_stop_keep_watching)
                    val handsMovingLabel = stringResource(R.string.chat_stop_hands_moving)
                    SleepPetSecondaryButton(
                        text = keepWatchingLabel,
                        onClick = {
                            move(
                                BedtimeChatEvent.ChooseStopReason(CannotStopReason.WANT_TO_KEEP_WATCHING),
                                keepWatchingLabel,
                            )
                        },
                        modifier = Modifier.fillMaxWidth(),
                    )
                    SleepPetSecondaryButton(
                        text = handsMovingLabel,
                        onClick = {
                            move(
                                BedtimeChatEvent.ChooseStopReason(CannotStopReason.HANDS_KEEP_MOVING),
                                handsMovingLabel,
                            )
                        },
                        modifier = Modifier.fillMaxWidth(),
                    )
                }
                ChatInteraction.CONTINUE -> {
                    SleepPetPrimaryButton(
                        text = if (isClosingContent(state.content)) {
                            stringResource(R.string.chat_choose_sound)
                        } else {
                            stringResource(R.string.chat_continue)
                        },
                        onClick = { move(BedtimeChatEvent.Continue) },
                        modifier = Modifier.fillMaxWidth(),
                    )
                    if (!isClosingContent(state.content)) {
                        SleepPetSecondaryButton(
                            text = stringResource(R.string.chat_finish),
                            onClick = { move(BedtimeChatEvent.Finish) },
                            modifier = Modifier.fillMaxWidth(),
                        )
                    }
                }
                ChatInteraction.COUNTDOWN -> Text(
                    text = stringResource(R.string.chat_countdown_hint),
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    style = MaterialTheme.typography.bodyMedium,
                )
            }
        }
    }
}

@Composable
private fun ChatPathChoices(
    enabled: Boolean,
    onBack: () -> Unit,
    onChoose: (ChatPath, String) -> Unit,
) {
    val choices = listOf(
        ChatPath.ANXIOUS to stringResource(R.string.chat_path_anxious),
        ChatPath.AVOIDING_TOMORROW to stringResource(R.string.chat_path_avoiding),
        ChatPath.TIRED to stringResource(R.string.chat_path_tired),
        ChatPath.HAPPY to stringResource(R.string.chat_path_happy),
        ChatPath.CANNOT_STOP to stringResource(R.string.chat_path_cannot_stop),
    )
    choices.forEach { (path, label) ->
        SleepPetSecondaryButton(
            text = label,
            onClick = { onChoose(path, label) },
            enabled = enabled,
            modifier = Modifier.fillMaxWidth(),
        )
    }
    SleepPetSecondaryButton(
        text = stringResource(R.string.chat_back),
        onClick = onBack,
        modifier = Modifier.fillMaxWidth(),
    )
}

@Composable
private fun chatContentText(content: ChatContent, countdown: Int?): String = when (content) {
    ChatContent.ENTRY -> stringResource(R.string.chat_entry)
    ChatContent.ANXIOUS_ASK_CONCERN -> stringResource(R.string.chat_anxious_ask)
    ChatContent.ANXIOUS_SET_ASIDE -> stringResource(R.string.chat_anxious_set_aside)
    ChatContent.ANXIOUS_ASK_SMALLEST_STEP -> stringResource(R.string.chat_anxious_small_step)
    ChatContent.ANXIOUS_CLOSING -> stringResource(R.string.chat_anxious_close)
    ChatContent.AVOIDING_ASK_FIRST_STEP -> stringResource(R.string.chat_avoiding_ask)
    ChatContent.AVOIDING_ACKNOWLEDGE -> stringResource(R.string.chat_avoiding_acknowledge)
    ChatContent.AVOIDING_CLOSING -> stringResource(R.string.chat_avoiding_close)
    ChatContent.TIRED_ASK_HARDEST_MOMENT -> stringResource(R.string.chat_tired_ask)
    ChatContent.TIRED_ACKNOWLEDGE -> stringResource(R.string.chat_tired_acknowledge)
    ChatContent.TIRED_CLOSING -> stringResource(R.string.chat_tired_close)
    ChatContent.HAPPY_ASK_SMALL_JOY -> stringResource(R.string.chat_happy_ask)
    ChatContent.HAPPY_REFLECT -> stringResource(R.string.chat_happy_reflect)
    ChatContent.HAPPY_CLOSING -> stringResource(R.string.chat_happy_close)
    ChatContent.CANNOT_STOP_ASK_REASON -> stringResource(R.string.chat_stop_ask)
    ChatContent.CANNOT_STOP_PUT_PHONE_AWAY -> stringResource(R.string.chat_stop_put_away)
    ChatContent.CANNOT_STOP_COUNTDOWN -> stringResource(R.string.chat_stop_countdown, countdown ?: 0)
    ChatContent.CANNOT_STOP_CLOSING -> stringResource(R.string.chat_stop_close)
}

private fun isClosingContent(content: ChatContent) = content in setOf(
    ChatContent.ANXIOUS_CLOSING,
    ChatContent.AVOIDING_CLOSING,
    ChatContent.TIRED_CLOSING,
    ChatContent.HAPPY_CLOSING,
    ChatContent.CANNOT_STOP_CLOSING,
)

private const val MAX_INPUT_LENGTH = 120
