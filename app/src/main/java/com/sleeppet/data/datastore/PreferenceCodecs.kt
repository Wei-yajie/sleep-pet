package com.sleeppet.data.datastore

import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.MutablePreferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import com.sleeppet.domain.model.PetType
import com.sleeppet.domain.model.SleepGuardRuntimeState
import com.sleeppet.domain.model.UserSettings
import java.time.Instant
import java.time.LocalDate

internal object PreferenceKeys {
    val petType = stringPreferencesKey("selected_pet_type")
    val sleepStartMinute = intPreferencesKey("sleep_start_minute")
    val sleepEndMinute = intPreferencesKey("sleep_end_minute")
    val reminderThresholdMinutes = intPreferencesKey("reminder_threshold_minutes")
    val setupCompleted = booleanPreferencesKey("setup_completed")
    val runtimeNightDate = stringPreferencesKey("runtime_night_date")
    val runtimeWatchedUsageStartedAt = longPreferencesKey("runtime_watched_usage_started_at")
    val runtimeSnoozedUntil = longPreferencesKey("runtime_snoozed_until")
    val runtimeDisabledNightDate = stringPreferencesKey("runtime_disabled_night_date")
    val runtimeAutomaticReminderCount = intPreferencesKey("runtime_automatic_reminder_count")
    val runtimeLastAutomaticReminderAt = longPreferencesKey("runtime_last_automatic_reminder_at")
}

internal fun Preferences.toUserSettings() = UserSettings(
    petType = get(PreferenceKeys.petType)?.let { value ->
        runCatching { PetType.valueOf(value) }.getOrNull()
    } ?: PetType.CAT,
    sleepStartMinute = get(PreferenceKeys.sleepStartMinute) ?: 23 * 60,
    sleepEndMinute = get(PreferenceKeys.sleepEndMinute) ?: 7 * 60,
    reminderThresholdMinutes = get(PreferenceKeys.reminderThresholdMinutes) ?: 10,
    setupCompleted = get(PreferenceKeys.setupCompleted) ?: false,
)

internal fun Preferences.toRuntimeState() = SleepGuardRuntimeState(
    nightDate = get(PreferenceKeys.runtimeNightDate)?.let(::parseLocalDate),
    watchedUsageStartedAt = get(PreferenceKeys.runtimeWatchedUsageStartedAt)?.let(Instant::ofEpochMilli),
    snoozedUntil = get(PreferenceKeys.runtimeSnoozedUntil)?.let(Instant::ofEpochMilli),
    disabledNightDate = get(PreferenceKeys.runtimeDisabledNightDate)?.let(::parseLocalDate),
    automaticReminderCount = get(PreferenceKeys.runtimeAutomaticReminderCount) ?: 0,
    lastAutomaticReminderAt = get(PreferenceKeys.runtimeLastAutomaticReminderAt)?.let(Instant::ofEpochMilli),
)

internal fun MutablePreferences.putSettings(settings: UserSettings) {
    this[PreferenceKeys.petType] = settings.petType.name
    this[PreferenceKeys.sleepStartMinute] = settings.sleepStartMinute
    this[PreferenceKeys.sleepEndMinute] = settings.sleepEndMinute
    this[PreferenceKeys.reminderThresholdMinutes] = settings.reminderThresholdMinutes
    this[PreferenceKeys.setupCompleted] = settings.setupCompleted
}

internal fun MutablePreferences.putRuntimeState(state: SleepGuardRuntimeState) {
    state.nightDate?.let { this[PreferenceKeys.runtimeNightDate] = it.toString() }
        ?: remove(PreferenceKeys.runtimeNightDate)
    state.watchedUsageStartedAt?.let { this[PreferenceKeys.runtimeWatchedUsageStartedAt] = it.toEpochMilli() }
        ?: remove(PreferenceKeys.runtimeWatchedUsageStartedAt)
    state.snoozedUntil?.let { this[PreferenceKeys.runtimeSnoozedUntil] = it.toEpochMilli() }
        ?: remove(PreferenceKeys.runtimeSnoozedUntil)
    state.disabledNightDate?.let { this[PreferenceKeys.runtimeDisabledNightDate] = it.toString() }
        ?: remove(PreferenceKeys.runtimeDisabledNightDate)
    this[PreferenceKeys.runtimeAutomaticReminderCount] = state.automaticReminderCount
    state.lastAutomaticReminderAt?.let { this[PreferenceKeys.runtimeLastAutomaticReminderAt] = it.toEpochMilli() }
        ?: remove(PreferenceKeys.runtimeLastAutomaticReminderAt)
}

private fun parseLocalDate(value: String): LocalDate? = runCatching { LocalDate.parse(value) }.getOrNull()
