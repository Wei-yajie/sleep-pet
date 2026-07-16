package com.sleeppet.domain.chat

import com.sleeppet.domain.model.ChatPath
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class BedtimeChatEngineTest {
    private val engine = BedtimeChatEngine()

    @Test
    fun everyPathTerminatesWithoutAnInfiniteContinuation() {
        ChatPath.entries.forEach { path ->
            val finalState = complete(path)
            assertTrue("$path should complete", finalState.completed)
            assertFalse(
                "completed $path must reject extra events",
                engine.transition(finalState, BedtimeChatEvent.Continue).accepted,
            )
        }
    }

    @Test
    fun illegalEventsAndBlankTextAreRejectedWithoutChangingState() {
        val initial = engine.initialState()
        assertRejected(initial, BedtimeChatEvent.SubmitText("too soon"))
        assertRejected(initial, BedtimeChatEvent.Continue)
        assertRejected(initial, BedtimeChatEvent.Finish)
        assertRejected(initial, BedtimeChatEvent.CountdownTick)

        val anxious = accepted(initial, BedtimeChatEvent.ChoosePath(ChatPath.ANXIOUS))
        assertRejected(anxious, BedtimeChatEvent.SubmitText("  "))
        assertRejected(
            anxious,
            BedtimeChatEvent.ChooseStopReason(CannotStopReason.HANDS_KEEP_MOVING),
        )
        assertRejected(anxious, BedtimeChatEvent.ChoosePath(ChatPath.TIRED))
    }

    @Test
    fun finishCompletesChatFromAContinueChoice() {
        var state = accepted(engine.initialState(), BedtimeChatEvent.ChoosePath(ChatPath.TIRED))
        state = accepted(state, BedtimeChatEvent.SubmitText("今天有点累"))

        val finished = accepted(state, BedtimeChatEvent.Finish)

        assertTrue(finished.completed)
    }

    @Test
    fun eachPathRejectsEventsThatDoNotMatchItsCurrentInteraction() {
        ChatPath.entries.forEach { path ->
            val firstState = accepted(engine.initialState(), BedtimeChatEvent.ChoosePath(path))
            assertRejected(firstState, BedtimeChatEvent.ChoosePath(ChatPath.HAPPY))
            assertRejected(firstState, BedtimeChatEvent.CountdownTick)
            when (path) {
                ChatPath.CANNOT_STOP -> assertRejected(
                    firstState,
                    BedtimeChatEvent.SubmitText("wrong event"),
                )
                else -> assertRejected(firstState, BedtimeChatEvent.Continue)
            }
        }
    }

    @Test
    fun cannotStopCountdownAdvancesOnlyAfterTenDeterministicTicks() {
        var state = accepted(
            engine.initialState(),
            BedtimeChatEvent.ChoosePath(ChatPath.CANNOT_STOP),
        )
        state = accepted(
            state,
            BedtimeChatEvent.ChooseStopReason(CannotStopReason.HANDS_KEEP_MOVING),
        )
        state = accepted(state, BedtimeChatEvent.Continue)
        assertEquals(ChatContent.CANNOT_STOP_COUNTDOWN, state.content)
        assertEquals(10, state.countdownSecondsRemaining)

        repeat(9) { state = accepted(state, BedtimeChatEvent.CountdownTick) }
        assertEquals(ChatContent.CANNOT_STOP_COUNTDOWN, state.content)
        assertEquals(1, state.countdownSecondsRemaining)

        state = accepted(state, BedtimeChatEvent.CountdownTick)
        assertEquals(ChatContent.CANNOT_STOP_CLOSING, state.content)
        assertEquals(null, state.countdownSecondsRemaining)
        assertFalse(state.completed)
        assertTrue(accepted(state, BedtimeChatEvent.Continue).completed)
    }

    private fun complete(path: ChatPath): BedtimeChatState {
        var state = accepted(engine.initialState(), BedtimeChatEvent.ChoosePath(path))
        state = when (path) {
            ChatPath.ANXIOUS -> {
                state = accepted(state, BedtimeChatEvent.SubmitText("一件担心的事"))
                state = accepted(state, BedtimeChatEvent.Continue)
                state = accepted(state, BedtimeChatEvent.SubmitText("写下第一步"))
                accepted(state, BedtimeChatEvent.Continue)
            }
            ChatPath.AVOIDING_TOMORROW,
            ChatPath.TIRED,
            ChatPath.HAPPY,
            -> {
                state = accepted(state, BedtimeChatEvent.SubmitText("一句话"))
                state = accepted(state, BedtimeChatEvent.Continue)
                accepted(state, BedtimeChatEvent.Continue)
            }
            ChatPath.CANNOT_STOP -> {
                state = accepted(
                    state,
                    BedtimeChatEvent.ChooseStopReason(CannotStopReason.WANT_TO_KEEP_WATCHING),
                )
                state = accepted(state, BedtimeChatEvent.Continue)
                repeat(10) { state = accepted(state, BedtimeChatEvent.CountdownTick) }
                accepted(state, BedtimeChatEvent.Continue)
            }
        }
        return state
    }

    private fun accepted(state: BedtimeChatState, event: BedtimeChatEvent): BedtimeChatState {
        val transition = engine.transition(state, event)
        assertTrue("Expected $event to be accepted from ${state.content}", transition.accepted)
        return transition.state
    }

    private fun assertRejected(state: BedtimeChatState, event: BedtimeChatEvent) {
        val transition = engine.transition(state, event)
        assertFalse(transition.accepted)
        assertEquals(state, transition.state)
    }
}
