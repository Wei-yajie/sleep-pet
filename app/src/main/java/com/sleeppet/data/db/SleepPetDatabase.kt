package com.sleeppet.data.db

import androidx.room.Database
import androidx.room.RoomDatabase
import com.sleeppet.data.dao.FlowerDayDao
import com.sleeppet.data.dao.NightSessionDao
import com.sleeppet.data.dao.PetRewardUnlockDao
import com.sleeppet.data.dao.WatchedAppDao
import com.sleeppet.data.entity.FlowerDayEntity
import com.sleeppet.data.entity.NightSessionEntity
import com.sleeppet.data.entity.PetRewardUnlockEntity
import com.sleeppet.data.entity.WatchedAppEntity

@Database(
    entities = [
        WatchedAppEntity::class,
        NightSessionEntity::class,
        FlowerDayEntity::class,
        PetRewardUnlockEntity::class,
    ],
    version = 1,
    exportSchema = false,
)
abstract class SleepPetDatabase : RoomDatabase() {
    abstract fun watchedAppDao(): WatchedAppDao
    abstract fun nightSessionDao(): NightSessionDao
    abstract fun flowerDayDao(): FlowerDayDao
    abstract fun petRewardUnlockDao(): PetRewardUnlockDao
}
