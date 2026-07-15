package com.sleeppet.data.mapper

import com.sleeppet.domain.model.ChatPath
import com.sleeppet.domain.model.FlowerDay
import com.sleeppet.domain.model.NightSession
import com.sleeppet.domain.model.NightSessionStatus
import com.sleeppet.domain.model.PetRewardType
import com.sleeppet.domain.model.PetRewardUnlock
import com.sleeppet.domain.model.WatchedApp
import java.time.Instant
import java.time.LocalDate
import org.junit.Assert.assertEquals
import org.junit.Test

class RoomMappersTest {
    @Test
    fun domainModelsRoundTripThroughEntities() {
        val watchedApp = WatchedApp("video", "视频", "video", true)
        val session = NightSession(
            id = "night-1",
            nightDate = LocalDate.of(2026, 7, 15),
            startedAt = Instant.parse("2026-07-15T15:00:00Z"),
            completedAt = Instant.parse("2026-07-15T15:20:00Z"),
            chatPath = ChatPath.CANNOT_STOP,
            status = NightSessionStatus.COMPLETED,
        )
        val flower = FlowerDay(LocalDate.of(2026, 7, 15), "night-1")
        val reward = PetRewardUnlock(
            PetRewardType.FLOWER_SLEEPING_POSE,
            7,
            Instant.parse("2026-07-15T23:00:00Z"),
        )

        assertEquals(watchedApp, watchedApp.toEntity().toDomain())
        assertEquals(session, session.toEntity().toDomain())
        assertEquals(flower, flower.toEntity().toDomain())
        assertEquals(reward, reward.toEntity().toDomain())
    }
}
