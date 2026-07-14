package com.motorcare.app.data.local.dao

import androidx.room.*
import com.motorcare.app.data.local.entity.InsuranceRecord
import kotlinx.coroutines.flow.Flow

@Dao
interface InsuranceRecordDao {

    @Query("SELECT * FROM insurance_records WHERE motorId = :motorId ORDER BY endDate DESC")
    fun getInsuranceByMotor(motorId: Int): Flow<List<InsuranceRecord>>

    @Query("SELECT * FROM insurance_records WHERE motorId = :motorId AND isActive = 1")
    fun getActiveInsurance(motorId: Int): Flow<List<InsuranceRecord>>

    @Query("SELECT * FROM insurance_records WHERE id = :id")
    suspend fun getInsuranceById(id: Int): InsuranceRecord?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertInsuranceRecord(insuranceRecord: InsuranceRecord): Long

    @Update
    suspend fun updateInsuranceRecord(insuranceRecord: InsuranceRecord)

    @Delete
    suspend fun deleteInsuranceRecord(insuranceRecord: InsuranceRecord)

    @Query("SELECT * FROM insurance_records")
    suspend fun getAllInsuranceRecordsOnce(): List<InsuranceRecord>
}
