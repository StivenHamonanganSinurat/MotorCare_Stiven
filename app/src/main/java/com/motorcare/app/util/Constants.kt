package com.motorcare.app.util

object Constants {
    // Notification channels
    const val CHANNEL_SERVICE_REMINDER = "channel_service_reminder"
    const val CHANNEL_TAX_REMINDER = "channel_tax_reminder"
    const val CHANNEL_BACKUP = "channel_backup"

    // Notification IDs
    const val NOTIF_ID_SERVICE_REMINDER = 1001
    const val NOTIF_ID_TAX_REMINDER = 1002
    const val NOTIF_ID_BACKUP = 1003

    // WorkManager tags
    const val WORK_TAG_AUTO_BACKUP = "work_auto_backup"
    const val WORK_TAG_TAX_REMINDER = "work_tax_reminder"
    const val WORK_TAG_SERVICE_REMINDER = "work_service_reminder"

    // Intent extras
    const val EXTRA_MOTOR_ID = "extra_motor_id"
    const val EXTRA_SERVICE_ID = "extra_service_id"
    const val EXTRA_FUEL_ID = "extra_fuel_id"
    const val EXTRA_SCHEDULE_ID = "extra_schedule_id"
    const val EXTRA_TAX_ID = "extra_tax_id"
    const val EXTRA_INSURANCE_ID = "extra_insurance_id"
    const val EXTRA_IS_EDIT = "extra_is_edit"

    // Request codes
    const val REQUEST_CAMERA = 100
    const val REQUEST_GALLERY = 101
    const val REQUEST_BACKUP_FILE = 102

    // Photo directory
    const val PHOTO_DIR = "photos"

    // Fuel types
    val FUEL_TYPES = listOf("Pertalite", "Pertamax", "Pertamax Turbo", "Dexlite", "Pertamina Dex", "Shell V-Power", "Solar")

    // Motor types
    val MOTOR_TYPES = listOf("Matic", "Sport", "Bebek", "Trail", "Adventure", "Cruiser")

    // Tax types
    val TAX_TYPES = mapOf(
        "yearly" to "Pajak Tahunan",
        "fiveYear" to "Pajak 5 Tahunan",
        "stnk" to "Perpanjang STNK"
    )

    // Service interval types
    const val INTERVAL_KM = "km"
    const val INTERVAL_MONTH = "month"
}
