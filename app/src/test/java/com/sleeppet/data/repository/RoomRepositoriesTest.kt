package com.sleeppet.data.repository

import com.sleeppet.data.dao.FlowerDayDao
import com.sleeppet.data.dao.PetRewardUnlockDao
import com.sleeppet.data.entity.FlowerDayEntity
import com.sleeppet.data.entity.PetRewardUnlockEntity
import com.sleeppet.domain.model.FlowerDay
import com.sleeppet.domain.model.PetRewardType
import com.sleeppet.domain.model.PetRewardUnlock
import java.time.Instant
import java.time.LocalDate
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class RoomRepositoriesTest {
    @Test
    fun flowerAndRewardWritesAreIdempotent() = runBlocking {
        val flowerRepository = RoomFlowerRepository(FakeFlowerDayDao())
        val flower = FlowerDay(LocalDate.of(2026, 7, 15), "session-1")
        assertTrue(flowerRepository.createIfAbsent(flower))
        assertFalse(flowerRepository.createIfAbsent(flower.copy(sessionId = "session-2")))

        val rewardRepository = RoomPetRewardRepository(FakePetRewardUnlockDao())
        val reward = PetRewardUnlock(
            PetRewardType.PILLOW_WAITING_POSE,
            5,
            Instant.parse("2026-07-15T23:00:00Z"),
        )
        assertTrue(rewardRepository.unlockIfAbsent(reward))
        assertFalse(rewardRepository.unlockIfAbsent(reward.copy(requiredFlowerCount = 6)))
    }
}

private class FakeFlowerDayDao : FlowerDayDao {
    private val state = MutableStateFlow<List<FlowerDayEntity>>(emptyList())

    override fun observeAll(): Flow<List<FlowerDayEntity>> = state

    override suspend fun insertIgnore(flowerDay: FlowerDayEntity): Long {
        if (state.value.any { it.date == flowerDay.date }) return -1L
        state.value = state.value + flowerDay
        return state.value.size.toLong()
    }
}

private class FakePetRewardUnlockDao : PetRewardUnlockDao {
    private val state = MutableStateFlow<List<PetRewardUnlockEntity>>(emptyList())

    override fun observeAll(): Flow<List<PetRewardUnlockEntity>> = state

    override suspend fun insertIgnore(reward: PetRewardUnlockEntity): Long {
        if (state.value.any { it.rewardType == reward.rewardType }) return -1L
        state.value = state.value + reward
        return state.value.size.toLong()
    }
}
