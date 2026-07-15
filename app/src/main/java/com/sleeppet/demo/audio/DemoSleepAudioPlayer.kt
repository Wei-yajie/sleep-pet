package com.sleeppet.demo.audio

import com.sleeppet.domain.model.SleepSound
import com.sleeppet.domain.platform.SleepAudioPlayer
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow

class DemoSleepAudioPlayer : SleepAudioPlayer {
    private val playingSoundState = MutableStateFlow<SleepSound?>(null)

    val playingSound = playingSoundState.asStateFlow()

    override suspend fun play(sound: SleepSound) {
        playingSoundState.value = sound.takeUnless { it == SleepSound.SILENT }
    }

    override suspend fun stop() {
        playingSoundState.value = null
    }
}
