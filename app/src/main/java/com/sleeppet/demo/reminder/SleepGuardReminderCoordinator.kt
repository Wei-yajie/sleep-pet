package com.sleeppet.demo.reminder

import com.sleeppet.domain.platform.AppClock
import com.sleeppet.domain.platform.MinimizedPetModel
import com.sleeppet.domain.platform.PetReminderModel
import com.sleeppet.domain.platform.PetReminderPresenter
import com.sleeppet.domain.repository.SettingsRepository
import com.sleeppet.domain.sleepguard.SleepGuardDecision
import java.time.Duration
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancelAndJoin
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.collect
import kotlinx.coroutines.launch

interface ReminderAutoMinimizeScheduler {
    fun schedule(onTimeout: () -> Unit)
    fun cancel()
}

class CoroutineReminderAutoMinimizeScheduler(
    private val scope: CoroutineScope,
    private val delayMillis: Long = 5_000L,
) : ReminderAutoMinimizeScheduler {
    private var job: Job? = null

    override fun schedule(onTimeout: () -> Unit) {
        job?.cancel()
        job = scope.launch {
            delay(delayMillis)
            onTimeout()
        }
    }

    override fun cancel() {
        job?.cancel()
        job = null
    }
}

class SleepGuardReminderCoordinator(
    private val decisions: Flow<SleepGuardDecision?>,
    private val settingsRepository: SettingsRepository,
    private val appClock: AppClock,
    private val presenter: PetReminderPresenter,
    private val scope: CoroutineScope = CoroutineScope(SupervisorJob() + Dispatchers.Default),
    private val autoMinimizeScheduler: ReminderAutoMinimizeScheduler =
        CoroutineReminderAutoMinimizeScheduler(scope),
) {
    private var decisionJob: Job? = null

    fun start() {
        if (decisionJob?.isActive == true) return
        decisionJob = scope.launch {
            decisions.collect(::handleDecision)
        }
    }

    fun handleDecision(decision: SleepGuardDecision?) {
        if (decision?.shouldTrigger == true) showExpanded()
    }

    suspend fun stopAndHide() {
        val activeJob = decisionJob
        decisionJob = null
        activeJob?.cancelAndJoin()
        autoMinimizeScheduler.cancel()
        presenter.hide()
    }

    fun onMinimizedPetTapped() {
        showExpanded()
    }

    fun dismissForChatHandoff() {
        autoMinimizeScheduler.cancel()
        presenter.hide()
    }

    suspend fun snooze() {
        autoMinimizeScheduler.cancel()
        val snoozedUntil = appClock.now().plus(SNOOZE_DURATION)
        settingsRepository.updateSleepGuardRuntimeState {
            it.copy(snoozedUntil = snoozedUntil)
        }
        presenter.showMinimized(
            MinimizedPetModel(accessibilityLabel = "安静等你的宠物"),
        )
    }

    suspend fun disableTonight() {
        autoMinimizeScheduler.cancel()
        presenter.hide()
        settingsRepository.updateSleepGuardRuntimeState { state ->
            state.copy(disabledNightDate = state.nightDate)
        }
    }

    private fun showExpanded() {
        presenter.showExpanded(
            PetReminderModel(
                title = "已经很晚啦。",
                message = "要不要和我聊两句就睡？",
            ),
        )
        autoMinimizeScheduler.schedule {
            presenter.showMinimized(
                MinimizedPetModel(accessibilityLabel = "安静等你的宠物"),
            )
        }
    }

    private companion object {
        val SNOOZE_DURATION: Duration = Duration.ofMinutes(5)
    }
}
