package com.sleeppet.data.datastore

import androidx.datastore.preferences.core.PreferenceDataStoreFactory
import com.sleeppet.domain.model.PetType
import java.io.File
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class DataStoreSettingsRepositoryTest {
    @Test
    fun settingsPersistAcrossRepositoryRecreation() = runBlocking {
        val file = File.createTempFile("sleep-pet-settings", ".preferences_pb").apply { delete() }
        val firstScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
        val firstStore = PreferenceDataStoreFactory.create(scope = firstScope) { file }
        val firstRepository = DataStoreSettingsRepository(firstStore)

        firstRepository.updateSettings {
            it.copy(petType = PetType.JELLYFISH, reminderThresholdMinutes = 15, setupCompleted = true)
        }
        assertTrue(firstRepository.settings.first().setupCompleted)

        val firstJob = firstScope.coroutineContext[Job]
        firstScope.cancel()
        firstJob?.join()

        val secondScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
        try {
            val secondStore = PreferenceDataStoreFactory.create(scope = secondScope) { file }
            val restored = DataStoreSettingsRepository(secondStore).settings.first()
            assertEquals(PetType.JELLYFISH, restored.petType)
            assertEquals(15, restored.reminderThresholdMinutes)
            assertTrue(restored.setupCompleted)
        } finally {
            secondScope.cancel()
            file.delete()
        }
    }
}
