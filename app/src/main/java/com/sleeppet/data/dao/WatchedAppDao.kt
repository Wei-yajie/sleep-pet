package com.sleeppet.data.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.sleeppet.data.entity.WatchedAppEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface WatchedAppDao {
    @Query("SELECT * FROM watched_apps ORDER BY displayName COLLATE NOCASE")
    fun observeAll(): Flow<List<WatchedAppEntity>>

    @Query("SELECT * FROM watched_apps ORDER BY displayName COLLATE NOCASE")
    suspend fun getAll(): List<WatchedAppEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(apps: List<WatchedAppEntity>)

    @Query("DELETE FROM watched_apps")
    suspend fun deleteAll()
}
