package com.saloon.app

import android.app.Application
import androidx.hilt.work.HiltWorkerFactory
import androidx.work.Configuration
import com.saloon.app.notifications.NotificationHelper
import dagger.hilt.android.HiltAndroidApp
import javax.inject.Inject

@HiltAndroidApp
class SaloonApplication : Application(), Configuration.Provider {

    @Inject
    lateinit var workerFactory: HiltWorkerFactory

    /**
     * Provide a custom WorkManager configuration that uses HiltWorkerFactory
     * so @HiltWorker classes can receive injected dependencies.
     * The default WorkManager initializer is disabled in AndroidManifest.xml.
     */
    override val workManagerConfiguration: Configuration
        get() = Configuration.Builder()
            .setWorkerFactory(workerFactory)
            .build()

    override fun onCreate() {
        super.onCreate()
        // Create local notification channels on app start (required for API 26+)
        NotificationHelper.createChannels(this)
    }
}
