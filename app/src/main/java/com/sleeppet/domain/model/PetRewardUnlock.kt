package com.sleeppet.domain.model

import java.time.Instant

enum class PetRewardType {
    SLEEP_HAT,
    PILLOW_WAITING_POSE,
    BLANKET_WAITING_POSE,
    CURLED_SLEEPING_POSE,
    FLOWER_SLEEPING_POSE,
    NIGHT_LIGHT,
}

data class PetRewardUnlock(
    val rewardType: PetRewardType,
    val requiredFlowerCount: Int,
    val unlockedAt: Instant?,
)
