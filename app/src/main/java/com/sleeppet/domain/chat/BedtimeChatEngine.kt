package com.sleeppet.domain.chat

import com.sleeppet.domain.model.ChatPath

enum class ChatContent {
    ENTRY,
    ANXIOUS_ASK_CONCERN,
    ANXIOUS_SET_ASIDE,
    ANXIOUS_ASK_SMALLEST_STEP,
    ANXIOUS_CLOSING,
    AVOIDING_ASK_FIRST_STEP,
    AVOIDING_ACKNOWLEDGE,
    AVOIDING_CLOSING,
    TIRED_ASK_HARDEST_MOMENT,
    TIRED_ACKNOWLEDGE,
    TIRED_CLOSING,
    HAPPY_ASK_SMALL_JOY,
    HAPPY_REFLECT,
    HAPPY_CLOSING,
    CANNOT_STOP_ASK_REASON,
    CANNOT_STOP_PUT_PHONE_AWAY,
    CANNOT_STOP_COUNTDOWN,
    CANNOT_STOP_CLOSING,
}

enum class ChatInteraction {
    CHOOSE_PATH,
    ENTER_TEXT,
    CONTINUE,
    CHOOSE_STOP_REASON,
    COUNTDOWN,
}

enum class CannotStopReason {
    WANT_TO_KEEP_WATCHING,
    HANDS_KEEP_MOVING,
}

data class BedtimeChatState(
    val path: ChatPath? = null,
    val content: ChatContent = ChatContent.ENTRY,
    val interaction: ChatInteraction = ChatInteraction.CHOOSE_PATH,
    val countdownSecondsRemaining: Int? = null,
    val completed: Boolean = false,
)

sealed interface BedtimeChatEvent {
    data class ChoosePath(val path: ChatPath) : BedtimeChatEvent
    data class SubmitText(val text: String) : BedtimeChatEvent
    data object Continue : BedtimeChatEvent
    data object Finish : BedtimeChatEvent
    data class ChooseStopReason(val reason: CannotStopReason) : BedtimeChatEvent
    data object CountdownTick : BedtimeChatEvent
}

data class BedtimeChatTransition(
    val state: BedtimeChatState,
    val accepted: Boolean,
)

class BedtimeChatEngine {
    fun initialState() = BedtimeChatState()

    fun transition(state: BedtimeChatState, event: BedtimeChatEvent): BedtimeChatTransition {
        if (state.completed) return rejected(state)
        return when (event) {
            is BedtimeChatEvent.ChoosePath -> choosePath(state, event.path)
            is BedtimeChatEvent.SubmitText -> submitText(state, event.text)
            BedtimeChatEvent.Continue -> continueChat(state)
            BedtimeChatEvent.Finish -> finishChat(state)
            is BedtimeChatEvent.ChooseStopReason -> chooseStopReason(state)
            BedtimeChatEvent.CountdownTick -> tickCountdown(state)
        }
    }

    private fun choosePath(state: BedtimeChatState, path: ChatPath): BedtimeChatTransition {
        if (state.interaction != ChatInteraction.CHOOSE_PATH) return rejected(state)
        val content = when (path) {
            ChatPath.ANXIOUS -> ChatContent.ANXIOUS_ASK_CONCERN
            ChatPath.AVOIDING_TOMORROW -> ChatContent.AVOIDING_ASK_FIRST_STEP
            ChatPath.TIRED -> ChatContent.TIRED_ASK_HARDEST_MOMENT
            ChatPath.HAPPY -> ChatContent.HAPPY_ASK_SMALL_JOY
            ChatPath.CANNOT_STOP -> ChatContent.CANNOT_STOP_ASK_REASON
        }
        val interaction = if (path == ChatPath.CANNOT_STOP) {
            ChatInteraction.CHOOSE_STOP_REASON
        } else {
            ChatInteraction.ENTER_TEXT
        }
        return accepted(state.copy(path = path, content = content, interaction = interaction))
    }

