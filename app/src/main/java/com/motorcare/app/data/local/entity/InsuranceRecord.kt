package com.motorcare.app.data.local.entity

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "insurance_records",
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
data class InsuranceRecord(
    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,
    val motorId: Int,
    val companyName: String,
    val policyNumber: String,
    val startDate: Long,
    val endDate: Long,
    val isActive: Boolean = true,
    val amount: Double? = null,
    val notes: String? = null,
    val createdAt: Long = System.currentTimeMillis(),
    val updatedAt: Long = System.currentTimeMillis()
)
