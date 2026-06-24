package com.carbata.app.data.repository

import com.carbata.app.data.local.dao.DriverDao
import com.carbata.app.data.local.entity.DriverEntity
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class DriverRepository @Inject constructor(private val dao: DriverDao) {
    fun getAllDrivers(): Flow<List<DriverEntity>> = dao.getAllDrivers()
    fun getAvailableDrivers(): Flow<List<DriverEntity>> = dao.getAvailableDrivers()
    fun searchDrivers(query: String): Flow<List<DriverEntity>> = dao.searchDrivers(query)
    fun getDriversByStatus(status: String): Flow<List<DriverEntity>> = dao.getDriversByStatus(status)
    suspend fun getDriverById(id: Long): DriverEntity? = dao.getDriverById(id)
    suspend fun getTotalCount(): Int = dao.getTotalCount()
    suspend fun insertDriver(driver: DriverEntity): Long = dao.insertDriver(driver)
    suspend fun updateDriver(driver: DriverEntity) = dao.updateDriver(driver)
    suspend fun deleteDriver(driver: DriverEntity) = dao.deleteDriver(driver)
    suspend fun updateStatus(id: Long, status: String) = dao.updateStatus(id, status)
}
