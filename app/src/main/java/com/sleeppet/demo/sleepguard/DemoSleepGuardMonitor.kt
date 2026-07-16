package com.sleeppet.demo.sleepguard

import com.sleeppet.domain.platform.AppClock
import com.sleeppet.domain.platform.ForegroundAppReader
import com.sleeppet.domain.repository.SettingsRepository
import com.sleeppet.domain.repository.WatchedAppRepository
import com.sleeppet.domain.sleepguard.SleepGuardDecision
import com.sleeppet.domain.sleepguard.SleepGuardEngine
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancelAndJoin
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

class DemoSleepGuardMonitor(
    private val settingsRepository: SettingsRepository,
    private val watchedAppRepository: WatchedAppRepository,
    private val appClock: AppClock,
    private val foregroundAppReader: ForegroundAppReader,
    private val engine: SleepGuardEngine = SleepGuardEngine(),
    private val shouldEvaluate: () -> Boolean = { true },
    private val scope: CoroutineScope = CoroutineScope(SupervisorJob() + Dispatchers.Default),
) {
    private val decisionState = MutableStateFlow<SleepGuardDecision?>(null)
    private var job: Job? = null

    val decision: StateFlow<SleepGuardDecision?> = decisionState

    fun start() {
        if (job?.isActive == true) return
        job = scope.launch {
            while (true) {
                if (shouldEvaluate()) evaluateOnce()
                delay(POLL_INTERVAL_MILLIS)
            }
        }
    }

    suspend fun stopAndResetUsage() {
        val activeJob = job
        job = null
        activeJob?.cancelAndJoin()
        decisionState.value = null
        settingsRepository.updateSleepGuardRuntimeState {
            it.copy(watchedUsageStartedAt = null)
        }
    }

    suspend fun evaluateOnce(): SleepGuardDecision {
        val settings = settingsRepository.settings.first()
        val watchedIds = watchedAppRepository.watchedApps.first()
            .filter { it.isSelected }
            .mapTo(mutableSetOf()) { it.id }
        val runtime = settingsRepository.sleepGuardRuntimeState.first()
        val result = engine.evaluate(
            now = appClock.now(),
            zoneId = appClock.zoneId(),
            settings = settings,
            watchedAppIds = watchedIds,
            foregroundAppId = foregroundAppReader.currentForegroundAppId(),
            runtimeState = runtime,
        )
        if (result.runtimeState != runtime) {
            settingsRepository.updateSleepGuardRuntimeState { result.runtimeState }
        }
        decisionState.value = result
        return result
    }

    private companion object {
        const val POLL_INTERVAL_MILLIS = 1_000L
    }
}
