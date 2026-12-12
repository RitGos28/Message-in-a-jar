package com.ritwikg.messageinajar.backup

import android.content.Context
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import com.ritwikg.messageinajar.MessageInAJarApp
import kotlinx.coroutines.CancellationException
import java.io.IOException

/** Daily, on Wi-Fi: merge in anything from other phones, then upload. */
class BackupWorker(context: Context, params: WorkerParameters) : CoroutineWorker(context, params) {
    override suspend fun doWork(): Result {
        val backup = (applicationContext as MessageInAJarApp).container.backup
        if (!backup.status.value.enabled) return Result.success()
        return try {
            backup.syncNow()
            Result.success()
        } catch (e: CancellationException) {
            throw e
        } catch (e: IOException) {
            if (runAttemptCount < 3) Result.retry() else Result.failure()
        } catch (e: Exception) {
            Result.failure()
        }
    }
}
