package com.sleeppet.data.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.sleeppet.data.entity.FlowerDayEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface FlowerDayDao {
    @Query("SELECT * FROM flower_days ORDER BY date DESC")
    fun observeAll(): Flow<List<FlowerDayEntity>>

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertIgnore(flowerDay: FlowerDayEntity): Long
}
