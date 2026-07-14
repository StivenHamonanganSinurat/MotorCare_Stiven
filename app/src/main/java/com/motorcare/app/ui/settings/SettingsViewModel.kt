package com.motorcare.app.ui.settings

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.motorcare.app.data.backup.BackupService
import com.motorcare.app.data.backup.ImportMode
import com.motorcare.app.util.PreferenceManager
import android.net.Uri
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

sealed class SettingsEvent {
    data class BackupSuccess(val fileName: String) : SettingsEvent()
    data class BackupError(val message: String) : SettingsEvent()
    data class ImportSuccess(val motorCount: Int, val serviceCount: Int) : SettingsEvent()
    data class ImportError(val message: String) : SettingsEvent()
    object ImportProgress : SettingsEvent()
}

class SettingsViewModel(
    private val prefManager: PreferenceManager,
    private val backupService: BackupService
) : ViewModel() {

    val isDarkTheme: StateFlow<Boolean> = prefManager.isDarkTheme
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), false)

    val isAutoBackupEnabled: StateFlow<Boolean> = prefManager.isAutoBackupEnabled
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), false)

    val lastBackupDate: StateFlow<Long> = prefManager.lastBackupDate
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 0L)

    val isServiceNotifEnabled: StateFlow<Boolean> = prefManager.isServiceNotifEnabled
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), true)

    val isTaxNotifEnabled: StateFlow<Boolean> = prefManager.isTaxNotifEnabled
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), true)

    private val _events = MutableSharedFlow<SettingsEvent>()
    val events: SharedFlow<SettingsEvent> = _events.asSharedFlow()

    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading.asStateFlow()

    fun setDarkTheme(enabled: Boolean) {
        viewModelScope.launch {
            prefManager.setDarkTheme(enabled)
        }
    }

    fun setAutoBackupEnabled(enabled: Boolean) {
        viewModelScope.launch {
            prefManager.setAutoBackupEnabled(enabled)
        }
    }

    fun setServiceNotifEnabled(enabled: Boolean) {
        viewModelScope.launch {
            prefManager.setServiceNotifEnabled(enabled)
        }
    }

    fun setTaxNotifEnabled(enabled: Boolean) {
        viewModelScope.launch {
            prefManager.setTaxNotifEnabled(enabled)
        }
    }

    fun exportBackup() {
        viewModelScope.launch {
            _isLoading.value = true
            val result = backupService.exportData()
            _isLoading.value = false
            if (result.isSuccess) {
                prefManager.setLastBackupDate(System.currentTimeMillis())
                _events.emit(SettingsEvent.BackupSuccess(result.getOrNull() ?: "backup.json"))
            } else {
                _events.emit(SettingsEvent.BackupError(result.exceptionOrNull()?.message ?: "Gagal backup"))
            }
        }
    }

    fun importBackup(uri: Uri, mode: ImportMode) {
        viewModelScope.launch {
            _isLoading.value = true
            _events.emit(SettingsEvent.ImportProgress)
            val result = backupService.importData(uri, mode) { /* progress */ }
            _isLoading.value = false
            if (result.isSuccess) {
                val meta = result.getOrNull()!!
                _events.emit(SettingsEvent.ImportSuccess(meta.totalMotors, meta.totalServices))
            } else {
                _events.emit(SettingsEvent.ImportError(result.exceptionOrNull()?.message ?: "Gagal import"))
            }
        }
    }

    fun previewBackup(uri: Uri, onResult: (Result<com.motorcare.app.data.backup.BackupMetadata>) -> Unit) {
        viewModelScope.launch {
            val result = backupService.previewBackup(uri)
            onResult(result)
        }
    }
}
