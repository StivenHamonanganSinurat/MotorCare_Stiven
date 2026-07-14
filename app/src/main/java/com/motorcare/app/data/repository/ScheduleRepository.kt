package com.motorcare.app.data.repository

import com.motorcare.app.data.local.dao.ServiceScheduleDao
import com.motorcare.app.data.local.entity.ServiceSchedule
import kotlinx.coroutines.flow.Flow

class ScheduleRepository(private val serviceScheduleDao: ServiceScheduleDao) {

    fun getSchedulesByMotor(motorId: Int): Flow<List<ServiceSchedule>> =
        serviceScheduleDao.getSchedulesByMotor(motorId)

    fun getActiveSchedules(motorId: Int): Flow<List<ServiceSchedule>> =
        serviceScheduleDao.getActiveSchedules(motorId)

    suspend fun getScheduleById(id: Int): ServiceSchedule? =
        serviceScheduleDao.getScheduleById(id)

    suspend fun insertSchedule(schedule: ServiceSchedule): Long =
        serviceScheduleDao.insertSchedule(schedule)

    suspend fun updateSchedule(schedule: ServiceSchedule) =
        serviceScheduleDao.updateSchedule(schedule)

    suspend fun deleteSchedule(schedule: ServiceSchedule) =
        serviceScheduleDao.deleteSchedule(schedule)

    suspend fun getAllSchedulesOnce(): List<ServiceSchedule> =
        serviceScheduleDao.getAllSchedulesOnce()

    suspend fun getAllActiveSchedulesOnce(): List<ServiceSchedule> =
        serviceScheduleDao.getAllActiveSchedulesOnce()
}
