package com.motorcare.app.ui.motordata

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.motorcare.app.data.local.entity.InsuranceRecord
import com.motorcare.app.data.local.entity.Motor
import com.motorcare.app.data.local.entity.TaxRecord
import com.motorcare.app.data.repository.MotorRepository
import com.motorcare.app.data.repository.TaxInsuranceRepository
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

data class MotorDataUiState(
    val motor: Motor? = null,
    val taxRecords: List<TaxRecord> = emptyList(),
    val insuranceRecords: List<InsuranceRecord> = emptyList(),
    val isLoading: Boolean = true,
    val error: String? = null
)

class MotorDataViewModel(
    private val taxInsuranceRepository: TaxInsuranceRepository,
    private val motorRepository: MotorRepository,
    private val motorId: Int
) : ViewModel() {

    private val _uiState = MutableStateFlow(MotorDataUiState())
    val uiState: StateFlow<MotorDataUiState> = _uiState.asStateFlow()

    init {
        loadData()
    }

    private fun loadData() {
        viewModelScope.launch {
            combine(
                motorRepository.getMotorById(motorId),
                taxInsuranceRepository.getTaxByMotor(motorId),
                taxInsuranceRepository.getInsuranceByMotor(motorId)
            ) { motor, taxRecords, insuranceRecords ->
                MotorDataUiState(
                    motor = motor,
                    taxRecords = taxRecords,
                    insuranceRecords = insuranceRecords,
                    isLoading = false
                )
            }.catch { e ->
                _uiState.value = _uiState.value.copy(error = e.message, isLoading = false)
            }.collect { state ->
                _uiState.value = state
            }
        }
    }

    fun markTaxAsPaid(taxRecord: TaxRecord) {
        viewModelScope.launch {
            taxInsuranceRepository.updateTaxRecord(
                taxRecord.copy(
                    isPaid = true,
                    paidDate = System.currentTimeMillis(),
                    updatedAt = System.currentTimeMillis()
                )
            )
        }
    }

    fun deleteTaxRecord(taxRecord: TaxRecord) {
        viewModelScope.launch {
            taxInsuranceRepository.deleteTaxRecord(taxRecord)
        }
    }

    fun deleteInsurance(insuranceRecord: InsuranceRecord) {
        viewModelScope.launch {
            taxInsuranceRepository.deleteInsuranceRecord(insuranceRecord)
        }
    }
}
