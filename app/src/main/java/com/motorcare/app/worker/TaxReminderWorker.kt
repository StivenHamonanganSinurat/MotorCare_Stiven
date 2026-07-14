package com.motorcare.app.worker

import android.content.Context
import androidx.work.*
import com.motorcare.app.data.repository.TaxInsuranceRepository
import com.motorcare.app.util.Constants
import com.motorcare.app.util.DateUtils.daysUntil
import com.motorcare.app.util.NotificationHelper
import com.motorcare.app.util.PreferenceManager
import kotlinx.coroutines.flow.first
import org.koin.core.component.KoinComponent
import org.koin.core.component.inject
import java.util.concurrent.TimeUnit

class TaxReminderWorker(
    context: Context,
    params: WorkerParameters
) : CoroutineWorker(context, params), KoinComponent {

    private val taxInsuranceRepository: TaxInsuranceRepository by inject()
    private val prefManager: PreferenceManager by inject()

    override suspend fun doWork(): Result {
        return try {
            val isEnabled = prefManager.isTaxNotifEnabled.first()
            if (!isEnabled) return Result.success()

            val reminderDays = prefManager.taxReminderDays.first()
            val checkUntil = System.currentTimeMillis() + (reminderDays.toLong() * 24 * 60 * 60 * 1000)
            val upcomingTax = taxInsuranceRepository.getUpcomingTaxRecords(checkUntil)

            upcomingTax.forEach { taxRecord ->
                val daysLeft = taxRecord.dueDate.daysUntil()
                val taxTypeLabel = Constants.TAX_TYPES[taxRecord.taxType] ?: taxRecord.taxType

                NotificationHelper.showTaxReminderNotification(
                    applicationContext,
                    motorName = "Motor ID: ${taxRecord.motorId}",
                    taxType = taxTypeLabel,
                    daysLeft = daysLeft
                )
            }

            Result.success()
        } catch (e: Exception) {
            Result.failure()
        }
    }

    companion object {
        fun schedule(context: Context) {
            val workRequest = PeriodicWorkRequestBuilder<TaxReminderWorker>(1, TimeUnit.DAYS)
                .addTag(Constants.WORK_TAG_TAX_REMINDER)
                .build()

            WorkManager.getInstance(context)
                .enqueueUniquePeriodicWork(
                    Constants.WORK_TAG_TAX_REMINDER,
                    ExistingPeriodicWorkPolicy.UPDATE,
                    workRequest
                )
        }

        fun cancel(context: Context) {
            WorkManager.getInstance(context).cancelUniqueWork(Constants.WORK_TAG_TAX_REMINDER)
        }
    }
}
