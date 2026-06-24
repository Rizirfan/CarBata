package com.carbata.app.data.repository

import com.carbata.app.data.local.dao.VehicleDao
import com.carbata.app.data.local.entity.VehicleEntity
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class VehicleRepository @Inject constructor(private val dao: VehicleDao) {
    fun getAllVehicles(): Flow<List<VehicleEntity>> = dao.getAllVehicles()
    fun getAvailableVehicles(): Flow<List<VehicleEntity>> = dao.getAvailableVehicles()
    fun searchVehicles(query: String): Flow<List<VehicleEntity>> = dao.searchVehicles(query)
    fun getVehiclesByStatus(status: String): Flow<List<VehicleEntity>> = dao.getVehiclesByStatus(status)
    suspend fun getVehicleById(id: Long): VehicleEntity? = dao.getVehicleById(id)
    suspend fun getTotalCount(): Int = dao.getTotalCount()
    suspend fun getCountByStatus(status: String): Int = dao.getCountByStatus(status)
    suspend fun getTotalRevenue(): Double = dao.getTotalRevenue() ?: 0.0
    suspend fun insertVehicle(vehicle: VehicleEntity): Long = dao.insertVehicle(vehicle)
    suspend fun updateVehicle(vehicle: VehicleEntity) = dao.updateVehicle(vehicle)
    suspend fun deleteVehicle(vehicle: VehicleEntity) = dao.deleteVehicle(vehicle)
    suspend fun updateStatus(id: Long, status: String) = dao.updateStatus(id, status)
}
