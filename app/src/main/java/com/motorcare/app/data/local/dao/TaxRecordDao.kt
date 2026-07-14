package com.motorcare.app.data.local.dao

import androidx.room.*
import com.motorcare.app.data.local.entity.TaxRecord
import kotlinx.coroutines.flow.Flow

@Dao
interface TaxRecordDao {

    @Query("SELECT * FROM tax_records WHERE motorId = :motorId ORDER BY dueDate DESC")
    fun getTaxByMotor(motorId: Int): Flow<List<TaxRecord>>

    @Query("SELECT * FROM tax_records WHERE motorId = :motorId AND isPaid = 0 ORDER BY dueDate ASC")
    fun getUnpaidTaxByMotor(motorId: Int): Flow<List<TaxRecord>>

    @Query("SELECT * FROM tax_records WHERE id = :id")
    suspend fun getTaxById(id: Int): TaxRecord?

    @Query("SELECT * FROM tax_records WHERE dueDate <= :dueDate AND isPaid = 0")
    suspend fun getUpcomingTaxRecords(dueDate: Long): List<TaxRecord>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertTaxRecord(taxRecord: TaxRecord): Long

    @Update
    suspend fun updateTaxRecord(taxRecord: TaxRecord)

    @Delete
    suspend fun deleteTaxRecord(taxRecord: TaxRecord)

    @Query("SELECT * FROM tax_records")
    suspend fun getAllTaxRecordsOnce(): List<TaxRecord>
}
