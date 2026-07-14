package com.motorcare.app.ui.service

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.motorcare.app.data.local.entity.ServiceItem
import com.motorcare.app.data.local.entity.ServiceRecord
import com.motorcare.app.data.repository.ServiceRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

data class AddServiceUiState(
    val isSaved: Boolean = false,
    val isLoading: Boolean = false,
    val error: String? = null
)

class AddServiceViewModel(
    private val serviceRepository: ServiceRepository,
    private val motorId: Int
) : ViewModel() {

    private val _uiState = MutableStateFlow(AddServiceUiState())
    val uiState: StateFlow<AddServiceUiState> = _uiState.asStateFlow()

    private val _serviceItems = MutableStateFlow<List<ServiceItem>>(emptyList())
    val serviceItems: StateFlow<List<ServiceItem>> = _serviceItems.asStateFlow()

    fun addItem(item: ServiceItem) {
        _serviceItems.value = _serviceItems.value + item
    }

    fun removeItem(item: ServiceItem) {
        _serviceItems.value = _serviceItems.value - item
    }

    fun updateItem(index: Int, item: ServiceItem) {
        val currentList = _serviceItems.value.toMutableList()
        if (index < currentList.size) {
            currentList[index] = item
            _serviceItems.value = currentList
        }
    }

    fun saveService(
        serviceDate: Long,
        odometer: Int,
        workshopName: String?,
        isSelfService: Boolean,
        notes: String?,
        receiptPhotoPath: String?,
        motorPhotoPath: String?
    ) {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true)
            try {
                val items = _serviceItems.value
                val totalCost = items.sumOf { it.price }

                val serviceRecord = ServiceRecord(
                    motorId = motorId,
                    serviceDate = serviceDate,
                    odometer = odometer,
                    workshopName = workshopName,
                    isSelfService = isSelfService,
                    totalCost = totalCost,
                    notes = notes,
                    receiptPhotoPath = receiptPhotoPath,
                    motorPhotoPath = motorPhotoPath
                )

                val serviceId = serviceRepository.insertServiceRecord(serviceRecord).toInt()

                // Save items with the generated service record ID
                val itemsWithId = items.map { it.copy(serviceRecordId = serviceId) }
                serviceRepository.insertAllItems(itemsWithId)

                _uiState.value = _uiState.value.copy(isLoading = false, isSaved = true)
            } catch (e: Exception) {
                _uiState.value = _uiState.value.copy(
                    isLoading = false,
                    error = e.message ?: "Gagal menyimpan servis"
                )
            }
        }
    }
}
