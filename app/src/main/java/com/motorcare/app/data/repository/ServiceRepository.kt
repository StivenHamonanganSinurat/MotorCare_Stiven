package com.motorcare.app.data.repository

import com.motorcare.app.data.local.dao.ServiceItemDao
import com.motorcare.app.data.local.dao.ServiceRecordDao
import com.motorcare.app.data.local.entity.ServiceItem
import com.motorcare.app.data.local.entity.ServiceRecord
import kotlinx.coroutines.flow.Flow

class ServiceRepository(
    private val serviceRecordDao: ServiceRecordDao,
    private val serviceItemDao: ServiceItemDao
) {

    fun getServicesByMotor(motorId: Int): Flow<List<ServiceRecord>> =
        serviceRecordDao.getServicesByMotor(motorId)

    fun getRecentServices(motorId: Int, limit: Int = 5): Flow<List<ServiceRecord>> =
        serviceRecordDao.getRecentServices(motorId, limit)

    suspend fun getServiceById(id: Int): ServiceRecord? = serviceRecordDao.getServiceById(id)

    suspend fun insertServiceRecord(serviceRecord: ServiceRecord): Long =
        serviceRecordDao.insertServiceRecord(serviceRecord)

    suspend fun updateServiceRecord(serviceRecord: ServiceRecord) =
        serviceRecordDao.updateServiceRecord(serviceRecord)

    suspend fun deleteServiceRecord(serviceRecord: ServiceRecord) =
        serviceRecordDao.deleteServiceRecord(serviceRecord)

    suspend fun getServiceCount(motorId: Int): Int = serviceRecordDao.getServiceCount(motorId)

    suspend fun getTotalServiceCost(motorId: Int): Double? =
        serviceRecordDao.getTotalServiceCost(motorId)

    // Service Items
    fun getItemsByServiceRecord(serviceRecordId: Int): Flow<List<ServiceItem>> =
        serviceItemDao.getItemsByServiceRecord(serviceRecordId)

    suspend fun getItemsByServiceRecordOnce(serviceRecordId: Int): List<ServiceItem> =
        serviceItemDao.getItemsByServiceRecordOnce(serviceRecordId)

    suspend fun insertServiceItem(serviceItem: ServiceItem): Long =
        serviceItemDao.insertServiceItem(serviceItem)

    suspend fun insertAllItems(items: List<ServiceItem>) = serviceItemDao.insertAll(items)

    suspend fun deleteAllItemsByServiceRecord(serviceRecordId: Int) =
        serviceItemDao.deleteAllItemsByServiceRecord(serviceRecordId)

    suspend fun getAllServicesOnce(): List<ServiceRecord> = serviceRecordDao.getAllServicesOnce()

    suspend fun getAllServiceItemsOnce(): List<ServiceItem> = serviceItemDao.getAllServiceItemsOnce()
}
