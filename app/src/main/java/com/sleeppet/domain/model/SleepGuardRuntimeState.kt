package com.sleeppet.domain.model

import java.time.Instant
import java.time.LocalDate

data class SleepGuardRuntimeState(
    val nightDate: LocalDate? = null,
    val watchedUsageStartedAt: Instant? = null,
    val snoozedUntil: Instant? = null,
    val disabledNightDate: LocalDate? = null,
    val automaticReminderCount: Int = 0,
    val lastAutomaticReminderAt: Instant? = null,
)
