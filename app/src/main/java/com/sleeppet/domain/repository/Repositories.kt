package com.sleeppet.domain.repository

import com.sleeppet.domain.model.FlowerDay
import com.sleeppet.domain.model.NightSession
import com.sleeppet.domain.model.PetRewardUnlock
import com.sleeppet.domain.model.SleepGuardRuntimeState
import com.sleeppet.domain.model.UserSettings
import com.sleeppet.domain.model.WatchedApp
import kotlinx.coroutines.flow.Flow

interface SettingsRepository {
    val settings: Flow<UserSettings>
    val sleepGuardRuntimeState: Flow<SleepGuardRuntimeState>

    suspend fun updateSettings(transform: (UserSettings) -> UserSettings)
    suspend fun updateSleepGuardRuntimeState(transform: (SleepGuardRuntimeState) -> SleepGuardRuntimeState)
}

interface WatchedAppRepository {
    val watchedApps: Flow<List<WatchedApp>>

    suspend fun replaceAll(apps: List<WatchedApp>)
    suspend fun setSelectedAppIds(selectedIds: Set<String>)
}

interface NightSessionRepository {
    val sessions: Flow<List<NightSession>>

    suspend fun upsert(session: NightSession)
    suspend fun findById(id: String): NightSession?
}

interface FlowerRepository {
    val flowerDays: Flow<List<FlowerDay>>

    suspend fun createIfAbsent(flowerDay: FlowerDay): Boolean
}

interface PetRewardRepository {
    val rewards: Flow<List<PetRewardUnlock>>

    suspend fun unlockIfAbsent(reward: PetRewardUnlock): Boolean
}
