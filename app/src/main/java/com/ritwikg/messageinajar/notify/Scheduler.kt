package com.ritwikg.messageinajar.notify

import android.content.Context
import androidx.work.ExistingWorkPolicy
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.WorkManager
import com.ritwikg.messageinajar.settings.AppSettings
import java.time.Duration
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.LocalTime
import java.time.Month
import java.time.ZoneId
import java.time.ZonedDateTime
import java.util.concurrent.TimeUnit

object Scheduler {
    private const val WORK_REMINDER = "daily_reminder"
    private const val WORK_UNLOCK = "jar_unlock"

    private const val PREFS = "scheduler"
    private const val KEY_REMINDER_MINUTE = "reminder_minute"

    private val UNLOCK_TIME: LocalTime = LocalTime.of(9, 0)

    /** Idempotent: repeated calls with unchanged settings keep the already-queued work. */
    fun apply(context: Context, settings: AppSettings) {
        val app = context.applicationContext
        val wm = WorkManager.getInstance(app)
        val prefs = app.getSharedPreferences(PREFS, Context.MODE_PRIVATE)

        if (settings.dailyReminder) {
            val minute = settings.reminderMinuteOfDay
            val unchanged = prefs.getInt(KEY_REMINDER_MINUTE, -1) == minute
            enqueueReminder(
                app,
                minute,
                if (unchanged) ExistingWorkPolicy.KEEP else ExistingWorkPolicy.REPLACE,
            )
            if (!unchanged) prefs.edit().putInt(KEY_REMINDER_MINUTE, minute).apply()
        } else {
            wm.cancelUniqueWork(WORK_REMINDER)
            prefs.edit().remove(KEY_REMINDER_MINUTE).apply()
        }

        scheduleUnlock(app)
    }

    /** Ensures the unlock notification is queued for 09:00 on the next Dec 21. Keeps existing work. */
    fun scheduleUnlock(context: Context, today: LocalDate = LocalDate.now()) {
        val thisYear = LocalDateTime.of(LocalDate.of(today.year, Month.DECEMBER, 21), UNLOCK_TIME)
        val target = if (thisYear.atZone(zone()).isAfter(ZonedDateTime.now())) thisYear else thisYear.plusYears(1)
        enqueueUnlock(context.applicationContext, target, ExistingWorkPolicy.KEEP)
    }

    /** Called by [ReminderWorker] at the end of a run to queue tomorrow's reminder. */
    internal fun rescheduleReminder(context: Context, minuteOfDay: Int) {
        enqueueReminder(context.applicationContext, minuteOfDay, ExistingWorkPolicy.APPEND_OR_REPLACE)
    }

    /** Called by [UnlockWorker] after posting to queue next year's unlock. */
    internal fun rescheduleUnlock(context: Context) {
        val now = ZonedDateTime.now()
        var target = LocalDateTime.of(LocalDate.of(now.year, Month.DECEMBER, 21), UNLOCK_TIME)
        if (!target.atZone(zone()).isAfter(now.plusMinutes(1))) target = target.plusYears(1)
        enqueueUnlock(context.applicationContext, target, ExistingWorkPolicy.APPEND_OR_REPLACE)
    }

    private fun enqueueReminder(context: Context, minuteOfDay: Int, policy: ExistingWorkPolicy) {
        val delay = Duration.between(ZonedDateTime.now(), nextReminderAt(minuteOfDay))
        val request = OneTimeWorkRequestBuilder<ReminderWorker>()
            .setInitialDelay(delay.toMillis().coerceAtLeast(0L), TimeUnit.MILLISECONDS)
            .build()
        WorkManager.getInstance(context).enqueueUniqueWork(WORK_REMINDER, policy, request)
    }

    private fun enqueueUnlock(context: Context, at: LocalDateTime, policy: ExistingWorkPolicy) {
        val delay = Duration.between(ZonedDateTime.now(), at.atZone(zone()))
        val request = OneTimeWorkRequestBuilder<UnlockWorker>()
            .setInitialDelay(delay.toMillis().coerceAtLeast(0L), TimeUnit.MILLISECONDS)
            .build()
        WorkManager.getInstance(context).enqueueUniqueWork(WORK_UNLOCK, policy, request)
    }

    /** Next occurrence of [minuteOfDay] at least a minute from now (avoids double-firing). */
    private fun nextReminderAt(minuteOfDay: Int): ZonedDateTime {
        val now = ZonedDateTime.now()
        val m = minuteOfDay.coerceIn(0, 24 * 60 - 1)
        val time = LocalTime.of(m / 60, m % 60)
        var next = now.toLocalDate().atTime(time).atZone(now.zone)
        if (!next.isAfter(now.plusMinutes(1))) next = now.toLocalDate().plusDays(1).atTime(time).atZone(now.zone)
        return next
    }

    private fun zone(): ZoneId = ZoneId.systemDefault()
}
