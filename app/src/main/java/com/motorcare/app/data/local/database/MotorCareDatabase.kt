package com.motorcare.app.data.local.database

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase
import com.motorcare.app.data.local.dao.*
import com.motorcare.app.data.local.entity.*

@Database(
    entities = [
        Motor::class,
        ServiceRecord::class,
        ServiceItem::class,
        FuelRecord::class,
        ServiceSchedule::class,
        TaxRecord::class,
        InsuranceRecord::class
    ],
    version = 1,
    exportSchema = true
)
abstract class MotorCareDatabase : RoomDatabase() {

    abstract fun motorDao(): MotorDao
    abstract fun serviceRecordDao(): ServiceRecordDao
    abstract fun serviceItemDao(): ServiceItemDao
    abstract fun fuelRecordDao(): FuelRecordDao
    abstract fun serviceScheduleDao(): ServiceScheduleDao
    abstract fun taxRecordDao(): TaxRecordDao
    abstract fun insuranceRecordDao(): InsuranceRecordDao

    companion object {
        const val DATABASE_NAME = "motorcare.db"

        // Future migrations can be added here
        // val MIGRATION_1_2 = object : Migration(1, 2) {
        //     override fun migrate(database: SupportSQLiteDatabase) {
        //         // Migration SQL
        //     }
        // }

        fun create(context: Context): MotorCareDatabase {
            return Room.databaseBuilder(
                context.applicationContext,
                MotorCareDatabase::class.java,
                DATABASE_NAME
            )
                // Add migrations here as the app evolves
                // .addMigrations(MIGRATION_1_2)
                .fallbackToDestructiveMigrationOnDowngrade()
                .build()
        }
    }
}
