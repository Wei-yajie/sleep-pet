package com.sleeppet.domain.model

import java.time.Instant
import java.time.LocalDate

enum class ChatPath {
    ANXIOUS,
    AVOIDING_TOMORROW,
    TIRED,
    HAPPY,
    CANNOT_STOP,
}

enum class NightSessionStatus {
    IN_PROGRESS,
    COMPLETED,
    ABANDONED,
}

data class NightSession(
    val id: String,
    val nightDate: LocalDate,
    val startedAt: Instant,
    val completedAt: Instant?,
    val chatPath: ChatPath?,
    val status: NightSessionStatus,
)
