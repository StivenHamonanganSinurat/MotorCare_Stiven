package com.motorcare.app.ui.service

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.motorcare.app.data.local.entity.ServiceRecord
import com.motorcare.app.data.repository.ServiceRepository
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

data class ServiceHistoryUiState(
    val services: List<ServiceRecord> = emptyList(),
    val isLoading: Boolean = true,
    val error: String? = null
)

class ServiceHistoryViewModel(
    private val serviceRepository: ServiceRepository,
    private val motorId: Int
) : ViewModel() {

    private val _uiState = MutableStateFlow(ServiceHistoryUiState())
    val uiState: StateFlow<ServiceHistoryUiState> = _uiState.asStateFlow()

    init {
        loadServices()
    }

    private fun loadServices() {
        viewModelScope.launch {
            serviceRepository.getServicesByMotor(motorId)
                .catch { e -> _uiState.value = _uiState.value.copy(error = e.message, isLoading = false) }
                .collect { services ->
                    _uiState.value = ServiceHistoryUiState(services = services, isLoading = false)
                }
        }
    }

    fun deleteService(service: ServiceRecord) {
        viewModelScope.launch {
            serviceRepository.deleteServiceRecord(service)
        }
    }
}
