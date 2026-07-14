package com.motorcare.app.data.repository

import com.motorcare.app.data.local.dao.InsuranceRecordDao
import com.motorcare.app.data.local.dao.TaxRecordDao
import com.motorcare.app.data.local.entity.InsuranceRecord
import com.motorcare.app.data.local.entity.TaxRecord
import kotlinx.coroutines.flow.Flow

class TaxInsuranceRepository(
    private val taxRecordDao: TaxRecordDao,
    private val insuranceRecordDao: InsuranceRecordDao
) {

    // Tax
    fun getTaxByMotor(motorId: Int): Flow<List<TaxRecord>> =
        taxRecordDao.getTaxByMotor(motorId)

    fun getUnpaidTaxByMotor(motorId: Int): Flow<List<TaxRecord>> =
        taxRecordDao.getUnpaidTaxByMotor(motorId)

    suspend fun getTaxById(id: Int): TaxRecord? = taxRecordDao.getTaxById(id)

    suspend fun getUpcomingTaxRecords(dueDate: Long): List<TaxRecord> =
        taxRecordDao.getUpcomingTaxRecords(dueDate)

    suspend fun insertTaxRecord(taxRecord: TaxRecord): Long =
        taxRecordDao.insertTaxRecord(taxRecord)

    suspend fun updateTaxRecord(taxRecord: TaxRecord) = taxRecordDao.updateTaxRecord(taxRecord)

    suspend fun deleteTaxRecord(taxRecord: TaxRecord) = taxRecordDao.deleteTaxRecord(taxRecord)

    suspend fun getAllTaxRecordsOnce(): List<TaxRecord> = taxRecordDao.getAllTaxRecordsOnce()

    // Insurance
    fun getInsuranceByMotor(motorId: Int): Flow<List<InsuranceRecord>> =
        insuranceRecordDao.getInsuranceByMotor(motorId)

    fun getActiveInsurance(motorId: Int): Flow<List<InsuranceRecord>> =
        insuranceRecordDao.getActiveInsurance(motorId)

    suspend fun getInsuranceById(id: Int): InsuranceRecord? =
        insuranceRecordDao.getInsuranceById(id)

    suspend fun insertInsuranceRecord(insuranceRecord: InsuranceRecord): Long =
        insuranceRecordDao.insertInsuranceRecord(insuranceRecord)

    suspend fun updateInsuranceRecord(insuranceRecord: InsuranceRecord) =
        insuranceRecordDao.updateInsuranceRecord(insuranceRecord)

    suspend fun deleteInsuranceRecord(insuranceRecord: InsuranceRecord) =
        insuranceRecordDao.deleteInsuranceRecord(insuranceRecord)

    suspend fun getAllInsuranceRecordsOnce(): List<InsuranceRecord> =
        insuranceRecordDao.getAllInsuranceRecordsOnce()
}
