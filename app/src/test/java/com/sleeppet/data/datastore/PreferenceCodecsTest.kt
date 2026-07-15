package com.sleeppet.data.datastore

import androidx.datastore.preferences.core.mutablePreferencesOf
import com.sleeppet.domain.model.PetType
import com.sleeppet.domain.model.SleepGuardRuntimeState
import com.sleeppet.domain.model.UserSettings
import java.time.Instant
import java.time.LocalDate
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Assert.assertNull
import org.junit.Test

class PreferenceCodecsTest {
    @Test
    fun defaultsAndFullValuesDecodeDeterministically() {
        val preferences = mutablePreferencesOf()
        assertEquals(UserSettings(), preferences.toUserSettings())
        assertEquals(SleepGuardRuntimeState(), preferences.toRuntimeState())

        val settings = UserSettings(PetType.DOG, 22 * 60, 6 * 60 + 30, 15, true)
        val runtime = SleepGuardRuntimeState(
            nightDate = LocalDate.of(2026, 7, 15),
            watchedUsageStartedAt = Instant.parse("2026-07-15T14:00:00Z"),
            snoozedUntil = Instant.parse("2026-07-15T14:05:00Z"),
            disabledNightDate = LocalDate.of(2026, 7, 15),
            automaticReminderCount = 2,
            lastAutomaticReminderAt = Instant.parse("2026-07-15T14:01:00Z"),
        )
        preferences.putSettings(settings)
        preferences.putRuntimeState(runtime)

        assertEquals(settings, preferences.toUserSettings())
        assertEquals(runtime, preferences.toRuntimeState())

        preferences.putRuntimeState(SleepGuardRuntimeState())
        assertNull(preferences[PreferenceKeys.runtimeNightDate])
        assertNull(preferences[PreferenceKeys.runtimeSnoozedUntil])
        assertEquals(0, preferences[PreferenceKeys.runtimeAutomaticReminderCount])
        assertTrue(preferences.toUserSettings().setupCompleted)
    }
}
