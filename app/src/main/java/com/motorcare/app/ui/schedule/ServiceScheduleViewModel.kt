package com.motorcare.app.ui.schedule

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.motorcare.app.data.local.entity.ServiceSchedule
import com.motorcare.app.data.repository.ScheduleRepository
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

data class ScheduleUiState(
    val schedules: List<ServiceSchedule> = emptyList(),
    val isLoading: Boolean = true,
    val error: String? = null
)

class ServiceScheduleViewModel(
    private val scheduleRepository: ScheduleRepository,
    private val motorId: Int
) : ViewModel() {

    private val _uiState = MutableStateFlow(ScheduleUiState())
    val uiState: StateFlow<ScheduleUiState> = _uiState.asStateFlow()

    init {
        loadSchedules()
    }

    private fun loadSchedules() {
        viewModelScope.launch {
            scheduleRepository.getSchedulesByMotor(motorId)
                .catch { e -> _uiState.value = _uiState.value.copy(error = e.message, isLoading = false) }
                .collect { schedules ->
                    _uiState.value = ScheduleUiState(schedules = schedules, isLoading = false)
                }
        }
    }

    fun toggleScheduleActive(schedule: ServiceSchedule) {
        viewModelScope.launch {
            scheduleRepository.updateSchedule(
                schedule.copy(
                    isActive = !schedule.isActive,
                    updatedAt = System.currentTimeMillis()
                )
            )
        }
    }

    fun deleteSchedule(schedule: ServiceSchedule) {
        viewModelScope.launch {
            scheduleRepository.deleteSchedule(schedule)
        }
    }
}

class AddScheduleViewModel(
    private val scheduleRepository: ScheduleRepository
) : ViewModel() {

    private val _saved = MutableStateFlow(false)
    val saved: StateFlow<Boolean> = _saved.asStateFlow()

    private val _error = MutableStateFlow<String?>(null)
    val error: StateFlow<String?> = _error.asStateFlow()

    fun saveSchedule(schedule: ServiceSchedule) {
        viewModelScope.launch {
            try {
                scheduleRepository.insertSchedule(schedule)
                _saved.value = true
            } catch (e: Exception) {
                _error.value = e.message
            }
        }
    }
}
