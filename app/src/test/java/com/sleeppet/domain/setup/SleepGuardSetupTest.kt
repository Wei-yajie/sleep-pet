package com.sleeppet.domain.setup

import com.sleeppet.domain.model.PetType
import com.sleeppet.domain.model.SleepGuardRuntimeState
import com.sleeppet.domain.model.UserSettings
import com.sleeppet.domain.model.WatchedApp
import com.sleeppet.domain.platform.InstalledAppReader
import com.sleeppet.domain.repository.SettingsRepository
import com.sleeppet.domain.repository.WatchedAppRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class SleepGuardSetupTest {
    @Test
    fun prepareSeedsDemoAppsAndKeepsThemUnselected() = runBlocking {
        val settingsRepository = FakeSettingsRepository()
        val watchedAppRepository = FakeWatchedAppRepository()
        val useCase = PrepareSleepGuardSetup(
            settingsRepository = settingsRepository,
            watchedAppRepository = watchedAppRepository,
            installedAppReader = FakeInstalledAppReader(demoApps),
        )

        val draft = useCase()

        assertEquals(demoApps, draft.watchedApps)
        assertEquals(demoApps, watchedAppRepository.state.value)
        assertTrue(draft.watchedApps.none(WatchedApp::isSelected))
    }

    @Test
    fun prepareRestoresPersistedSettingsAndAppSelection() = runBlocking {
        val settings = UserSettings(
            petType = PetType.JELLYFISH,
            sleepStartMinute = 22 * 60 + 30,
            sleepEndMinute = 6 * 60 + 45,
            reminderThresholdMinutes = 15,
            setupCompleted = true,
        )
        val settingsRepository = FakeSettingsRepository(settings)
        val watchedAppRepository = FakeWatchedAppRepository(
            demoApps.map { app -> app.copy(isSelected = app.id == "youtube") },
        )

        val draft = PrepareSleepGuardSetup(
            settingsRepository,
            watchedAppRepository,
            FakeInstalledAppReader(demoApps),
        )()

        assertEquals(PetType.JELLYFISH, draft.petType)
        assertEquals(22 * 60 + 30, draft.sleepStartMinute)
        assertEquals(6 * 60 + 45, draft.sleepEndMinute)
        assertEquals(15, draft.reminderThresholdMinutes)
        assertEquals(setOf("youtube"), draft.watchedApps.filter(WatchedApp::isSelected).mapTo(mutableSetOf(), WatchedApp::id))
    }

    @Test
    fun completeRejectsEqualTimesAndEmptySelectionWithoutWriting() = runBlocking {
        val settingsRepository = FakeSettingsRepository()
        val watchedAppRepository = FakeWatchedAppRepository(demoApps)
        val result = CompleteSleepGuardSetup(settingsRepository, watchedAppRepository)(
            draft(
                startMinute = 23 * 60,
                endMinute = 23 * 60,
                selectedIds = emptySet(),
            ),
        )

        assertEquals(
            setOf(
                SleepGuardSetupError.EQUAL_SLEEP_TIMES,
                SleepGuardSetupError.NO_WATCHED_APPS_SELECTED,
            ),
            (result as CompleteSleepGuardSetupResult.Invalid).errors,
        )
        assertEquals(0, settingsRepository.updateCount)
        assertEquals(0, watchedAppRepository.replaceCount)
    }

    @Test
    fun completePersistsCrossMidnightWindowThresholdPetAndApps() = runBlocking {
        val settingsRepository = FakeSettingsRepository()
        val watchedAppRepository = FakeWatchedAppRepository(demoApps)
        val result = CompleteSleepGuardSetup(settingsRepository, watchedAppRepository)(
            draft(
                petType = PetType.DOG,
                startMinute = 23 * 60,
                endMinute = 7 * 60,
                thresholdMinutes = 5,
                selectedIds = setOf("douyin", "bilibili"),
            ),
        )

        assertTrue(result is CompleteSleepGuardSetupResult.Success)
        assertEquals(PetType.DOG, settingsRepository.state.value.petType)
        assertEquals(23 * 60, settingsRepository.state.value.sleepStartMinute)
        assertEquals(7 * 60, settingsRepository.state.value.sleepEndMinute)
        assertEquals(5, settingsRepository.state.value.reminderThresholdMinutes)
        assertTrue(settingsRepository.state.value.setupCompleted)
        assertEquals(
            setOf("douyin", "bilibili"),
            watchedAppRepository.state.value.filter(WatchedApp::isSelected).mapTo(mutableSetOf(), WatchedApp::id),
        )
    }

    @Test
    fun validatorRejectsUnsupportedThreshold() {
        val errors = SleepGuardSetupValidator.validate(
            draft(thresholdMinutes = 20, selectedIds = setOf("douyin")),
        )

        assertTrue(SleepGuardSetupError.INVALID_REMINDER_THRESHOLD in errors)
        assertFalse(SleepGuardSetupError.NO_WATCHED_APPS_SELECTED in errors)
    }

    private fun draft(
        petType: PetType = PetType.CAT,
        startMinute: Int = 23 * 60,
        endMinute: Int = 7 * 60,
        thresholdMinutes: Int = 10,
        selectedIds: Set<String> = setOf("douyin"),
    ) = SleepGuardSetupDraft(
        petType = petType,
        sleepStartMinute = startMinute,
        sleepEndMinute = endMinute,
        reminderThresholdMinutes = thresholdMinutes,
        watchedApps = demoApps.map { app -> app.copy(isSelected = app.id in selectedIds) },
    )

    private companion object {
        val demoApps = listOf(
            WatchedApp("douyin", "抖音", "video", false),
            WatchedApp("bilibili", "哔哩哔哩", "video", false),
            WatchedApp("youtube", "YouTube", "video", false),
        )
    }
}

private class FakeInstalledAppReader(
    private val apps: List<WatchedApp>,
) : InstalledAppReader {
    override suspend fun loadSelectableApps(): List<WatchedApp> = apps
}

private class FakeSettingsRepository(
    initial: UserSettings = UserSettings(),
) : SettingsRepository {
    val state = MutableStateFlow(initial)
    var updateCount = 0

    override val settings: Flow<UserSettings> = state
    override val sleepGuardRuntimeState: Flow<SleepGuardRuntimeState> = MutableStateFlow(SleepGuardRuntimeState())

    override suspend fun updateSettings(transform: (UserSettings) -> UserSettings) {
        updateCount += 1
        state.value = transform(state.value)
    }

    override suspend fun updateSleepGuardRuntimeState(
        transform: (SleepGuardRuntimeState) -> SleepGuardRuntimeState,
    ) = Unit
}

private class FakeWatchedAppRepository(
    initial: List<WatchedApp> = emptyList(),
) : WatchedAppRepository {
    val state = MutableStateFlow(initial)
    var replaceCount = 0

    override val watchedApps: Flow<List<WatchedApp>> = state

    override suspend fun replaceAll(apps: List<WatchedApp>) {
        replaceCount += 1
        state.value = apps
    }

    override suspend fun setSelectedAppIds(selectedIds: Set<String>) {
        state.value = state.value.map { app -> app.copy(isSelected = app.id in selectedIds) }
    }
}
