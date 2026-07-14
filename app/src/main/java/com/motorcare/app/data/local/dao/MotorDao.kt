package com.motorcare.app.data.local.dao

import androidx.room.*
import com.motorcare.app.data.local.entity.Motor
import kotlinx.coroutines.flow.Flow

@Dao
interface MotorDao {

    @Query("SELECT * FROM motors ORDER BY createdAt DESC")
    fun getAllMotors(): Flow<List<Motor>>

    @Query("SELECT * FROM motors WHERE id = :id")
    fun getMotorById(id: Int): Flow<Motor?>

    @Query("SELECT * FROM motors WHERE id = :id")
    suspend fun getMotorByIdOnce(id: Int): Motor?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertMotor(motor: Motor): Long

    @Update
    suspend fun updateMotor(motor: Motor)

    @Delete
    suspend fun deleteMotor(motor: Motor)

    @Query("SELECT COUNT(*) FROM motors")
    suspend fun getMotorCount(): Int

    @Query("SELECT * FROM motors")
    suspend fun getAllMotorsOnce(): List<Motor>
}
