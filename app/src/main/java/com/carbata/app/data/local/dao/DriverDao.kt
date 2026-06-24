package com.carbata.app.data.local.dao

import androidx.room.*
import com.carbata.app.data.local.entity.DriverEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface DriverDao {
    @Query("SELECT * FROM drivers WHERE companyId = :companyId ORDER BY name ASC")
    fun getAllDrivers(companyId: Long = 1): Flow<List<DriverEntity>>

    @Query("SELECT * FROM drivers WHERE companyId = :companyId AND status = :status ORDER BY name ASC")
    fun getDriversByStatus(status: String, companyId: Long = 1): Flow<List<DriverEntity>>

    @Query("SELECT * FROM drivers WHERE id = :id")
    suspend fun getDriverById(id: Long): DriverEntity?

    @Query("SELECT * FROM drivers WHERE companyId = :companyId AND status = 'Available' ORDER BY rating DESC")
    fun getAvailableDrivers(companyId: Long = 1): Flow<List<DriverEntity>>

    @Query("SELECT COUNT(*) FROM drivers WHERE companyId = :companyId")
    suspend fun getTotalCount(companyId: Long = 1): Int

    @Query("SELECT * FROM drivers WHERE companyId = :companyId AND (name LIKE '%' || :query || '%' OR mobileNumber LIKE '%' || :query || '%')")
    fun searchDrivers(query: String, companyId: Long = 1): Flow<List<DriverEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertDriver(driver: DriverEntity): Long

    @Update
    suspend fun updateDriver(driver: DriverEntity)

    @Delete
    suspend fun deleteDriver(driver: DriverEntity)

    @Query("UPDATE drivers SET status = :status WHERE id = :id")
    suspend fun updateStatus(id: Long, status: String)

    @Query("UPDATE drivers SET totalTrips = totalTrips + 1, totalRevenue = totalRevenue + :amount WHERE id = :id")
    suspend fun incrementTripStats(id: Long, amount: Double)
}
