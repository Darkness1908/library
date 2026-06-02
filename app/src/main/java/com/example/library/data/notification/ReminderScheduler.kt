package com.example.library.data.notification

import android.content.Context
import androidx.work.ExistingWorkPolicy
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.WorkManager
import java.util.concurrent.TimeUnit
import java.time.Duration
import java.time.LocalDateTime
object ReminderScheduler {

    fun schedule(context: Context) {

        val now = LocalDateTime.now()

        var nextRun = now.withHour(20)
            .withMinute(0)
            .withSecond(0)
            .withNano(0)

        if (nextRun <= now) {
            nextRun = nextRun.plusDays(1)
        }

        val delay = Duration.between(now, nextRun)

        val request = OneTimeWorkRequestBuilder<ReminderWorker>()
            .setInitialDelay(delay.toMillis(), TimeUnit.MILLISECONDS)
            .build()

        WorkManager.getInstance(context)
            .enqueueUniqueWork(
                "reading_reminder",
                ExistingWorkPolicy.REPLACE,
                request
            )
    }
}