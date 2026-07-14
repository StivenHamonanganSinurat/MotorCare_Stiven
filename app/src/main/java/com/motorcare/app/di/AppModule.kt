package com.motorcare.app.di

import com.motorcare.app.data.backup.BackupService
import com.motorcare.app.data.local.database.MotorCareDatabase
import com.motorcare.app.data.repository.*
import com.motorcare.app.ui.dashboard.DashboardViewModel
import com.motorcare.app.ui.fuel.AddFuelViewModel
import com.motorcare.app.ui.fuel.FuelMonitorViewModel
import com.motorcare.app.ui.motor.AddEditMotorViewModel
import com.motorcare.app.ui.motor.MotorListViewModel
import com.motorcare.app.ui.motordata.MotorDataViewModel
import com.motorcare.app.ui.schedule.AddScheduleViewModel
import com.motorcare.app.ui.schedule.ServiceScheduleViewModel
import com.motorcare.app.ui.service.AddServiceViewModel
import com.motorcare.app.ui.service.ServiceHistoryViewModel
import com.motorcare.app.ui.settings.SettingsViewModel
import com.motorcare.app.util.PreferenceManager
import org.koin.android.ext.koin.androidContext
import org.koin.androidx.viewmodel.dsl.viewModel
import org.koin.dsl.module

val databaseModule = module {
    single { MotorCareDatabase.create(androidContext()) }
    single { get<MotorCareDatabase>().motorDao() }
    single { get<MotorCareDatabase>().serviceRecordDao() }
    single { get<MotorCareDatabase>().serviceItemDao() }
    single { get<MotorCareDatabase>().fuelRecordDao() }
    single { get<MotorCareDatabase>().serviceScheduleDao() }
    single { get<MotorCareDatabase>().taxRecordDao() }
    single { get<MotorCareDatabase>().insuranceRecordDao() }
}

val repositoryModule = module {
    single { MotorRepository(get()) }
    single { ServiceRepository(get(), get()) }
    single { FuelRepository(get()) }
    single { ScheduleRepository(get()) }
    single { TaxInsuranceRepository(get(), get()) }
}

val serviceModule = module {
    single { BackupService(androidContext(), get()) }
    single { PreferenceManager(androidContext()) }
}

val viewModelModule = module {
    viewModel { MotorListViewModel(get(), get()) }
    viewModel { AddEditMotorViewModel(get()) }
    viewModel { (motorId: Int) -> DashboardViewModel(get(), get(), get(), get(), get(), motorId) }
    viewModel { (motorId: Int) -> ServiceHistoryViewModel(get(), motorId) }
    viewModel { (motorId: Int) -> AddServiceViewModel(get(), motorId) }
    viewModel { (motorId: Int) -> FuelMonitorViewModel(get(), motorId) }
    viewModel { AddFuelViewModel(get()) }
    viewModel { (motorId: Int) -> ServiceScheduleViewModel(get(), motorId) }
    viewModel { AddScheduleViewModel(get()) }
    viewModel { (motorId: Int) -> MotorDataViewModel(get(), get(), motorId) }
    viewModel { SettingsViewModel(get(), get()) }
}

val appModules = listOf(
    databaseModule,
    repositoryModule,
    serviceModule,
    viewModelModule
)
