package com.example

import android.app.Application
import com.example.di.AppContainer
import com.example.notifications.ForgeNotificationHelper

class ForgeApplication : Application() {
    lateinit var container: AppContainer
        private set

    override fun onCreate() {
        super.onCreate()
        // NOTE: Firebase App Check is intentionally initialized in MainActivity.onCreate() with the launch Intent.
        ForgeNotificationHelper.createChannels(this)
        container = AppContainer(this)
    }
}
