package com.motorcare.app.data.local.dao

import androidx.room.*
import com.motorcare.app.data.local.entity.ServiceItem
import kotlinx.coroutines.flow.Flow

@Dao
interface ServiceItemDao {

    @Query("SELECT * FROM service_items WHERE serviceRecordId = :serviceRecordId ORDER BY id ASC")
    fun getItemsByServiceRecord(serviceRecordId: Int): Flow<List<ServiceItem>>

    @Query("SELECT * FROM service_items WHERE serviceRecordId = :serviceRecordId ORDER BY id ASC")
    suspend fun getItemsByServiceRecordOnce(serviceRecordId: Int): List<ServiceItem>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertServiceItem(serviceItem: ServiceItem): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(items: List<ServiceItem>)

    @Update
    suspend fun updateServiceItem(serviceItem: ServiceItem)

    @Delete
    suspend fun deleteServiceItem(serviceItem: ServiceItem)

    @Query("DELETE FROM service_items WHERE serviceRecordId = :serviceRecordId")
    suspend fun deleteAllItemsByServiceRecord(serviceRecordId: Int)

    @Query("SELECT * FROM service_items")
    suspend fun getAllServiceItemsOnce(): List<ServiceItem>
}
