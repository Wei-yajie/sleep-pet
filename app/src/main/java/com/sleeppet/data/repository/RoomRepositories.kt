package com.sleeppet.data.repository

import androidx.room.withTransaction
import com.sleeppet.data.dao.FlowerDayDao
import com.sleeppet.data.dao.NightSessionDao
import com.sleeppet.data.dao.PetRewardUnlockDao
import com.sleeppet.data.dao.WatchedAppDao
import com.sleeppet.data.db.SleepPetDatabase
import com.sleeppet.data.mapper.toDomain
import com.sleeppet.data.mapper.toEntity
import com.sleeppet.domain.model.FlowerDay
import com.sleeppet.domain.model.NightSession
import com.sleeppet.domain.model.PetRewardUnlock
import com.sleeppet.domain.model.WatchedApp
import com.sleeppet.domain.repository.FlowerRepository
import com.sleeppet.domain.repository.NightSessionRepository
import com.sleeppet.domain.repository.PetRewardRepository
import com.sleeppet.domain.repository.WatchedAppRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class RoomWatchedAppRepository(
    private val database: SleepPetDatabase,
    private val dao: WatchedAppDao = database.watchedAppDao(),
) : WatchedAppRepository {
    override val watchedApps: Flow<List<WatchedApp>> = dao.observeAll().map { apps -> apps.map { it.toDomain() } }

    override suspend fun replaceAll(apps: List<WatchedApp>) {
        database.withTransaction {
            dao.deleteAll()
            if (apps.isNotEmpty()) dao.insertAll(apps.map { it.toEntity() })
        }
    }

    override suspend fun setSelectedAppIds(selectedIds: Set<String>) {
        val updated = dao.getAll().map { it.toDomain().copy(isSelected = it.id in selectedIds) }
        if (updated.isNotEmpty()) dao.insertAll(updated.map { it.toEntity() })
    }
}

class RoomNightSessionRepository(
    private val dao: NightSessionDao,
) : NightSessionRepository {
    override val sessions: Flow<List<NightSession>> = dao.observeAll().map { items -> items.map { it.toDomain() } }

    override suspend fun upsert(session: NightSession) = dao.insert(session.toEntity())

    override suspend fun findById(id: String): NightSession? = dao.findById(id)?.toDomain()
}

class RoomFlowerRepository(
    private val dao: FlowerDayDao,
) : FlowerRepository {
    override val flowerDays: Flow<List<FlowerDay>> = dao.observeAll().map { items -> items.map { it.toDomain() } }

    override suspend fun createIfAbsent(flowerDay: FlowerDay): Boolean = dao.insertIgnore(flowerDay.toEntity()) != -1L
}

class RoomPetRewardRepository(
    private val dao: PetRewardUnlockDao,
) : PetRewardRepository {
    override val rewards: Flow<List<PetRewardUnlock>> = dao.observeAll().map { items -> items.map { it.toDomain() } }

    override suspend fun unlockIfAbsent(reward: PetRewardUnlock): Boolean = dao.insertIgnore(reward.toEntity()) != -1L
}
