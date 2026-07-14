package com.motorcare.app.ui.dashboard

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.motorcare.app.data.local.entity.*
import com.motorcare.app.data.repository.*
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

data class DashboardUiState(
    val motor: Motor? = null,
    val totalServiceCost: Double = 0.0,
    val totalFuelCost: Double = 0.0,
    val serviceCount: Int = 0,
    val fuelCount: Int = 0,
    val recentServices: List<ServiceRecord> = emptyList(),
    val upcomingSchedules: List<ServiceSchedule> = emptyList(),
    val unpaidTaxCount: Int = 0,
    val isLoading: Boolean = true,
    val error: String? = null
)

class DashboardViewModel(
    private val motorRepository: MotorRepository,
    private val serviceRepository: ServiceRepository,
    private val fuelRepository: FuelRepository,
    private val scheduleRepository: ScheduleRepository,
    private val taxInsuranceRepository: TaxInsuranceRepository,
    private val motorId: Int
) : ViewModel() {

    private val _uiState = MutableStateFlow(DashboardUiState(isLoading = true))
    val uiState: StateFlow<DashboardUiState> = _uiState.asStateFlow()

    init {
        if (motorId > 0) loadDashboard()
    }

    private fun loadDashboard() {
        viewModelScope.launch {
            combine(
                motorRepository.getMotorById(motorId),
                serviceRepository.getRecentServices(motorId, 3),
                scheduleRepository.getActiveSchedules(motorId)
            ) { motor, recentServices, schedules ->
                Triple(motor, recentServices, schedules)
            }.catch { e ->
                _uiState.value = _uiState.value.copy(isLoading = false, error = e.message)
            }.collect { (motor, recentServices, schedules) ->
                // Load summary stats
                val totalService = serviceRepository.getTotalServiceCost(motorId) ?: 0.0
                val totalFuel = fuelRepository.getTotalFuelCost(motorId) ?: 0.0
                val serviceCount = serviceRepository.getServiceCount(motorId)
                val fuelCount = fuelRepository.getFuelCount(motorId)

                // Filter upcoming due schedules
                val upcomingSchedules = schedules.filter { schedule ->
                    schedule.nextDueDate?.let { it <= System.currentTimeMillis() + 7 * 24 * 60 * 60 * 1000L } ?: false
                }

                _uiState.value = DashboardUiState(
                    motor = motor,
                    totalServiceCost = totalService,
                    totalFuelCost = totalFuel,
                    serviceCount = serviceCount,
                    fuelCount = fuelCount,
                    recentServices = recentServices,
                    upcomingSchedules = upcomingSchedules,
                    isLoading = false
                )
            }
        }
    }

    fun refresh() {
        _uiState.value = _uiState.value.copy(isLoading = true)
        loadDashboard()
    }
}
