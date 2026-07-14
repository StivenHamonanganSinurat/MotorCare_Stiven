package com.motorcare.app

import android.app.Application
import androidx.appcompat.app.AppCompatDelegate
import com.motorcare.app.di.appModules
import com.motorcare.app.util.NotificationHelper
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import org.koin.android.ext.android.inject
import org.koin.android.ext.koin.androidContext
import org.koin.android.ext.koin.androidLogger
import org.koin.core.context.startKoin
import org.koin.core.logger.Level
import com.motorcare.app.util.PreferenceManager

class MotorCareApplication : Application() {

    private val applicationScope = CoroutineScope(SupervisorJob() + Dispatchers.Main)

    override fun onCreate() {
        super.onCreate()

        // Initialize Koin DI
        startKoin {
            androidLogger(Level.ERROR)
            androidContext(this@MotorCareApplication)
            modules(appModules)
        }

        // Create notification channels
        NotificationHelper.createNotificationChannels(this)

        // Apply saved theme
        applicationScope.launch {
            try {
                val prefManager = PreferenceManager(this@MotorCareApplication)
                val isDark = prefManager.isDarkTheme.first()
                AppCompatDelegate.setDefaultNightMode(
                    if (isDark) AppCompatDelegate.MODE_NIGHT_YES
                    else AppCompatDelegate.MODE_NIGHT_NO
                )
            } catch (e: Exception) {
                // Default to system theme
                AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_FOLLOW_SYSTEM)
            }
        }
    }
}
