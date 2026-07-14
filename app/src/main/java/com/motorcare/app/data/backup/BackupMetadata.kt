package com.motorcare.app.data.backup

data class BackupMetadata(
    val version: String,
    val appVersionCode: Int,
    val backupDate: Long,
    val totalMotors: Int,
    val totalServices: Int,
    val totalServiceItems: Int,
    val totalFuelRecords: Int,
    val totalSchedules: Int,
    val totalTaxRecords: Int,
    val totalInsuranceRecords: Int
)
