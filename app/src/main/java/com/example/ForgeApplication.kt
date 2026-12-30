package com.example

import android.app.Application
import android.os.Build
import android.util.Log
import coil.ImageLoader
import coil.ImageLoaderFactory
import coil.decode.GifDecoder
import coil.decode.ImageDecoderDecoder
import com.example.di.AppContainer
import com.example.notifications.ForgeAlarmScheduler
import com.example.notifications.ForgeNotificationHelper
import com.example.ui.components.ensureOsmConfigured
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

class ForgeApplication : Application(), ImageLoaderFactory {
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
            try {
                val prefs = container.repository.notificationPrefs.first()
                ForgeAlarmScheduler.scheduleAll(this@ForgeApplication, prefs)
                val tasks = container.repository.challengeTasks.first()
                ForgeAlarmScheduler.scheduleAllTaskReminders(this@ForgeApplication, tasks)
            } catch (e: Exception) {
                Log.e("ForgeApplication", "Failed to schedule startup reminders", e)
            }
        }
    }

    override fun newImageLoader(): ImageLoader {
        return ImageLoader.Builder(this)
            .components {
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
                    add(ImageDecoderDecoder.Factory())
                } else {
                    add(GifDecoder.Factory())
                }
            }
            .crossfade(true)
            .build()
    }
}
