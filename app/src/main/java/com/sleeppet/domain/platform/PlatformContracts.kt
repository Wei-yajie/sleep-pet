package com.sleeppet.domain.platform

import com.sleeppet.domain.model.SelectableApp
import com.sleeppet.domain.model.SleepSound
import java.time.Instant
import java.time.ZoneId

interface AppClock {
    fun now(): Instant
    fun zoneId(): ZoneId
}

interface ForegroundAppReader {
    suspend fun currentForegroundAppId(): String?
}

interface InstalledAppReader {
    suspend fun loadSelectableApps(): List<SelectableApp>
}

data class PetReminderModel(
    val title: String,
    val message: String,
)

data class MinimizedPetModel(
    val accessibilityLabel: String,
)

interface PetReminderPresenter {
    fun showExpanded(model: PetReminderModel)
    fun showMinimized(model: MinimizedPetModel)
    fun hide()
}

interface SleepAudioPlayer {
    suspend fun play(sound: SleepSound)
    suspend fun stop()
}
