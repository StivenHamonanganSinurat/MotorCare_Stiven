package com.motorcare.app.data.local.dao

import androidx.room.*
import com.motorcare.app.data.local.entity.ServiceRecord
import kotlinx.coroutines.flow.Flow

@Dao
interface ServiceRecordDao {

    @Query("SELECT * FROM service_records WHERE motorId = :motorId ORDER BY serviceDate DESC")
    fun getServicesByMotor(motorId: Int): Flow<List<ServiceRecord>>

    @Query("SELECT * FROM service_records WHERE id = :id")
    suspend fun getServiceById(id: Int): ServiceRecord?

    @Query("SELECT * FROM service_records WHERE motorId = :motorId ORDER BY serviceDate DESC LIMIT :limit")
    fun getRecentServices(motorId: Int, limit: Int = 5): Flow<List<ServiceRecord>>

    @Query("SELECT COUNT(*) FROM service_records WHERE motorId = :motorId")
    suspend fun getServiceCount(motorId: Int): Int

    @Query("SELECT SUM(totalCost) FROM service_records WHERE motorId = :motorId")
    suspend fun getTotalServiceCost(motorId: Int): Double?

    @Query("SELECT MAX(odometer) FROM service_records WHERE motorId = :motorId")
    suspend fun getLastOdometer(motorId: Int): Int?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertServiceRecord(serviceRecord: ServiceRecord): Long

    @Update
    suspend fun updateServiceRecord(serviceRecord: ServiceRecord)

    @Delete
    suspend fun deleteServiceRecord(serviceRecord: ServiceRecord)

    @Query("SELECT * FROM service_records")
    suspend fun getAllServicesOnce(): List<ServiceRecord>

    @Query("DELETE FROM service_records WHERE motorId = :motorId")
    suspend fun deleteAllServicesByMotor(motorId: Int)
}
