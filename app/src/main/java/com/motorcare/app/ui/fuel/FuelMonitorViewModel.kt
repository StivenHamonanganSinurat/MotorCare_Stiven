package com.motorcare.app.ui.fuel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.motorcare.app.data.local.entity.FuelRecord
import com.motorcare.app.data.repository.FuelRepository
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

data class FuelMonitorUiState(
    val fuelRecords: List<FuelRecord> = emptyList(),
    val totalLiters: Double = 0.0,
    val totalCost: Double = 0.0,
    val averageConsumption: Double = 0.0,
    val isLoading: Boolean = true,
    val error: String? = null
)

class FuelMonitorViewModel(
    private val fuelRepository: FuelRepository,
    private val motorId: Int
) : ViewModel() {

    private val _uiState = MutableStateFlow(FuelMonitorUiState())
    val uiState: StateFlow<FuelMonitorUiState> = _uiState.asStateFlow()

    init {
        loadFuelData()
    }

    private fun loadFuelData() {
        viewModelScope.launch {
            fuelRepository.getFuelByMotor(motorId)
                .catch { e -> _uiState.value = _uiState.value.copy(error = e.message, isLoading = false) }
                .collect { records ->
                    val totalLiters = fuelRepository.getTotalLiters(motorId) ?: 0.0
                    val totalCost = fuelRepository.getTotalFuelCost(motorId) ?: 0.0
                    val avgConsumption = calculateAvgConsumption(records)

                    _uiState.value = FuelMonitorUiState(
                        fuelRecords = records,
                        totalLiters = totalLiters,
                        totalCost = totalCost,
                        averageConsumption = avgConsumption,
                        isLoading = false
                    )
                }
        }
    }

    private fun calculateAvgConsumption(records: List<FuelRecord>): Double {
        if (records.size < 2) return 0.0
        val sorted = records.sortedBy { it.odometer }
        val odometerDiff = sorted.last().odometer - sorted.first().odometer
        val totalLiters = sorted.drop(1).sumOf { it.liters }
        return if (totalLiters > 0) odometerDiff / totalLiters else 0.0
    }

    fun deleteFuelRecord(record: FuelRecord) {
        viewModelScope.launch {
            fuelRepository.deleteFuelRecord(record)
        }
    }
}

class AddFuelViewModel(
    private val fuelRepository: FuelRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow<AddFuelState>(AddFuelState.Idle)
    val uiState: StateFlow<AddFuelState> = _uiState.asStateFlow()

    fun saveFuelRecord(record: FuelRecord) {
        viewModelScope.launch {
            _uiState.value = AddFuelState.Loading
            try {
                fuelRepository.insertFuelRecord(record)
                _uiState.value = AddFuelState.Success
            } catch (e: Exception) {
                _uiState.value = AddFuelState.Error(e.message ?: "Gagal menyimpan")
            }
        }
    }
}

sealed class AddFuelState {
    object Idle : AddFuelState()
    object Loading : AddFuelState()
    object Success : AddFuelState()
    data class Error(val message: String) : AddFuelState()
}
