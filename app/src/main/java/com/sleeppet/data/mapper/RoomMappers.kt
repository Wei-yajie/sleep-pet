package com.sleeppet.data.mapper

import com.sleeppet.data.entity.FlowerDayEntity
import com.sleeppet.data.entity.NightSessionEntity
import com.sleeppet.data.entity.PetRewardUnlockEntity
import com.sleeppet.data.entity.WatchedAppEntity
import com.sleeppet.domain.model.ChatPath
import com.sleeppet.domain.model.FlowerDay
import com.sleeppet.domain.model.NightSession
import com.sleeppet.domain.model.NightSessionStatus
import com.sleeppet.domain.model.PetRewardType
import com.sleeppet.domain.model.PetRewardUnlock
import com.sleeppet.domain.model.WatchedApp
import java.time.Instant
import java.time.LocalDate

fun WatchedAppEntity.toDomain() = WatchedApp(id, displayName, iconKey, isSelected)

fun WatchedApp.toEntity() = WatchedAppEntity(id, displayName, iconKey, isSelected)

fun NightSessionEntity.toDomain() = NightSession(
    id = id,
    nightDate = LocalDate.parse(nightDate),
    startedAt = Instant.ofEpochMilli(startedAtEpochMillis),
    completedAt = completedAtEpochMillis?.let(Instant::ofEpochMilli),
    chatPath = chatPath?.let { value -> runCatching { ChatPath.valueOf(value) }.getOrNull() },
    status = runCatching { NightSessionStatus.valueOf(status) }
        .getOrDefault(NightSessionStatus.IN_PROGRESS),
)

fun NightSession.toEntity() = NightSessionEntity(
    id = id,
    nightDate = nightDate.toString(),
    startedAtEpochMillis = startedAt.toEpochMilli(),
    completedAtEpochMillis = completedAt?.toEpochMilli(),
    chatPath = chatPath?.name,
    status = status.name,
)

fun FlowerDayEntity.toDomain() = FlowerDay(LocalDate.parse(date), sessionId)

fun FlowerDay.toEntity() = FlowerDayEntity(date.toString(), sessionId)

fun PetRewardUnlockEntity.toDomain() = PetRewardUnlock(
    rewardType = runCatching { PetRewardType.valueOf(rewardType) }
        .getOrDefault(PetRewardType.NIGHT_LIGHT),
    requiredFlowerCount = requiredFlowerCount,
    unlockedAt = unlockedAtEpochMillis?.let(Instant::ofEpochMilli),
)

fun PetRewardUnlock.toEntity() = PetRewardUnlockEntity(
    rewardType = rewardType.name,
    requiredFlowerCount = requiredFlowerCount,
    unlockedAtEpochMillis = unlockedAt?.toEpochMilli(),
)
