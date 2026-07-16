package com.sleeppet.demo.reminder

import com.sleeppet.demo.time.DemoAppClock
import com.sleeppet.domain.model.SleepGuardRuntimeState
import com.sleeppet.domain.model.UserSettings
import com.sleeppet.domain.repository.SettingsRepository
import com.sleeppet.domain.sleepguard.SleepGuardDecision
import com.sleeppet.domain.sleepguard.SleepGuardDecisionReason
import java.time.Clock
import java.time.Duration
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneOffset
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class SleepGuardReminderCoordinatorTest {
    private val instant = Instant.parse("2026-07-09T23:05:00Z")

    @Test
    fun automaticTriggerExpandsThenTimeoutMinimizes() {
        val fixture = fixture()

        fixture.coordinator.handleDecision(triggerDecision())
        assertTrue(fixture.presenter.presentationState.value is PetReminderPresentationState.Expanded)

        fixture.scheduler.fire()
        assertTrue(fixture.presenter.presentationState.value is PetReminderPresentationState.Minimized)
    }

    @Test
    fun tappingMinimizedPetExpandsWithoutChangingReminderCount() {
        val fixture = fixture(automaticReminderCount = 1)
        fixture.coordinator.handleDecision(triggerDecision())
        fixture.scheduler.fire()

        fixture.coordinator.onMinimizedPetTapped()

        assertTrue(fixture.presenter.presentationState.value is PetReminderPresentationState.Expanded)
        assertEquals(1, fixture.settingsRepository.runtime.value.automaticReminderCount)
    }

    @Test
    fun nonTriggerReevaluationKeepsMinimizedPetVisible() {
        val fixture = fixture()
        fixture.coordinator.handleDecision(triggerDecision())
        fixture.scheduler.fire()

        fixture.coordinator.handleDecision(
            SleepGuardDecision(
                shouldTrigger = false,
                reason = SleepGuardDecisionReason.BELOW_THRESHOLD,
                nightDate = LocalDate.parse("2026-07-09"),
                runtimeState = SleepGuardRuntimeState(
                    nightDate = LocalDate.parse("2026-07-09"),
                    automaticReminderCount = 1,
                ),
            ),
        )

        assertTrue(fixture.presenter.presentationState.value is PetReminderPresentationState.Minimized)
    }

    @Test
    fun snoozeKeepsQuietPetVisibleAndPersistsFiveMinutes() = runBlocking {
        val fixture = fixture()
        fixture.coordinator.handleDecision(triggerDecision())

        fixture.coordinator.snooze()

        assertTrue(fixture.presenter.presentationState.value is PetReminderPresentationState.Minimized)
        assertEquals(instant.plus(Duration.ofMinutes(5)), fixture.settingsRepository.runtime.value.snoozedUntil)
    }

    @Test
    fun disableTonightHidesAndPersistsCurrentNightDate() = runBlocking {
        val fixture = fixture()
        fixture.coordinator.handleDecision(triggerDecision())

        fixture.coordinator.disableTonight()

        assertEquals(PetReminderPresentationState.Hidden, fixture.presenter.presentationState.value)
        assertEquals(LocalDate.parse("2026-07-09"), fixture.settingsRepository.runtime.value.disabledNightDate)
    }

    @Test
    fun leavingWatchedSceneHidesReminder() = runBlocking {
        val fixture = fixture()
        fixture.coordinator.handleDecision(triggerDecision())

        fixture.coordinator.stopAndHide()

        assertEquals(PetReminderPresentationState.Hidden, fixture.presenter.presentationState.value)
    }

    private fun fixture(automaticReminderCount: Int = 0): Fixture {
        val settingsRepository = FakeReminderSettingsRepository(
            SleepGuardRuntimeState(
                nightDate = LocalDate.parse("2026-07-09"),
                automaticReminderCount = automaticReminderCount,
            ),
        )
        val presenter = InAppPetReminderPresenter()
        val scheduler = ManualReminderScheduler()
        val coordinator = SleepGuardReminderCoordinator(
            decisions = MutableStateFlow(null),
            settingsRepository = settingsRepository,
            appClock = DemoAppClock(Clock.fixed(instant, ZoneOffset.UTC)),
            presenter = presenter,
            autoMinimizeScheduler = scheduler,
        )
        return Fixture(coordinator, presenter, scheduler, settingsRepository)
    }

    private fun triggerDecision() = SleepGuardDecision(
        shouldTrigger = true,
        reason = SleepGuardDecisionReason.TRIGGER,
        nightDate = LocalDate.parse("2026-07-09"),
        runtimeState = SleepGuardRuntimeState(
            nightDate = LocalDate.parse("2026-07-09"),
            automaticReminderCount = 1,
        ),
    )
}

private data class Fixture(
    val coordinator: SleepGuardReminderCoordinator,
    val presenter: InAppPetReminderPresenter,
    val scheduler: ManualReminderScheduler,
    val settingsRepository: FakeReminderSettingsRepository,
)

private class ManualReminderScheduler : ReminderAutoMinimizeScheduler {
    private var action: (() -> Unit)? = null

    override fun schedule(onTimeout: () -> Unit) {
        action = onTimeout
    }

    override fun cancel() {
        action = null
    }

    fun fire() {
        val scheduled = action
        action = null
        scheduled?.invoke()
    }
}

private class FakeReminderSettingsRepository(
    initialRuntime: SleepGuardRuntimeState,
) : SettingsRepository {
    private val settingsState = MutableStateFlow(UserSettings(setupCompleted = true))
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
