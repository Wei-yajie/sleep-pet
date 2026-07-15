package com.sleeppet.data.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "night_sessions")
data class NightSessionEntity(
    @PrimaryKey val id: String,
    val nightDate: String,
    val startedAtEpochMillis: Long,
    val completedAtEpochMillis: Long?,
    val chatPath: String?,
    val status: String,
)
