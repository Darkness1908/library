package com.example.library

import android.app.Application
import androidx.work.Configuration
import dagger.hilt.android.HiltAndroidApp
import javax.inject.Inject
import com.example.library.data.notification.NotificationChannelProvider
import com.example.library.data.notification.ReminderScheduler
import androidx.hilt.work.HiltWorkerFactory

@HiltAndroidApp
class LibraryApp : Application(), Configuration.Provider {

    @Inject
    lateinit var workerFactory: HiltWorkerFactory

    override val workManagerConfiguration: Configuration
        get() = Configuration.Builder()
            .setWorkerFactory(workerFactory)
            .setMinimumLoggingLevel(android.util.Log.DEBUG)
            .build()

    override fun onCreate() {
        super.onCreate()

        NotificationChannelProvider.create(this)

        ReminderScheduler.schedule(this)
    }
}