package com.sleeppet.data.datastore

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.PreferenceDataStoreFactory
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.preferencesDataStoreFile
import com.sleeppet.domain.model.SleepGuardRuntimeState
import com.sleeppet.domain.model.UserSettings
import com.sleeppet.domain.repository.SettingsRepository
import java.io.IOException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map

class DataStoreSettingsRepository(
    private val dataStore: DataStore<Preferences>,
) : SettingsRepository {
    constructor(context: Context) : this(
        PreferenceDataStoreFactory.create {
            context.applicationContext.preferencesDataStoreFile("sleep_pet")
        },
    )

    private val preferences: Flow<Preferences> = dataStore.data
        .catch { error ->
            if (error is IOException) emit(androidx.datastore.preferences.core.emptyPreferences()) else throw error
        }

    override val settings: Flow<UserSettings> = preferences.map { it.toUserSettings() }

    override val sleepGuardRuntimeState: Flow<SleepGuardRuntimeState> = preferences.map { it.toRuntimeState() }

    override suspend fun updateSettings(transform: (UserSettings) -> UserSettings) {
        dataStore.edit { preferences ->
            preferences.putSettings(transform(preferences.toUserSettings()))
        }
    }

    override suspend fun updateSleepGuardRuntimeState(
        transform: (SleepGuardRuntimeState) -> SleepGuardRuntimeState,
    ) {
        dataStore.edit { preferences ->
            preferences.putRuntimeState(transform(preferences.toRuntimeState()))
        }
    }
}
