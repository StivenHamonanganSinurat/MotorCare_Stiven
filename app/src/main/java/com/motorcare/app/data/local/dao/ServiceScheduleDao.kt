package com.motorcare.app.data.local.dao

import androidx.room.*
import com.motorcare.app.data.local.entity.ServiceSchedule
import kotlinx.coroutines.flow.Flow

@Dao
interface ServiceScheduleDao {

    @Query("SELECT * FROM service_schedules WHERE motorId = :motorId ORDER BY isActive DESC, itemName ASC")
    fun getSchedulesByMotor(motorId: Int): Flow<List<ServiceSchedule>>

    @Query("SELECT * FROM service_schedules WHERE motorId = :motorId AND isActive = 1")
    fun getActiveSchedules(motorId: Int): Flow<List<ServiceSchedule>>

    @Query("SELECT * FROM service_schedules WHERE id = :id")
    suspend fun getScheduleById(id: Int): ServiceSchedule?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSchedule(schedule: ServiceSchedule): Long

    @Update
    suspend fun updateSchedule(schedule: ServiceSchedule)

    @Delete
    suspend fun deleteSchedule(schedule: ServiceSchedule)

    @Query("SELECT * FROM service_schedules")
    suspend fun getAllSchedulesOnce(): List<ServiceSchedule>

    @Query("SELECT * FROM service_schedules WHERE isActive = 1")
    suspend fun getAllActiveSchedulesOnce(): List<ServiceSchedule>
}
