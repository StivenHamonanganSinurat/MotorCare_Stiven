package com.motorcare.app.data.local.entity

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "tax_records",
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
data class TaxRecord(
    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,
    val motorId: Int,
    val taxType: String, // "yearly", "fiveYear", "stnk"
    val dueDate: Long,
    val paidDate: Long? = null,
    val isPaid: Boolean = false,
    val amount: Double? = null,
    val notes: String? = null,
    val createdAt: Long = System.currentTimeMillis(),
    val updatedAt: Long = System.currentTimeMillis()
)
