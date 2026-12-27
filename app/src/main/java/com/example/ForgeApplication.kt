package com.example

import android.app.Application
import com.example.di.AppContainer
import com.example.notifications.ForgeAlarmScheduler
import com.example.notifications.ForgeNotificationHelper
import com.example.ui.components.ensureOsmConfigured
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

class ForgeApplication : Application() {
    lateinit var container: AppContainer
        private set

    private val appScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    override fun onCreate() {
        super.onCreate()
        // NOTE: Firebase App Check is intentionally initialized in MainActivity.onCreate() with the launch Intent.
        ensureOsmConfigured(this)
        ForgeNotificationHelper.createChannels(this)
        container = AppContainer(this)
        appScope.launch {
            container.repository.ensureSeeded()
            val prefs = container.repository.notificationPrefs.first()
            ForgeAlarmScheduler.scheduleAll(this@ForgeApplication, prefs)
            val tasks = container.repository.challengeTasks.first()
            ForgeAlarmScheduler.scheduleAllTaskReminders(this@ForgeApplication, tasks)
        }
    }
}
