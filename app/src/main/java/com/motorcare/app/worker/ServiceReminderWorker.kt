package com.motorcare.app.worker

import android.content.Context
import androidx.work.*
import com.motorcare.app.data.repository.ScheduleRepository
import com.motorcare.app.util.Constants
import com.motorcare.app.util.NotificationHelper
import com.motorcare.app.util.PreferenceManager
import kotlinx.coroutines.flow.first
import org.koin.core.component.KoinComponent
import org.koin.core.component.inject
import java.util.concurrent.TimeUnit

class ServiceReminderWorker(
    context: Context,
    params: WorkerParameters
) : CoroutineWorker(context, params), KoinComponent {

    private val scheduleRepository: ScheduleRepository by inject()
    private val prefManager: PreferenceManager by inject()

    override suspend fun doWork(): Result {
        return try {
            val isEnabled = prefManager.isServiceNotifEnabled.first()
            if (!isEnabled) return Result.success()

            val activeSchedules = scheduleRepository.getAllActiveSchedulesOnce()
            val now = System.currentTimeMillis()

            activeSchedules.forEach { schedule ->
                var isDue = false
                var dueInfo = ""

                schedule.nextDueDate?.let { nextDate ->
                    val daysLeft = (nextDate - now) / (1000 * 60 * 60 * 24)
                    if (daysLeft <= 7) {
                        isDue = true
                        dueInfo = if (daysLeft <= 0) "Sudah jatuh tempo!" else "$daysLeft hari lagi"
                    }
                }

                if (isDue) {
                    NotificationHelper.showServiceReminderNotification(
                        applicationContext,
                        motorName = "Motor ID: ${schedule.motorId}",
                        serviceName = schedule.itemName,
                        dueInfo = dueInfo
                    )
                }
            }

            Result.success()
        } catch (e: Exception) {
            Result.failure()
        }
    }

    companion object {
        fun schedule(context: Context) {
            val workRequest = PeriodicWorkRequestBuilder<ServiceReminderWorker>(1, TimeUnit.DAYS)
                .addTag(Constants.WORK_TAG_SERVICE_REMINDER)
                .build()

            WorkManager.getInstance(context)
                .enqueueUniquePeriodicWork(
                    Constants.WORK_TAG_SERVICE_REMINDER,
                    ExistingPeriodicWorkPolicy.UPDATE,
                    workRequest
                )
        }

        fun cancel(context: Context) {
            WorkManager.getInstance(context).cancelUniqueWork(Constants.WORK_TAG_SERVICE_REMINDER)
        }
    }
}
