package com.sleeppet.domain.sleepguard

import com.sleeppet.domain.model.SleepGuardRuntimeState
import com.sleeppet.domain.model.UserSettings
import java.time.Duration
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId

enum class SleepGuardDecisionReason {
    OUTSIDE_WINDOW,
    NO_FOREGROUND_APP,
    APP_NOT_WATCHED,
    BELOW_THRESHOLD,
    SNOOZED,
    DISABLED_TONIGHT,
    MAX_REMINDERS_REACHED,
    TRIGGER,
}

data class SleepGuardDecision(
    val shouldTrigger: Boolean,
    val reason: SleepGuardDecisionReason,
    val nightDate: LocalDate?,
    val runtimeState: SleepGuardRuntimeState,
    val continuousUsage: Duration = Duration.ZERO,
)

class SleepWindowCalculator {
    fun isValid(startMinute: Int, endMinute: Int): Boolean =
        startMinute in 0 until MINUTES_PER_DAY &&
            endMinute in 0 until MINUTES_PER_DAY &&
            startMinute != endMinute

    fun isInside(minuteOfDay: Int, startMinute: Int, endMinute: Int): Boolean {
        if (!isValid(startMinute, endMinute)) return false
        return if (startMinute < endMinute) {
            minuteOfDay in startMinute until endMinute
        } else {
            minuteOfDay >= startMinute || minuteOfDay < endMinute
        }
    }

    fun isInside(instant: Instant, zoneId: ZoneId, startMinute: Int, endMinute: Int): Boolean {
        val localTime = instant.atZone(zoneId).toLocalTime()
        return isInside(localTime.hour * 60 + localTime.minute, startMinute, endMinute)
    }

    private companion object {
        const val MINUTES_PER_DAY = 24 * 60
    }
}

class NightDateCalculator(
    private val sleepWindowCalculator: SleepWindowCalculator = SleepWindowCalculator(),
) {
    fun calculate(
        instant: Instant,
        zoneId: ZoneId,
        startMinute: Int,
        endMinute: Int,
    ): LocalDate? {
        val local = instant.atZone(zoneId)
        val minuteOfDay = local.hour * 60 + local.minute
        if (!sleepWindowCalculator.isInside(minuteOfDay, startMinute, endMinute)) return null
        return if (startMinute > endMinute && minuteOfDay < endMinute) {
            local.toLocalDate().minusDays(1)
        } else {
            local.toLocalDate()
        }
    }
}

class SleepGuardEngine(
    private val sleepWindowCalculator: SleepWindowCalculator = SleepWindowCalculator(),
    private val nightDateCalculator: NightDateCalculator = NightDateCalculator(sleepWindowCalculator),
    private val maxAutomaticReminders: Int = DEFAULT_MAX_AUTOMATIC_REMINDERS,
) {
    fun evaluate(
        now: Instant,
        zoneId: ZoneId,
        settings: UserSettings,
        watchedAppIds: Set<String>,
        foregroundAppId: String?,
        runtimeState: SleepGuardRuntimeState,
    ): SleepGuardDecision {
        val nightDate = nightDateCalculator.calculate(
            instant = now,
            zoneId = zoneId,
            startMinute = settings.sleepStartMinute,
            endMinute = settings.sleepEndMinute,
        )
        if (nightDate == null) {
            return decision(
                reason = SleepGuardDecisionReason.OUTSIDE_WINDOW,
                nightDate = null,
                runtimeState = runtimeState.copy(
                    nightDate = null,
                    watchedUsageStartedAt = null,
                ),
            )
        }

        val state = normalizeForNight(runtimeState, nightDate)
        if (foregroundAppId == null) {
            return decision(SleepGuardDecisionReason.NO_FOREGROUND_APP, nightDate, state.copy(watchedUsageStartedAt = null))
        }
        if (foregroundAppId !in watchedAppIds) {
            return decision(SleepGuardDecisionReason.APP_NOT_WATCHED, nightDate, state.copy(watchedUsageStartedAt = null))
        }

        val usageStartedAt = state.watchedUsageStartedAt ?: now
        val continuousUsage = if (now.isBefore(usageStartedAt)) Duration.ZERO else Duration.between(usageStartedAt, now)
        val withUsage = state.copy(watchedUsageStartedAt = if (now.isBefore(usageStartedAt)) now else usageStartedAt)
        if (withUsage.snoozedUntil?.isAfter(now) == true) {
            return decision(SleepGuardDecisionReason.SNOOZED, nightDate, withUsage, continuousUsage)
        }
        if (withUsage.disabledNightDate == nightDate) {
            return decision(SleepGuardDecisionReason.DISABLED_TONIGHT, nightDate, withUsage, continuousUsage)
        }
        if (withUsage.automaticReminderCount >= maxAutomaticReminders) {
            return decision(SleepGuardDecisionReason.MAX_REMINDERS_REACHED, nightDate, withUsage, continuousUsage)
        }
        if (continuousUsage < Duration.ofMinutes(settings.reminderThresholdMinutes.toLong())) {
            return decision(SleepGuardDecisionReason.BELOW_THRESHOLD, nightDate, withUsage, continuousUsage)
        }

        return decision(
            reason = SleepGuardDecisionReason.TRIGGER,
            nightDate = nightDate,
            runtimeState = withUsage.copy(
                watchedUsageStartedAt = now,
                automaticReminderCount = withUsage.automaticReminderCount + 1,
                lastAutomaticReminderAt = now,
                snoozedUntil = null,
            ),
            continuousUsage = continuousUsage,
        )
    }

    private fun normalizeForNight(state: SleepGuardRuntimeState, nightDate: LocalDate): SleepGuardRuntimeState {
        if (state.nightDate == nightDate) return state
        return SleepGuardRuntimeState(
            nightDate = nightDate,
            disabledNightDate = null,
        )
    }

    private fun decision(
        reason: SleepGuardDecisionReason,
        nightDate: LocalDate?,
        runtimeState: SleepGuardRuntimeState,
        continuousUsage: Duration = Duration.ZERO,
    ) = SleepGuardDecision(
        shouldTrigger = reason == SleepGuardDecisionReason.TRIGGER,
        reason = reason,
        nightDate = nightDate,
        runtimeState = runtimeState,
        continuousUsage = continuousUsage,
    )

    private companion object {
        const val DEFAULT_MAX_AUTOMATIC_REMINDERS = 3
    }
}
