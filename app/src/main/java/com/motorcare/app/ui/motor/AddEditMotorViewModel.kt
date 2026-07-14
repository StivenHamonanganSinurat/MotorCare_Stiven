package com.motorcare.app.ui.motor

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.motorcare.app.data.local.entity.Motor
import com.motorcare.app.data.repository.MotorRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

data class AddEditMotorUiState(
    val motor: Motor? = null,
    val isLoading: Boolean = false,
    val isSaved: Boolean = false,
    val error: String? = null
)

class AddEditMotorViewModel(
    private val motorRepository: MotorRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(AddEditMotorUiState())
    val uiState: StateFlow<AddEditMotorUiState> = _uiState.asStateFlow()

    fun loadMotor(motorId: Int) {
        if (motorId <= 0) return
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true)
            val motor = motorRepository.getMotorByIdOnce(motorId)
            _uiState.value = _uiState.value.copy(motor = motor, isLoading = false)
        }
    }

    fun saveMotor(motor: Motor) {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true)
            try {
                if (motor.id == 0) {
                    motorRepository.insertMotor(motor)
                } else {
                    motorRepository.updateMotor(motor.copy(updatedAt = System.currentTimeMillis()))
                }
                _uiState.value = _uiState.value.copy(isLoading = false, isSaved = true)
            } catch (e: Exception) {
                _uiState.value = _uiState.value.copy(
                    isLoading = false,
                    error = e.message ?: "Gagal menyimpan data"
                )
            }
        }
    }
}
