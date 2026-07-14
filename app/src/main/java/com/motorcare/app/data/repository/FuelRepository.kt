package com.motorcare.app.data.repository

import com.motorcare.app.data.local.dao.FuelRecordDao
import com.motorcare.app.data.local.entity.FuelRecord
import kotlinx.coroutines.flow.Flow

class FuelRepository(private val fuelRecordDao: FuelRecordDao) {

    fun getFuelByMotor(motorId: Int): Flow<List<FuelRecord>> =
        fuelRecordDao.getFuelByMotor(motorId)

    fun getRecentFuelRecords(motorId: Int, limit: Int = 10): Flow<List<FuelRecord>> =
        fuelRecordDao.getRecentFuelRecords(motorId, limit)

    suspend fun getFuelById(id: Int): FuelRecord? = fuelRecordDao.getFuelById(id)

    suspend fun getTotalLiters(motorId: Int): Double? = fuelRecordDao.getTotalLiters(motorId)

    suspend fun getTotalFuelCost(motorId: Int): Double? = fuelRecordDao.getTotalFuelCost(motorId)

    fun getFuelByDateRange(motorId: Int, startDate: Long, endDate: Long): Flow<List<FuelRecord>> =
        fuelRecordDao.getFuelByDateRange(motorId, startDate, endDate)

    suspend fun getAverageLiters(motorId: Int): Double? = fuelRecordDao.getAverageLiters(motorId)

    suspend fun insertFuelRecord(fuelRecord: FuelRecord): Long =
        fuelRecordDao.insertFuelRecord(fuelRecord)

    suspend fun updateFuelRecord(fuelRecord: FuelRecord) =
        fuelRecordDao.updateFuelRecord(fuelRecord)

    suspend fun deleteFuelRecord(fuelRecord: FuelRecord) = fuelRecordDao.deleteFuelRecord(fuelRecord)

    suspend fun getFuelCount(motorId: Int): Int = fuelRecordDao.getFuelCount(motorId)

    suspend fun getAllFuelRecordsOnce(): List<FuelRecord> = fuelRecordDao.getAllFuelRecordsOnce()
}
