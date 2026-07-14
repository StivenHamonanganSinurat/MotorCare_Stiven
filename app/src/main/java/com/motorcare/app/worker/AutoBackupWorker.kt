package com.motorcare.app.worker

import android.content.Context
import androidx.work.*
import com.motorcare.app.data.backup.BackupService
import com.motorcare.app.util.Constants
import com.motorcare.app.util.NotificationHelper
import com.motorcare.app.util.PreferenceManager
import kotlinx.coroutines.flow.first
import org.koin.core.component.KoinComponent
import org.koin.core.component.inject
import java.util.concurrent.TimeUnit

class AutoBackupWorker(
    context: Context,
    params: WorkerParameters
) : CoroutineWorker(context, params), KoinComponent {

    private val backupService: BackupService by inject()
    private val prefManager: PreferenceManager by inject()

    override suspend fun doWork(): Result {
        return try {
            val isEnabled = prefManager.isAutoBackupEnabled.first()
            if (!isEnabled) return Result.success()

            val result = backupService.exportToInternal()
            if (result.isSuccess) {
                prefManager.setLastBackupDate(System.currentTimeMillis())
                NotificationHelper.showBackupSuccessNotification(
                    applicationContext,
                    result.getOrNull()?.name ?: "backup.json"
                )
                Result.success()
            } else {
                Result.retry()
            }
        } catch (e: Exception) {
            Result.failure()
        }
    }

    companion object {
        fun schedule(context: Context) {
            val constraints = Constraints.Builder()
                .setRequiresBatteryNotLow(true)
                .build()

            val workRequest = PeriodicWorkRequestBuilder<AutoBackupWorker>(7, TimeUnit.DAYS)
                .setConstraints(constraints)
                .addTag(Constants.WORK_TAG_AUTO_BACKUP)
                .setBackoffCriteria(BackoffPolicy.EXPONENTIAL, 1, TimeUnit.HOURS)
                .build()

            WorkManager.getInstance(context)
                .enqueueUniquePeriodicWork(
                    Constants.WORK_TAG_AUTO_BACKUP,
                    ExistingPeriodicWorkPolicy.UPDATE,
                    workRequest
                )
        }

        fun cancel(context: Context) {
            WorkManager.getInstance(context).cancelUniqueWork(Constants.WORK_TAG_AUTO_BACKUP)
        }
    }
}
