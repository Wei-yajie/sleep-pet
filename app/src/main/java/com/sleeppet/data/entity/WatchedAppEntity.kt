package com.sleeppet.data.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "watched_apps")
data class WatchedAppEntity(
    @PrimaryKey val id: String,
    val displayName: String,
    val iconKey: String,
    val isSelected: Boolean,
)
