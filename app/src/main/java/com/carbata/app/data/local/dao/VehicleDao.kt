package com.carbata.app.data.local.dao

import androidx.room.*
import com.carbata.app.data.local.entity.VehicleEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface VehicleDao {
    @Query("SELECT * FROM vehicles WHERE companyId = :companyId ORDER BY id DESC")
    fun getAllVehicles(companyId: Long = 1): Flow<List<VehicleEntity>>

    @Query("SELECT * FROM vehicles WHERE companyId = :companyId AND status = :status ORDER BY id DESC")
    fun getVehiclesByStatus(status: String, companyId: Long = 1): Flow<List<VehicleEntity>>

    @Query("SELECT * FROM vehicles WHERE id = :id")
    suspend fun getVehicleById(id: Long): VehicleEntity?

    @Query("SELECT * FROM vehicles WHERE companyId = :companyId AND status = 'Available' ORDER BY make ASC")
    fun getAvailableVehicles(companyId: Long = 1): Flow<List<VehicleEntity>>

    @Query("SELECT COUNT(*) FROM vehicles WHERE companyId = :companyId")
    suspend fun getTotalCount(companyId: Long = 1): Int

    @Query("SELECT COUNT(*) FROM vehicles WHERE companyId = :companyId AND status = :status")
    suspend fun getCountByStatus(status: String, companyId: Long = 1): Int

    @Query("SELECT SUM(totalRevenue) FROM vehicles WHERE companyId = :companyId")
    suspend fun getTotalRevenue(companyId: Long = 1): Double?

    @Query("SELECT * FROM vehicles WHERE companyId = :companyId AND (make LIKE '%' || :query || '%' OR model LIKE '%' || :query || '%' OR registrationNumber LIKE '%' || :query || '%')")
    fun searchVehicles(query: String, companyId: Long = 1): Flow<List<VehicleEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertVehicle(vehicle: VehicleEntity): Long

    @Update
    suspend fun updateVehicle(vehicle: VehicleEntity)

    @Delete
    suspend fun deleteVehicle(vehicle: VehicleEntity)

    @Query("UPDATE vehicles SET status = :status WHERE id = :id")
    suspend fun updateStatus(id: Long, status: String)

    @Query("UPDATE vehicles SET totalTrips = totalTrips + 1, totalRevenue = totalRevenue + :amount WHERE id = :id")
    suspend fun incrementTripStats(id: Long, amount: Double)
}
