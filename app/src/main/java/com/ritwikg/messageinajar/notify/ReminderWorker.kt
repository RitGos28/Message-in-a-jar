package com.ritwikg.messageinajar.notify

import android.content.Context
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import com.ritwikg.messageinajar.data.AppDatabase
import com.ritwikg.messageinajar.data.JarRepository
import com.ritwikg.messageinajar.settings.SettingsRepository
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.first
import java.time.LocalDate

class ReminderWorker(
    context: Context,
    params: WorkerParameters,
) : CoroutineWorker(context, params) {

    override suspend fun doWork(): Result {
        val settings = SettingsRepository(applicationContext).settings.first()
        if (!settings.dailyReminder) return Result.success()

        val wroteToday = try {
            JarRepository(AppDatabase.get(applicationContext)).hasEntryFor(LocalDate.now())
        } catch (e: Exception) {
            if (e is CancellationException) throw e
            false
        }
        if (!wroteToday && Notifications.canPost(applicationContext)) {
            Notifications.showReminder(applicationContext)
        }

        // A cancelled run (settings changed mid-run) must not queue a stale follow-up.
        if (!isStopped) Scheduler.rescheduleReminder(applicationContext, settings.reminderMinuteOfDay)
        return Result.success()
    }
}
