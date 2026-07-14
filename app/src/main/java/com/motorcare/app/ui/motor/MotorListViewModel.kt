package com.motorcare.app.ui.motor

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.motorcare.app.data.local.entity.Motor
import com.motorcare.app.data.repository.MotorRepository
import com.motorcare.app.util.PreferenceManager
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

data class MotorListUiState(
    val motors: List<Motor> = emptyList(),
    val isLoading: Boolean = false,
    val selectedMotorId: Int = -1,
    val error: String? = null
)

class MotorListViewModel(
    private val motorRepository: MotorRepository,
    private val preferenceManager: PreferenceManager
) : ViewModel() {

    private val _uiState = MutableStateFlow(MotorListUiState(isLoading = true))
    val uiState: StateFlow<MotorListUiState> = _uiState.asStateFlow()

    init {
        loadData()
    }

    private fun loadData() {
        viewModelScope.launch {
            combine(
                motorRepository.getAllMotors(),
                preferenceManager.selectedMotorId
            ) { motors, selectedId ->
                MotorListUiState(
                    motors = motors,
                    selectedMotorId = selectedId,
                    isLoading = false
                )
            }.catch { e ->
                _uiState.value = _uiState.value.copy(
                    isLoading = false,
                    error = e.message
                )
            }.collect { state ->
                _uiState.value = state
            }
        }
    }

    fun selectMotor(motorId: Int) {
        viewModelScope.launch {
            preferenceManager.setSelectedMotorId(motorId)
        }
    }

    fun deleteMotor(motor: Motor) {
        viewModelScope.launch {
            motorRepository.deleteMotor(motor)
            if (_uiState.value.selectedMotorId == motor.id) {
                preferenceManager.clearSelectedMotor()
            }
        }
    }
}
