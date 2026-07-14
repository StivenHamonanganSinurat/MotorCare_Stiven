package com.motorcare.app.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "motors")
data class Motor(
    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,
    val name: String,
    val brand: String,
    val model: String,
    val year: Int,
    val color: String,
    val plateNumber: String,
    val chassisNumber: String,
    val engineNumber: String,
    val type: String,
    val photoPath: String? = null,
    val odometer: Int = 0,
    val fuelType: String = "Pertalite",
    val tankCapacity: Double = 4.0,
    val tirePressureFront: Double? = null,
    val tirePressureRear: Double? = null,
    val recommendedOil: String? = null,
    val purchaseDate: Long? = null,
    val purchasePrice: Double? = null,
    val createdAt: Long = System.currentTimeMillis(),
    val updatedAt: Long = System.currentTimeMillis()
)
