package com.sleeppet.domain.setup

import com.sleeppet.domain.model.PetType
import com.sleeppet.domain.model.WatchedApp
import com.sleeppet.domain.platform.InstalledAppReader
import com.sleeppet.domain.repository.SettingsRepository
import com.sleeppet.domain.repository.WatchedAppRepository
import kotlinx.coroutines.flow.first

data class SleepGuardSetupDraft(
    val petType: PetType,
    val sleepStartMinute: Int,
    val sleepEndMinute: Int,
    val reminderThresholdMinutes: Int,
    val watchedApps: List<WatchedApp>,
)

enum class SleepGuardSetupError {
    EQUAL_SLEEP_TIMES,
    INVALID_REMINDER_THRESHOLD,
    NO_WATCHED_APPS_SELECTED,
}

sealed interface CompleteSleepGuardSetupResult {
    data object Success : CompleteSleepGuardSetupResult

    data class Invalid(
        val errors: Set<SleepGuardSetupError>,
    ) : CompleteSleepGuardSetupResult
}

object SleepGuardSetupValidator {
    private val allowedReminderThresholds = setOf(5, 10, 15)

    fun validate(draft: SleepGuardSetupDraft): Set<SleepGuardSetupError> = buildSet {
        if (draft.sleepStartMinute == draft.sleepEndMinute) {
            add(SleepGuardSetupError.EQUAL_SLEEP_TIMES)
        }
        if (draft.reminderThresholdMinutes !in allowedReminderThresholds) {
            add(SleepGuardSetupError.INVALID_REMINDER_THRESHOLD)
        }
        if (draft.watchedApps.none(WatchedApp::isSelected)) {
            add(SleepGuardSetupError.NO_WATCHED_APPS_SELECTED)
        }
    }
}

class PrepareSleepGuardSetup(
    private val settingsRepository: SettingsRepository,
    private val watchedAppRepository: WatchedAppRepository,
    private val installedAppReader: InstalledAppReader,
) {
    suspend operator fun invoke(): SleepGuardSetupDraft {
        val settings = settingsRepository.settings.first()
        val savedApps = watchedAppRepository.watchedApps.first()
        val savedAppsById = savedApps.associateBy(WatchedApp::id)
        val selectableApps = installedAppReader.loadSelectableApps().map { app ->
            app.copy(isSelected = savedAppsById[app.id]?.isSelected ?: false)
        }

        if (savedApps.isEmpty()) {
            watchedAppRepository.replaceAll(selectableApps)
        }

        return SleepGuardSetupDraft(
            petType = settings.petType,
            sleepStartMinute = settings.sleepStartMinute,
            sleepEndMinute = settings.sleepEndMinute,
            reminderThresholdMinutes = settings.reminderThresholdMinutes,
            watchedApps = selectableApps,
        )
    }
}

class CompleteSleepGuardSetup(
    private val settingsRepository: SettingsRepository,
    private val watchedAppRepository: WatchedAppRepository,
) {
    suspend operator fun invoke(draft: SleepGuardSetupDraft): CompleteSleepGuardSetupResult {
        val errors = SleepGuardSetupValidator.validate(draft)
        if (errors.isNotEmpty()) return CompleteSleepGuardSetupResult.Invalid(errors)

        watchedAppRepository.replaceAll(draft.watchedApps)
        settingsRepository.updateSettings { current ->
            current.copy(
                petType = draft.petType,
                sleepStartMinute = draft.sleepStartMinute,
                sleepEndMinute = draft.sleepEndMinute,
                reminderThresholdMinutes = draft.reminderThresholdMinutes,
                setupCompleted = true,
            )
        }
        return CompleteSleepGuardSetupResult.Success
    }
}
