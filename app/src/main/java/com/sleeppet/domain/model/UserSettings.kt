package com.sleeppet.domain.model

data class UserSettings(
    val petType: PetType = PetType.CAT,
    val sleepStartMinute: Int = 23 * 60,
    val sleepEndMinute: Int = 7 * 60,
    val reminderThresholdMinutes: Int = 10,
    val setupCompleted: Boolean = false,
)
