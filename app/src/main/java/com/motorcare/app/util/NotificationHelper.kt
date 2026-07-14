package com.motorcare.app.util

import android.app.NotificationChannel
import android.app.NotificationManager
import android.content.Context
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import com.motorcare.app.R

object NotificationHelper {

    fun createNotificationChannels(context: Context) {
        val channels = listOf(
            NotificationChannel(
                Constants.CHANNEL_SERVICE_REMINDER,
                "Pengingat Servis",
                NotificationManager.IMPORTANCE_DEFAULT
            ).apply {
                description = "Notifikasi untuk jadwal servis yang akan jatuh tempo"
            },
            NotificationChannel(
                Constants.CHANNEL_TAX_REMINDER,
                "Pengingat Pajak",
                NotificationManager.IMPORTANCE_HIGH
            ).apply {
                description = "Notifikasi untuk pajak kendaraan yang akan jatuh tempo"
            },
            NotificationChannel(
                Constants.CHANNEL_BACKUP,
                "Backup Otomatis",
                NotificationManager.IMPORTANCE_LOW
            ).apply {
                description = "Notifikasi saat backup data otomatis berhasil"
            }
        )

        val manager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        channels.forEach { manager.createNotificationChannel(it) }
    }

    fun showServiceReminderNotification(
        context: Context,
        motorName: String,
        serviceName: String,
        dueInfo: String
    ) {
        val notification = NotificationCompat.Builder(context, Constants.CHANNEL_SERVICE_REMINDER)
            .setSmallIcon(R.drawable.ic_notification)
            .setContentTitle("Jadwal Servis: $serviceName")
            .setContentText("$motorName perlu $serviceName — $dueInfo")
            .setStyle(
                NotificationCompat.BigTextStyle()
                    .bigText("Motor $motorName perlu $serviceName. $dueInfo")
            )
            .setPriority(NotificationCompat.PRIORITY_DEFAULT)
            .setAutoCancel(true)
            .build()

        try {
            NotificationManagerCompat.from(context).notify(
                Constants.NOTIF_ID_SERVICE_REMINDER + serviceName.hashCode(),
                notification
            )
        } catch (e: SecurityException) {
            // Permission not granted
        }
    }

    fun showTaxReminderNotification(
        context: Context,
        motorName: String,
        taxType: String,
        daysLeft: Long
    ) {
        val daysText = when {
            daysLeft <= 0 -> "sudah jatuh tempo!"
            daysLeft == 1L -> "jatuh tempo besok!"
            else -> "jatuh tempo dalam $daysLeft hari"
        }

        val notification = NotificationCompat.Builder(context, Constants.CHANNEL_TAX_REMINDER)
            .setSmallIcon(R.drawable.ic_notification)
            .setContentTitle("⚠️ Pajak $taxType: $motorName")
            .setContentText("Pajak kendaraan $motorName $daysText")
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setAutoCancel(true)
            .build()

        try {
            NotificationManagerCompat.from(context).notify(
                Constants.NOTIF_ID_TAX_REMINDER + motorName.hashCode(),
                notification
            )
        } catch (e: SecurityException) {
            // Permission not granted
        }
    }

    fun showBackupSuccessNotification(context: Context, fileName: String) {
        val notification = NotificationCompat.Builder(context, Constants.CHANNEL_BACKUP)
            .setSmallIcon(R.drawable.ic_notification)
            .setContentTitle("✅ Backup Berhasil")
            .setContentText("Data tersimpan: $fileName")
            .setPriority(NotificationCompat.PRIORITY_LOW)
            .setAutoCancel(true)
            .build()

        try {
            NotificationManagerCompat.from(context).notify(Constants.NOTIF_ID_BACKUP, notification)
        } catch (e: SecurityException) {
            // Permission not granted
        }
    }
}
