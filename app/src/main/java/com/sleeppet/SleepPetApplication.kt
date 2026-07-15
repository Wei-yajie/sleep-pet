package com.sleeppet

import android.app.Application
import com.sleeppet.app.AppContainer

class SleepPetApplication : Application() {
    lateinit var appContainer: AppContainer
        private set

    override fun onCreate() {
        super.onCreate()
        appContainer = AppContainer(this)
    }
}
