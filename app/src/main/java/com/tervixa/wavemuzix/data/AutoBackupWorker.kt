package com.tervixa.wavemuzix.data

import android.content.Context
import android.util.Log
import androidx.work.CoroutineWorker
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkManager
import androidx.work.WorkerParameters
import com.google.firebase.auth.ktx.auth
import com.google.firebase.ktx.Firebase
import java.util.concurrent.TimeUnit

/**
 * Periodic backup worker honoring `SettingsManager.autoBackupEnabled` and
 * `SettingsManager.autoBackupFrequency` ("Daily", "Weekly", "Monthly").
 */
class AutoBackupWorker(
    appContext: Context,
    params: WorkerParameters
) : CoroutineWorker(appContext, params) {

    override suspend fun doWork(): Result {
        val settings = SettingsManager(applicationContext)
        if (!settings.autoBackupEnabled) return Result.success()
        return try {
            DataBackupManager.backupAll(applicationContext)
            if (FirebaseGuard.safeCurrentUser() != null) {
                FirebaseSyncManager.syncToFirebase(applicationContext)
            }
            Log.d(TAG, "Scheduled WaveMuzix backup completed (${settings.autoBackupFrequency})")
            Result.success()
        } catch (e: Exception) {
            Log.w(TAG, "Scheduled backup failed, will retry", e)
            Result.retry()
        }
    }

    companion object {
        private const val TAG = "AutoBackupWorker"
        private const val WORK_NAME = "wavemuzix_auto_backup_periodic"

        fun scheduleOrCancel(context: Context) {
            val appCtx = context.applicationContext
            val settings = SettingsManager(appCtx)
            val wm = WorkManager.getInstance(appCtx)
            if (!settings.autoBackupEnabled) {
                wm.cancelUniqueWork(WORK_NAME)
                return
            }
            val intervalDays = when (settings.autoBackupFrequency) {
                "Weekly" -> 7L
                "Monthly" -> 30L
                else -> 1L
            }
            val request = PeriodicWorkRequestBuilder<AutoBackupWorker>(intervalDays, TimeUnit.DAYS)
                .build()
            wm.enqueueUniquePeriodicWork(
                WORK_NAME,
                ExistingPeriodicWorkPolicy.UPDATE,
                request
            )
        }
    }
}
