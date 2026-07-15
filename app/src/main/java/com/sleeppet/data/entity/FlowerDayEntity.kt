package com.sleeppet.data.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "flower_days")
data class FlowerDayEntity(
    @PrimaryKey val date: String,
    val sessionId: String,
)
