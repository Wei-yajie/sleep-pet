package com.sleeppet.data.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "pet_reward_unlocks")
data class PetRewardUnlockEntity(
    @PrimaryKey val rewardType: String,
    val requiredFlowerCount: Int,
    val unlockedAtEpochMillis: Long?,
)
