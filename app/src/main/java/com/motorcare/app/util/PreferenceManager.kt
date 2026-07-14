package com.motorcare.app.util

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.*
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map

val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "motorcare_prefs")

class PreferenceManager(private val context: Context) {

    companion object {
        val KEY_SELECTED_MOTOR_ID = intPreferencesKey("selected_motor_id")
        val KEY_DARK_THEME = booleanPreferencesKey("dark_theme")
        val KEY_AUTO_BACKUP_ENABLED = booleanPreferencesKey("auto_backup_enabled")
        val KEY_LAST_BACKUP_DATE = longPreferencesKey("last_backup_date")
        val KEY_NOTIFICATION_SERVICE = booleanPreferencesKey("notif_service")
        val KEY_NOTIFICATION_TAX = booleanPreferencesKey("notif_tax")
        val KEY_TAX_REMINDER_DAYS = intPreferencesKey("tax_reminder_days")
        val KEY_FIRST_LAUNCH = booleanPreferencesKey("first_launch")
    }

    val selectedMotorId: Flow<Int> = context.dataStore.data
        .catch { emit(emptyPreferences()) }
        .map { it[KEY_SELECTED_MOTOR_ID] ?: -1 }

    val isDarkTheme: Flow<Boolean> = context.dataStore.data
        .catch { emit(emptyPreferences()) }
        .map { it[KEY_DARK_THEME] ?: false }

    val isAutoBackupEnabled: Flow<Boolean> = context.dataStore.data
        .catch { emit(emptyPreferences()) }
        .map { it[KEY_AUTO_BACKUP_ENABLED] ?: false }

    val lastBackupDate: Flow<Long> = context.dataStore.data
        .catch { emit(emptyPreferences()) }
        .map { it[KEY_LAST_BACKUP_DATE] ?: 0L }

    val isServiceNotifEnabled: Flow<Boolean> = context.dataStore.data
        .catch { emit(emptyPreferences()) }
        .map { it[KEY_NOTIFICATION_SERVICE] ?: true }

    val isTaxNotifEnabled: Flow<Boolean> = context.dataStore.data
        .catch { emit(emptyPreferences()) }
        .map { it[KEY_NOTIFICATION_TAX] ?: true }

    val taxReminderDays: Flow<Int> = context.dataStore.data
        .catch { emit(emptyPreferences()) }
        .map { it[KEY_TAX_REMINDER_DAYS] ?: 30 }

    val isFirstLaunch: Flow<Boolean> = context.dataStore.data
        .catch { emit(emptyPreferences()) }
        .map { it[KEY_FIRST_LAUNCH] ?: true }

    suspend fun setSelectedMotorId(motorId: Int) {
        context.dataStore.edit { it[KEY_SELECTED_MOTOR_ID] = motorId }
    }

    suspend fun setDarkTheme(enabled: Boolean) {
        context.dataStore.edit { it[KEY_DARK_THEME] = enabled }
    }

    suspend fun setAutoBackupEnabled(enabled: Boolean) {
        context.dataStore.edit { it[KEY_AUTO_BACKUP_ENABLED] = enabled }
    }

    suspend fun setLastBackupDate(date: Long) {
        context.dataStore.edit { it[KEY_LAST_BACKUP_DATE] = date }
    }

    suspend fun setServiceNotifEnabled(enabled: Boolean) {
        context.dataStore.edit { it[KEY_NOTIFICATION_SERVICE] = enabled }
    }

    suspend fun setTaxNotifEnabled(enabled: Boolean) {
        context.dataStore.edit { it[KEY_NOTIFICATION_TAX] = enabled }
    }

    suspend fun setTaxReminderDays(days: Int) {
        context.dataStore.edit { it[KEY_TAX_REMINDER_DAYS] = days }
    }

    suspend fun setFirstLaunch(isFirst: Boolean) {
        context.dataStore.edit { it[KEY_FIRST_LAUNCH] = isFirst }
    }

    suspend fun clearSelectedMotor() {
        context.dataStore.edit { it.remove(KEY_SELECTED_MOTOR_ID) }
    }
}
