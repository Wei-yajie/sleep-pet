package com.sleeppet.app

import android.content.Context
import androidx.room.Room
import com.sleeppet.data.datastore.DataStoreSettingsRepository
import com.sleeppet.data.db.SleepPetDatabase
import com.sleeppet.data.repository.RoomFlowerRepository
import com.sleeppet.data.repository.RoomNightSessionRepository
import com.sleeppet.data.repository.RoomPetRewardRepository
import com.sleeppet.data.repository.RoomWatchedAppRepository
import com.sleeppet.demo.apps.DemoForegroundAppReader
import com.sleeppet.demo.apps.DemoInstalledAppReader
import com.sleeppet.demo.audio.DemoSleepAudioPlayer
import com.sleeppet.demo.reminder.InAppPetReminderPresenter
import com.sleeppet.demo.time.DemoAppClock
import com.sleeppet.domain.platform.AppClock
import com.sleeppet.domain.platform.ForegroundAppReader
import com.sleeppet.domain.platform.InstalledAppReader
import com.sleeppet.domain.platform.PetReminderPresenter
import com.sleeppet.domain.platform.SleepAudioPlayer
import com.sleeppet.domain.repository.FlowerRepository
import com.sleeppet.domain.repository.NightSessionRepository
import com.sleeppet.domain.repository.PetRewardRepository
import com.sleeppet.domain.repository.SettingsRepository
import com.sleeppet.domain.repository.WatchedAppRepository
import com.sleeppet.domain.setup.CompleteSleepGuardSetup
import com.sleeppet.domain.setup.PrepareSleepGuardSetup

class AppContainer(
    context: Context,
    val mode: AppExperienceMode = AppExperienceMode.DEMO,
) {
    private val applicationContext = context.applicationContext

    val database: SleepPetDatabase = Room.databaseBuilder(
        applicationContext,
        SleepPetDatabase::class.java,
        "sleep_pet.db",
    ).build()

    val settingsRepository: SettingsRepository = DataStoreSettingsRepository(applicationContext)
    val watchedAppRepository: WatchedAppRepository = RoomWatchedAppRepository(database)
    val nightSessionRepository: NightSessionRepository = RoomNightSessionRepository(database.nightSessionDao())
    val flowerRepository: FlowerRepository = RoomFlowerRepository(database.flowerDayDao())
    val petRewardRepository: PetRewardRepository = RoomPetRewardRepository(database.petRewardUnlockDao())

    private val demoForegroundAppReader = DemoForegroundAppReader()
    private val demoReminderPresenter = InAppPetReminderPresenter()

    // Mode selection stays here so UI and domain code never branch on DEMO/PRODUCTION.
    val appClock: AppClock = selectPlatform(DemoAppClock())
    val foregroundAppReader: ForegroundAppReader = selectPlatform(demoForegroundAppReader)
    val installedAppReader: InstalledAppReader = selectPlatform(DemoInstalledAppReader())
    val reminderPresenter: PetReminderPresenter = selectPlatform(demoReminderPresenter)
    val sleepAudioPlayer: SleepAudioPlayer = selectPlatform(DemoSleepAudioPlayer())

    val prepareSleepGuardSetup = PrepareSleepGuardSetup(
        settingsRepository = settingsRepository,
        watchedAppRepository = watchedAppRepository,
        installedAppReader = installedAppReader,
    )
    val completeSleepGuardSetup = CompleteSleepGuardSetup(
        settingsRepository = settingsRepository,
        watchedAppRepository = watchedAppRepository,
    )

    val demoForegroundAppController: DemoForegroundAppReader
        get() = demoForegroundAppReader

    val demoReminderController: InAppPetReminderPresenter
        get() = demoReminderPresenter

    private fun <T> selectPlatform(demoImplementation: T): T = when (mode) {
        AppExperienceMode.DEMO -> demoImplementation
        AppExperienceMode.PRODUCTION -> error(
            "Production platform adapters are introduced after the submission demo.",
        )
    }
}