    private fun submitText(state: BedtimeChatState, text: String): BedtimeChatTransition {
        if (state.interaction != ChatInteraction.ENTER_TEXT || text.isBlank()) return rejected(state)
        val next = when (state.content) {
            ChatContent.ANXIOUS_ASK_CONCERN -> state.copy(
                content = ChatContent.ANXIOUS_SET_ASIDE,
                interaction = ChatInteraction.CONTINUE,
            )
            ChatContent.ANXIOUS_ASK_SMALLEST_STEP -> state.copy(
                content = ChatContent.ANXIOUS_CLOSING,
                interaction = ChatInteraction.CONTINUE,
            )
            ChatContent.AVOIDING_ASK_FIRST_STEP -> state.copy(
                content = ChatContent.AVOIDING_ACKNOWLEDGE,
                interaction = ChatInteraction.CONTINUE,
            )
            ChatContent.TIRED_ASK_HARDEST_MOMENT -> state.copy(
                content = ChatContent.TIRED_ACKNOWLEDGE,
                interaction = ChatInteraction.CONTINUE,
            )
            ChatContent.HAPPY_ASK_SMALL_JOY -> state.copy(
                content = ChatContent.HAPPY_REFLECT,
                interaction = ChatInteraction.CONTINUE,
            )
            else -> return rejected(state)
        }
        return accepted(next)
    }

    private fun continueChat(state: BedtimeChatState): BedtimeChatTransition {
        if (state.interaction != ChatInteraction.CONTINUE) return rejected(state)
        val next = when (state.content) {
            ChatContent.ANXIOUS_SET_ASIDE -> state.copy(
                content = ChatContent.ANXIOUS_ASK_SMALLEST_STEP,
                interaction = ChatInteraction.ENTER_TEXT,
            )
            ChatContent.ANXIOUS_CLOSING,
            ChatContent.AVOIDING_CLOSING,
            ChatContent.TIRED_CLOSING,
            ChatContent.HAPPY_CLOSING,
            ChatContent.CANNOT_STOP_CLOSING,
            -> state.copy(completed = true)
            ChatContent.AVOIDING_ACKNOWLEDGE -> state.copy(content = ChatContent.AVOIDING_CLOSING)
            ChatContent.TIRED_ACKNOWLEDGE -> state.copy(content = ChatContent.TIRED_CLOSING)
            ChatContent.HAPPY_REFLECT -> state.copy(content = ChatContent.HAPPY_CLOSING)
            ChatContent.CANNOT_STOP_PUT_PHONE_AWAY -> state.copy(
                content = ChatContent.CANNOT_STOP_COUNTDOWN,
                interaction = ChatInteraction.COUNTDOWN,
                countdownSecondsRemaining = COUNTDOWN_SECONDS,
            )
            else -> return rejected(state)
        }
        return accepted(next)
    }

    private fun finishChat(state: BedtimeChatState): BedtimeChatTransition {
        if (state.interaction != ChatInteraction.CONTINUE) return rejected(state)
        return accepted(state.copy(completed = true))
    }

    private fun chooseStopReason(state: BedtimeChatState): BedtimeChatTransition {
        if (
            state.interaction != ChatInteraction.CHOOSE_STOP_REASON ||
            state.content != ChatContent.CANNOT_STOP_ASK_REASON
        ) {
            return rejected(state)
        }
        return accepted(
            state.copy(
                content = ChatContent.CANNOT_STOP_PUT_PHONE_AWAY,
                interaction = ChatInteraction.CONTINUE,
            ),
        )
    }

    private fun tickCountdown(state: BedtimeChatState): BedtimeChatTransition {
        if (state.interaction != ChatInteraction.COUNTDOWN) return rejected(state)
        val remaining = state.countdownSecondsRemaining ?: return rejected(state)
        return if (remaining <= 1) {
            accepted(
                state.copy(
                    content = ChatContent.CANNOT_STOP_CLOSING,
                    interaction = ChatInteraction.CONTINUE,
                    countdownSecondsRemaining = null,
                ),
            )
        } else {
            accepted(state.copy(countdownSecondsRemaining = remaining - 1))
        }
    }

    private fun accepted(state: BedtimeChatState) = BedtimeChatTransition(state, accepted = true)

    private fun rejected(state: BedtimeChatState) = BedtimeChatTransition(state, accepted = false)

    private companion object {
        const val COUNTDOWN_SECONDS = 10
    }
}
