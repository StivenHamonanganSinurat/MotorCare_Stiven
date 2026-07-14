package com.motorcare.app.data.local.dao

import androidx.room.*
import com.motorcare.app.data.local.entity.FuelRecord
import kotlinx.coroutines.flow.Flow

@Dao
interface FuelRecordDao {

    @Query("SELECT * FROM fuel_records WHERE motorId = :motorId ORDER BY date DESC")
    fun getFuelByMotor(motorId: Int): Flow<List<FuelRecord>>

    @Query("SELECT * FROM fuel_records WHERE motorId = :motorId ORDER BY date DESC LIMIT :limit")
    fun getRecentFuelRecords(motorId: Int, limit: Int = 10): Flow<List<FuelRecord>>

    @Query("SELECT * FROM fuel_records WHERE id = :id")
    suspend fun getFuelById(id: Int): FuelRecord?

    @Query("SELECT SUM(liters) FROM fuel_records WHERE motorId = :motorId")
    suspend fun getTotalLiters(motorId: Int): Double?

    @Query("SELECT SUM(totalCost) FROM fuel_records WHERE motorId = :motorId")
    suspend fun getTotalFuelCost(motorId: Int): Double?

    @Query("SELECT * FROM fuel_records WHERE motorId = :motorId AND date >= :startDate AND date <= :endDate ORDER BY date DESC")
    fun getFuelByDateRange(motorId: Int, startDate: Long, endDate: Long): Flow<List<FuelRecord>>

    @Query("SELECT AVG(liters) FROM fuel_records WHERE motorId = :motorId")
    suspend fun getAverageLiters(motorId: Int): Double?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertFuelRecord(fuelRecord: FuelRecord): Long

    @Update
    suspend fun updateFuelRecord(fuelRecord: FuelRecord)

    @Delete
    suspend fun deleteFuelRecord(fuelRecord: FuelRecord)

    @Query("SELECT * FROM fuel_records")
    suspend fun getAllFuelRecordsOnce(): List<FuelRecord>

    @Query("SELECT COUNT(*) FROM fuel_records WHERE motorId = :motorId")
    suspend fun getFuelCount(motorId: Int): Int
}
