package com.motorcare.app.data.backup

import android.content.ContentValues
import android.content.Context
import android.net.Uri
import android.os.Build
import android.os.Environment
import android.provider.MediaStore
import com.google.gson.Gson
import com.google.gson.GsonBuilder
import com.google.gson.reflect.TypeToken
import com.motorcare.app.BuildConfig
import com.motorcare.app.data.local.database.MotorCareDatabase
import com.motorcare.app.data.local.entity.*
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.*
import java.text.SimpleDateFormat
import java.util.*
import java.util.zip.GZIPInputStream
import java.util.zip.GZIPOutputStream

data class BackupData(
    val metadata: BackupMetadata,
    val motors: List<Motor>,
    val serviceRecords: List<ServiceRecord>,
    val serviceItems: List<ServiceItem>,
    val fuelRecords: List<FuelRecord>,
    val serviceSchedules: List<ServiceSchedule>,
    val taxRecords: List<TaxRecord>,
    val insuranceRecords: List<InsuranceRecord>
)

class BackupService(
    private val context: Context,
    private val database: MotorCareDatabase
) {
    private val gson: Gson = GsonBuilder().setPrettyPrinting().create()

    companion object {
        private const val MAX_AUTO_BACKUPS = 5
        private const val AUTO_BACKUP_DIR = "auto_backup"
    }

    /**
     * Export all database data to JSON file in Downloads folder
     */
    suspend fun exportData(compress: Boolean = false): Result<String> = withContext(Dispatchers.IO) {
        try {
            val backupData = collectAllData()
            val jsonString = gson.toJson(backupData)

            val timestamp = SimpleDateFormat("yyyyMMdd_HHmmss", Locale.getDefault())
                .format(Date())
            val fileName = "MotorCare_Backup_$timestamp${if (compress) ".json.gz" else ".json"}"

            val uri = saveToDownloads(fileName, jsonString, compress)
            Result.success(fileName)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    /**
     * Export to internal storage (for auto-backup)
     */
    suspend fun exportToInternal(): Result<File> = withContext(Dispatchers.IO) {
        try {
            val backupData = collectAllData()
            val jsonString = gson.toJson(backupData)

            val backupDir = File(context.filesDir, AUTO_BACKUP_DIR)
            if (!backupDir.exists()) backupDir.mkdirs()

            // Rotate old backups
            rotateBackups(backupDir)

            val timestamp = SimpleDateFormat("yyyyMMdd_HHmmss", Locale.getDefault())
                .format(Date())
            val file = File(backupDir, "MotorCare_AutoBackup_$timestamp.json")
            file.writeText(jsonString)

            Result.success(file)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    /**
     * Import data from JSON file
     */
    suspend fun importData(
        uri: Uri,
        mode: ImportMode,
        onProgress: (Int) -> Unit = {}
    ): Result<BackupMetadata> = withContext(Dispatchers.IO) {
        try {
            val jsonString = readFromUri(uri)
            val backupData = parseBackupData(jsonString)

            onProgress(20)

            // Validate
            if (backupData.metadata.version.isBlank()) {
                return@withContext Result.failure(Exception("Invalid backup file format"))
            }

            onProgress(40)

            // Import within transaction for rollback support
            database.runInTransaction {
                if (mode == ImportMode.REPLACE) {
                    // Clear all tables
                    database.insuranceRecordDao().let { dao ->
                        backupData.insuranceRecords.forEach { /* handled by cascade */ }
                    }
                    // Room will cascade deletes through foreign keys
                    backupData.motors.forEach { motor ->
                        // Using raw clearing approach
                    }
                    clearAllTables()
                }

                onProgress(60)

                // Insert data
                importAllData(backupData, mode)
            }

            onProgress(100)

            Result.success(backupData.metadata)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    /**
     * Get preview info from backup file before importing
     */
    suspend fun previewBackup(uri: Uri): Result<BackupMetadata> = withContext(Dispatchers.IO) {
        try {
            val jsonString = readFromUri(uri)
            val backupData = parseBackupData(jsonString)
            Result.success(backupData.metadata)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    private suspend fun collectAllData(): BackupData {
        val motors = database.motorDao().getAllMotorsOnce()
        val serviceRecords = database.serviceRecordDao().getAllServicesOnce()
        val serviceItems = database.serviceItemDao().getAllServiceItemsOnce()
        val fuelRecords = database.fuelRecordDao().getAllFuelRecordsOnce()
        val serviceSchedules = database.serviceScheduleDao().getAllSchedulesOnce()
        val taxRecords = database.taxRecordDao().getAllTaxRecordsOnce()
        val insuranceRecords = database.insuranceRecordDao().getAllInsuranceRecordsOnce()

        val metadata = BackupMetadata(
            version = BuildConfig.VERSION_NAME,
            appVersionCode = BuildConfig.VERSION_CODE,
            backupDate = System.currentTimeMillis(),
            totalMotors = motors.size,
            totalServices = serviceRecords.size,
            totalServiceItems = serviceItems.size,
            totalFuelRecords = fuelRecords.size,
            totalSchedules = serviceSchedules.size,
            totalTaxRecords = taxRecords.size,
            totalInsuranceRecords = insuranceRecords.size
        )

        return BackupData(
            metadata = metadata,
            motors = motors,
            serviceRecords = serviceRecords,
            serviceItems = serviceItems,
            fuelRecords = fuelRecords,
            serviceSchedules = serviceSchedules,
            taxRecords = taxRecords,
            insuranceRecords = insuranceRecords
        )
    }

    private fun parseBackupData(jsonString: String): BackupData {
        return gson.fromJson(jsonString, BackupData::class.java)
            ?: throw Exception("Failed to parse backup data")
    }

    private fun clearAllTables() {
        database.openHelper.writableDatabase.apply {
            execSQL("DELETE FROM insurance_records")
            execSQL("DELETE FROM tax_records")
            execSQL("DELETE FROM service_schedules")
            execSQL("DELETE FROM fuel_records")
            execSQL("DELETE FROM service_items")
            execSQL("DELETE FROM service_records")
            execSQL("DELETE FROM motors")
        }
    }

    private suspend fun importAllData(backupData: BackupData, mode: ImportMode) {
        val motorDao = database.motorDao()
        val serviceRecordDao = database.serviceRecordDao()
        val serviceItemDao = database.serviceItemDao()
        val fuelRecordDao = database.fuelRecordDao()
        val scheduleDao = database.serviceScheduleDao()
        val taxDao = database.taxRecordDao()
        val insuranceDao = database.insuranceRecordDao()

        if (mode == ImportMode.REPLACE) {
            // Simple insert
            backupData.motors.forEach { motorDao.insertMotor(it) }
            backupData.serviceRecords.forEach { serviceRecordDao.insertServiceRecord(it) }
            backupData.serviceItems.forEach { serviceItemDao.insertServiceItem(it) }
            backupData.fuelRecords.forEach { fuelRecordDao.insertFuelRecord(it) }
            backupData.serviceSchedules.forEach { scheduleDao.insertSchedule(it) }
            backupData.taxRecords.forEach { taxDao.insertTaxRecord(it) }
            backupData.insuranceRecords.forEach { insuranceDao.insertInsuranceRecord(it) }
        } else {
            // APPEND: get existing IDs to avoid duplicates
            val existingMotorIds = motorDao.getAllMotorsOnce().map { it.id }.toSet()
            val existingServiceIds = serviceRecordDao.getAllServicesOnce().map { it.id }.toSet()
            val existingFuelIds = fuelRecordDao.getAllFuelRecordsOnce().map { it.id }.toSet()

            backupData.motors.filter { it.id !in existingMotorIds }.forEach {
                motorDao.insertMotor(it)
            }
            backupData.serviceRecords.filter { it.id !in existingServiceIds }.forEach {
                serviceRecordDao.insertServiceRecord(it)
            }
            backupData.serviceItems.forEach { serviceItemDao.insertServiceItem(it) }
            backupData.fuelRecords.filter { it.id !in existingFuelIds }.forEach {
                fuelRecordDao.insertFuelRecord(it)
            }
            backupData.serviceSchedules.forEach { scheduleDao.insertSchedule(it) }
            backupData.taxRecords.forEach { taxDao.insertTaxRecord(it) }
            backupData.insuranceRecords.forEach { insuranceDao.insertInsuranceRecord(it) }
        }
    }

    private fun saveToDownloads(fileName: String, content: String, compress: Boolean): Uri {
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            val contentValues = ContentValues().apply {
                put(MediaStore.Downloads.DISPLAY_NAME, fileName)
                put(MediaStore.Downloads.MIME_TYPE, if (compress) "application/gzip" else "application/json")
                put(MediaStore.Downloads.IS_PENDING, 1)
            }
            val resolver = context.contentResolver
            val uri = resolver.insert(MediaStore.Downloads.EXTERNAL_CONTENT_URI, contentValues)!!

            resolver.openOutputStream(uri)!!.use { output ->
                if (compress) {
                    GZIPOutputStream(output).use { gzip ->
                        gzip.write(content.toByteArray(Charsets.UTF_8))
                    }
                } else {
                    output.write(content.toByteArray(Charsets.UTF_8))
                }
            }

            contentValues.clear()
            contentValues.put(MediaStore.Downloads.IS_PENDING, 0)
            resolver.update(uri, contentValues, null, null)
            uri
        } else {
            val downloads = Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DOWNLOADS)
            val file = File(downloads, fileName)
            if (compress) {
                GZIPOutputStream(FileOutputStream(file)).use { gzip ->
                    gzip.write(content.toByteArray(Charsets.UTF_8))
                }
            } else {
                file.writeText(content)
            }
            Uri.fromFile(file)
        }
    }

    private fun readFromUri(uri: Uri): String {
        val inputStream = context.contentResolver.openInputStream(uri)
            ?: throw Exception("Cannot open file")

        return try {
            // Try GZIP first
            GZIPInputStream(inputStream).bufferedReader().use { it.readText() }
        } catch (e: Exception) {
            // Not compressed, read as plain text
            context.contentResolver.openInputStream(uri)!!.bufferedReader().use { it.readText() }
        }
    }

    private fun rotateBackups(backupDir: File) {
        val backups = backupDir.listFiles()
            ?.filter { it.name.endsWith(".json") }
            ?.sortedByDescending { it.lastModified() }
            ?: return

        if (backups.size >= MAX_AUTO_BACKUPS) {
            backups.drop(MAX_AUTO_BACKUPS - 1).forEach { it.delete() }
        }
    }
}
