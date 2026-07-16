package com.sleeppet.demo.sleepguard

import com.sleeppet.demo.apps.DemoForegroundAppReader
import com.sleeppet.demo.time.DemoAppClock
import com.sleeppet.domain.model.SleepGuardRuntimeState
import com.sleeppet.domain.model.UserSettings
import com.sleeppet.domain.model.WatchedApp
import com.sleeppet.domain.repository.SettingsRepository
import com.sleeppet.domain.repository.WatchedAppRepository
import com.sleeppet.domain.sleepguard.SleepGuardDecisionReason
import java.time.Clock
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneOffset
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class DemoSleepGuardMonitorTest {
    @Test
    fun monitorPublishesEngineTriggerAndPersistsRuntimeState() = runBlocking {
        val settingsRepository = FakeSettingsRepository(
            initialRuntime = SleepGuardRuntimeState(
                nightDate = LocalDate.parse("2026-07-09"),
                watchedUsageStartedAt = Instant.parse("2026-07-09T23:00:00Z"),
            ),
        )
        val watchedApps = FakeWatchedAppRepository(
            listOf(WatchedApp("youtube", "YouTube", "video", true)),
        )
        val foreground = DemoForegroundAppReader().apply { setForegroundAppId("youtube") }
        val monitor = DemoSleepGuardMonitor(
            settingsRepository = settingsRepository,
            watchedAppRepository = watchedApps,
            appClock = DemoAppClock(
                Clock.fixed(Instant.parse("2026-07-09T23:05:00Z"), ZoneOffset.UTC),
            ),
            foregroundAppReader = foreground,
        )

        val decision = monitor.evaluateOnce()

        assertEquals(SleepGuardDecisionReason.TRIGGER, decision.reason)
        assertTrue(decision.shouldTrigger)
        assertEquals(1, settingsRepository.runtime.value.automaticReminderCount)
    }

    @Test
    fun stoppingMonitorClearsContinuousUsage() = runBlocking {
        val settingsRepository = FakeSettingsRepository(
            initialRuntime = SleepGuardRuntimeState(
                watchedUsageStartedAt = Instant.parse("2026-07-09T23:00:00Z"),
            ),
        )
        val monitor = DemoSleepGuardMonitor(
            settingsRepository = settingsRepository,
            watchedAppRepository = FakeWatchedAppRepository(emptyList()),
            appClock = DemoAppClock(Clock.fixed(Instant.EPOCH, ZoneOffset.UTC)),
            foregroundAppReader = DemoForegroundAppReader(),
        )

        monitor.stopAndResetUsage()

        assertEquals(null, settingsRepository.runtime.value.watchedUsageStartedAt)
    }

    @Test
    fun demoEntryClearsBlockingRuntimeThatHasNoNightDate() {
        val stale = SleepGuardRuntimeState(
            automaticReminderCount = 3,
            snoozedUntil = Instant.parse("2026-07-16T23:30:00Z"),
            lastAutomaticReminderAt = Instant.parse("2026-07-16T23:20:00Z"),
        )

        assertEquals(SleepGuardRuntimeState(), stale.prepareForDemoEntry())
    }

    @Test
    fun demoEntryKeepsCurrentNightConditionsButRestartsContinuousUsage() {
        val nightDate = LocalDate.parse("2026-07-16")
        val currentNight = SleepGuardRuntimeState(
            nightDate = nightDate,
            watchedUsageStartedAt = Instant.parse("2026-07-16T23:00:00Z"),
            automaticReminderCount = 1,
        )

        assertEquals(
            currentNight.copy(watchedUsageStartedAt = null),
            currentNight.prepareForDemoEntry(),
        )
    }
}

private class FakeSettingsRepository(
    settings: UserSettings = UserSettings(
        sleepStartMinute = 23 * 60,
        sleepEndMinute = 7 * 60,
        reminderThresholdMinutes = 5,
        setupCompleted = true,
    ),
    initialRuntime: SleepGuardRuntimeState = SleepGuardRuntimeState(),
) : SettingsRepository {
    private val settingsState = MutableStateFlow(settings)
    val runtime = MutableStateFlow(initialRuntime)

    override val settings: Flow<UserSettings> = settingsState
    override val sleepGuardRuntimeState: Flow<SleepGuardRuntimeState> = runtime

    override suspend fun updateSettings(transform: (UserSettings) -> UserSettings) {
        settingsState.value = transform(settingsState.value)
    }

    override suspend fun updateSleepGuardRuntimeState(transform: (SleepGuardRuntimeState) -> SleepGuardRuntimeState) {
        runtime.value = transform(runtime.value)
    }
}

private class FakeWatchedAppRepository(
    apps: List<WatchedApp>,
) : WatchedAppRepository {
    private val appsState = MutableStateFlow(apps)
    override val watchedApps: Flow<List<WatchedApp>> = appsState

    override suspend fun replaceAll(apps: List<WatchedApp>) {
        appsState.value = apps
    }

    override suspend fun setSelectedAppIds(selectedIds: Set<String>) {
        appsState.value = appsState.value.map { it.copy(isSelected = it.id in selectedIds) }
    }
}
