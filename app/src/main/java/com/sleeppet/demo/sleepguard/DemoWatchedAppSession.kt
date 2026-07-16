package com.sleeppet.demo.sleepguard

import com.sleeppet.demo.apps.DemoForegroundAppReader
import com.sleeppet.demo.time.DemoAppClock
import com.sleeppet.demo.reminder.SleepGuardReminderCoordinator
import com.sleeppet.domain.model.SleepGuardRuntimeState
import com.sleeppet.domain.repository.SettingsRepository
import kotlinx.coroutines.flow.first

class DemoWatchedAppSession(
    private val settingsRepository: SettingsRepository,
    private val clock: DemoAppClock,
    private val foregroundAppReader: DemoForegroundAppReader,
    private val monitor: DemoSleepGuardMonitor,
    private val reminderCoordinator: SleepGuardReminderCoordinator,
) {
    suspend fun enter(appId: String) {
        val settings = settingsRepository.settings.first()
        settingsRepository.updateSleepGuardRuntimeState { it.prepareForDemoEntry() }
        clock.beginAcceleratedSession(settings.sleepStartMinute)
        foregroundAppReader.setForegroundAppId(appId)
        reminderCoordinator.start()
        monitor.start()
    }

    suspend fun leave() {
        foregroundAppReader.setForegroundAppId(null)
        reminderCoordinator.stopAndHide()
        monitor.stopAndResetUsage()
        clock.resetSession()
    }
}

internal fun SleepGuardRuntimeState.prepareForDemoEntry(): SleepGuardRuntimeState =
    if (nightDate == null) {
        SleepGuardRuntimeState()
    } else {
        copy(watchedUsageStartedAt = null)
    }
