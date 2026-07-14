package com.motorcare.app.data.local.entity

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "fuel_records",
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
data class FuelRecord(
    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,
    val motorId: Int,
    val date: Long,
    val odometer: Int,
    val liters: Double,
    val pricePerLiter: Double,
    val totalCost: Double,
    val fuelType: String = "Pertalite",
    val notes: String? = null,
    val createdAt: Long = System.currentTimeMillis()
)
