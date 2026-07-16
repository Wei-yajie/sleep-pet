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
import com.sleeppet.demo.reminder.PetReminderPresentationState
import com.sleeppet.demo.reminder.SleepGuardReminderCoordinator
import com.sleeppet.demo.sleepguard.DemoSleepGuardMonitor
import com.sleeppet.demo.sleepguard.DemoWatchedAppSession
import com.sleeppet.demo.time.DemoAppClock
import com.sleeppet.domain.chat.BedtimeChatEngine
import com.sleeppet.domain.chat.NightSessionLifecycle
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
import com.sleeppet.platform.apps.AndroidInstalledAppReader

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
    private val androidInstalledAppReader = AndroidInstalledAppReader(applicationContext)

    // Mode selection stays here so UI and domain code never branch on DEMO/PRODUCTION.
    private val demoAppClock = DemoAppClock()
    val appClock: AppClock = selectPlatform(demoAppClock)
    val foregroundAppReader: ForegroundAppReader = selectPlatform(demoForegroundAppReader)
    val installedAppReader: InstalledAppReader = when (mode) {
        AppExperienceMode.DEMO -> DemoInstalledAppReader()
        AppExperienceMode.PRODUCTION -> androidInstalledAppReader
    }
    val reminderPresenter: PetReminderPresenter = selectPlatform(demoReminderPresenter)
    val sleepAudioPlayer: SleepAudioPlayer = selectPlatform(DemoSleepAudioPlayer())

    val sleepGuardEngine = com.sleeppet.domain.sleepguard.SleepGuardEngine()
    val bedtimeChatEngine = BedtimeChatEngine()
    val nightSessionLifecycle = NightSessionLifecycle(
        repository = nightSessionRepository,
        clock = appClock,
    )
    val demoSleepGuardMonitor = DemoSleepGuardMonitor(
        settingsRepository = settingsRepository,
        watchedAppRepository = watchedAppRepository,
        appClock = appClock,
        foregroundAppReader = demoForegroundAppReader,
        engine = sleepGuardEngine,
        shouldEvaluate = {
            demoReminderPresenter.presentationState.value !is PetReminderPresentationState.Expanded
        },
    )
    val sleepGuardReminderCoordinator = SleepGuardReminderCoordinator(
        decisions = demoSleepGuardMonitor.decision,
        settingsRepository = settingsRepository,
        appClock = appClock,
        presenter = reminderPresenter,
    )
    val demoWatchedAppSession = DemoWatchedAppSession(
        settingsRepository = settingsRepository,
        clock = demoAppClock,
        foregroundAppReader = demoForegroundAppReader,
        monitor = demoSleepGuardMonitor,
        reminderCoordinator = sleepGuardReminderCoordinator,
    )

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

    val demoClock: DemoAppClock
        get() = demoAppClock

    val demoReminderController: InAppPetReminderPresenter
        get() = demoReminderPresenter

    private fun <T> selectPlatform(demoImplementation: T): T = when (mode) {
        AppExperienceMode.DEMO -> demoImplementation
        AppExperienceMode.PRODUCTION -> error(
            "Production platform adapters are introduced after the submission demo.",
        )
    }
}
