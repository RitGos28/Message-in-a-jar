package com.ritwikg.messageinajar.notify

import android.content.Context
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import java.time.LocalDate
import java.time.Month

class UnlockWorker(
    context: Context,
    params: WorkerParameters,
) : CoroutineWorker(context, params) {

    override suspend fun doWork(): Result {
        val today = LocalDate.now()
        // Announce only Dec 21-31: a run delayed into January shouldn't say the jar just opened.
        val open = today.month == Month.DECEMBER && today.dayOfMonth >= 21
        if (open && Notifications.canPost(applicationContext)) {
            Notifications.showUnlock(applicationContext)
        }
        if (!isStopped) Scheduler.rescheduleUnlock(applicationContext)
        return Result.success()
    }
}
