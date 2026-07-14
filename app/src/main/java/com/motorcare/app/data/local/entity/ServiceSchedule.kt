package com.motorcare.app.data.local.entity

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "service_schedules",
    foreignKeys = [
        ForeignKey(
            entity = Motor::class,
            parentColumns = ["id"],
            childColumns = ["motorId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index("motorId")]
)
data class ServiceSchedule(
    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,
    val motorId: Int,
    val itemName: String,
    val intervalType: String, // "km" or "month"
    val intervalValue: Int,
    val lastServiceOdometer: Int? = null,
    val lastServiceDate: Long? = null,
    val isActive: Boolean = true,
    val nextDueOdometer: Int? = null,
    val nextDueDate: Long? = null,
    val createdAt: Long = System.currentTimeMillis(),
    val updatedAt: Long = System.currentTimeMillis()
)
