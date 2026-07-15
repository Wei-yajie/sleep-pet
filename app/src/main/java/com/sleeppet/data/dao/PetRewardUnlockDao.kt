package com.sleeppet.data.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.sleeppet.data.entity.PetRewardUnlockEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface PetRewardUnlockDao {
    @Query("SELECT * FROM pet_reward_unlocks ORDER BY requiredFlowerCount")
    fun observeAll(): Flow<List<PetRewardUnlockEntity>>

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertIgnore(reward: PetRewardUnlockEntity): Long
}
