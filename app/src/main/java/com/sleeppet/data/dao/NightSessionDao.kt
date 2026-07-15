package com.sleeppet.data.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.sleeppet.data.entity.NightSessionEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface NightSessionDao {
    @Query("SELECT * FROM night_sessions ORDER BY startedAtEpochMillis DESC")
    fun observeAll(): Flow<List<NightSessionEntity>>

    @Query("SELECT * FROM night_sessions WHERE id = :id LIMIT 1")
    suspend fun findById(id: String): NightSessionEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(session: NightSessionEntity)
}
