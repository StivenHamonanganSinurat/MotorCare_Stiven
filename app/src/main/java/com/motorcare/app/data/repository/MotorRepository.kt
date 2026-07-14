package com.motorcare.app.data.repository

import com.motorcare.app.data.local.dao.MotorDao
import com.motorcare.app.data.local.entity.Motor
import kotlinx.coroutines.flow.Flow

class MotorRepository(private val motorDao: MotorDao) {

    fun getAllMotors(): Flow<List<Motor>> = motorDao.getAllMotors()

    fun getMotorById(id: Int): Flow<Motor?> = motorDao.getMotorById(id)

    suspend fun getMotorByIdOnce(id: Int): Motor? = motorDao.getMotorByIdOnce(id)

    suspend fun insertMotor(motor: Motor): Long = motorDao.insertMotor(motor)

    suspend fun updateMotor(motor: Motor) = motorDao.updateMotor(motor)

    suspend fun deleteMotor(motor: Motor) = motorDao.deleteMotor(motor)

    suspend fun getMotorCount(): Int = motorDao.getMotorCount()

    suspend fun getAllMotorsOnce(): List<Motor> = motorDao.getAllMotorsOnce()
}
