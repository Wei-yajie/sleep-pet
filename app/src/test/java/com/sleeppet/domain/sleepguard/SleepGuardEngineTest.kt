package com.sleeppet.domain.sleepguard

import com.sleeppet.domain.model.SleepGuardRuntimeState
import com.sleeppet.domain.model.UserSettings
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneOffset
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class SleepGuardEngineTest {
    private val zone = ZoneOffset.UTC
    private val engine = SleepGuardEngine()
    private val settings = UserSettings(
        sleepStartMinute = 23 * 60,
        sleepEndMinute = 7 * 60,
        reminderThresholdMinutes = 5,
        setupCompleted = true,
    )
    private val watched = setOf("youtube", "bilibili")

    @Test
    fun crossingMidnightUsesStartInclusiveEndExclusiveWindow() {
        val calculator = SleepWindowCalculator()
        assertTrue(calculator.isInside(23 * 60, 23 * 60, 7 * 60))
        assertTrue(calculator.isInside(6 * 60 + 59, 23 * 60, 7 * 60))
        assertFalse(calculator.isInside(7 * 60, 23 * 60, 7 * 60))
        assertFalse(calculator.isInside(22 * 60 + 59, 23 * 60, 7 * 60))
    }

    @Test
    fun nonCrossingWindowUsesStartInclusiveEndExclusiveWindow() {
        val calculator = SleepWindowCalculator()
        assertTrue(calculator.isInside(21 * 60, 21 * 60, 23 * 60))
        assertTrue(calculator.isInside(22 * 60 + 59, 21 * 60, 23 * 60))
        assertFalse(calculator.isInside(23 * 60, 21 * 60, 23 * 60))
        assertFalse(calculator.isInside(20 * 60 + 59, 21 * 60, 23 * 60))
    }

    @Test
    fun equalTimesAreInvalid() {
        val calculator = SleepWindowCalculator()
        assertFalse(calculator.isValid(23 * 60, 23 * 60))
        assertFalse(calculator.isInside(23 * 60, 23 * 60, 23 * 60))
    }

    @Test
    fun nightDateAttributesAfterMidnightToPreviousStartDate() {
        val calculator = NightDateCalculator()
        val nightDate = calculator.calculate(
            Instant.parse("2026-07-10T01:30:00Z"),
            zone,
            23 * 60,
            7 * 60,
        )
        assertEquals(LocalDate.parse("2026-07-09"), nightDate)
    }

    @Test
    fun watchedUsageMustReachThresholdBeforeTriggering() {
        val started = evaluate("2026-07-09T23:00:00Z", foreground = "youtube")
        val before = evaluate("2026-07-09T23:04:59Z", foreground = "youtube", runtime = started.runtimeState)
        assertEquals(SleepGuardDecisionReason.BELOW_THRESHOLD, before.reason)
        val trigger = evaluate("2026-07-09T23:05:00Z", foreground = "youtube", runtime = before.runtimeState)
        assertEquals(SleepGuardDecisionReason.TRIGGER, trigger.reason)
        assertEquals(1, trigger.runtimeState.automaticReminderCount)
    }

    @Test
    fun switchingBetweenWatchedAppsKeepsContinuousUsage() {
        val started = evaluate("2026-07-09T23:00:00Z", foreground = "youtube")
        val first = evaluate("2026-07-09T23:02:00Z", foreground = "youtube", runtime = started.runtimeState)
        val switched = evaluate("2026-07-09T23:05:00Z", foreground = "bilibili", runtime = first.runtimeState)
        assertEquals(SleepGuardDecisionReason.TRIGGER, switched.reason)
    }

    @Test
    fun switchingToNonWatchedAppResetsUsage() {
        val started = evaluate("2026-07-09T23:00:00Z", foreground = "youtube")
        val first = evaluate("2026-07-09T23:04:00Z", foreground = "youtube", runtime = started.runtimeState)
        val reset = evaluate("2026-07-09T23:05:00Z", foreground = "instagram", runtime = first.runtimeState)
        assertEquals(SleepGuardDecisionReason.APP_NOT_WATCHED, reset.reason)
        val resumed = evaluate("2026-07-09T23:09:00Z", foreground = "youtube", runtime = reset.runtimeState)
        assertEquals(SleepGuardDecisionReason.BELOW_THRESHOLD, resumed.reason)
    }

    @Test
    fun snoozeBlocksUntilExpiration() {
        val runtime = SleepGuardRuntimeState(
            nightDate = LocalDate.parse("2026-07-09"),
            watchedUsageStartedAt = Instant.parse("2026-07-09T23:00:00Z"),
            snoozedUntil = Instant.parse("2026-07-09T23:10:00Z"),
        )
        val active = evaluate("2026-07-09T23:08:00Z", "youtube", runtime)
        assertEquals(SleepGuardDecisionReason.SNOOZED, active.reason)
        val expired = evaluate("2026-07-09T23:10:00Z", "youtube", active.runtimeState)
        assertEquals(SleepGuardDecisionReason.TRIGGER, expired.reason)
    }

    @Test
    fun disabledTonightResetsOnNextNight() {
        val disabled = SleepGuardRuntimeState(
            nightDate = LocalDate.parse("2026-07-09"),
            disabledNightDate = LocalDate.parse("2026-07-09"),
            watchedUsageStartedAt = Instant.parse("2026-07-09T23:00:00Z"),
        )
        val current = evaluate("2026-07-10T01:00:00Z", "youtube", disabled)
        assertEquals(SleepGuardDecisionReason.DISABLED_TONIGHT, current.reason)
        val next = evaluate("2026-07-10T23:05:00Z", "youtube", current.runtimeState)
        assertEquals(SleepGuardDecisionReason.BELOW_THRESHOLD, next.reason)
        assertEquals(null, next.runtimeState.disabledNightDate)
    }

    @Test
    fun maxAutomaticRemindersStopsFurtherTriggers() {
        val runtime = SleepGuardRuntimeState(
            nightDate = LocalDate.parse("2026-07-09"),
            watchedUsageStartedAt = Instant.parse("2026-07-09T23:00:00Z"),
            automaticReminderCount = 3,
        )
        val result = evaluate("2026-07-09T23:10:00Z", "youtube", runtime)
        assertEquals(SleepGuardDecisionReason.MAX_REMINDERS_REACHED, result.reason)
        assertFalse(result.shouldTrigger)
    }

    @Test
    fun automaticReExpansionIncrementsReminderCount() {
        val runtime = SleepGuardRuntimeState(
            nightDate = LocalDate.parse("2026-07-09"),
            watchedUsageStartedAt = Instant.parse("2026-07-09T23:05:00Z"),
            automaticReminderCount = 1,
            lastAutomaticReminderAt = Instant.parse("2026-07-09T23:05:00Z"),
        )

        val result = evaluate("2026-07-09T23:10:00Z", "youtube", runtime)

        assertEquals(SleepGuardDecisionReason.TRIGGER, result.reason)
        assertEquals(2, result.runtimeState.automaticReminderCount)
    }

    private fun evaluate(
        timestamp: String,
        foreground: String?,
        runtime: SleepGuardRuntimeState = SleepGuardRuntimeState(),
    ) = engine.evaluate(
        now = Instant.parse(timestamp),
        zoneId = zone,
        settings = settings,
        watchedAppIds = watched,
        foregroundAppId = foreground,
        runtimeState = runtime,
    )
}
