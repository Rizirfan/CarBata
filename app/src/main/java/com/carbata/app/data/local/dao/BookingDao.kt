package com.carbata.app.data.local.dao

import androidx.room.*
import com.carbata.app.data.local.entity.BookingEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface BookingDao {
    @Query("SELECT * FROM bookings WHERE companyId = :companyId ORDER BY id DESC")
    fun getAllBookings(companyId: Long = 1): Flow<List<BookingEntity>>

    @Query("SELECT * FROM bookings WHERE companyId = :companyId AND status = :status ORDER BY id DESC")
    fun getBookingsByStatus(status: String, companyId: Long = 1): Flow<List<BookingEntity>>

    @Query("SELECT * FROM bookings WHERE id = :id")
    suspend fun getBookingById(id: Long): BookingEntity?

    @Query("SELECT * FROM bookings WHERE vehicleId = :vehicleId ORDER BY id DESC LIMIT 10")
    fun getBookingsForVehicle(vehicleId: Long): Flow<List<BookingEntity>>

    @Query("SELECT * FROM bookings WHERE driverId = :driverId ORDER BY id DESC LIMIT 10")
    fun getBookingsForDriver(driverId: Long): Flow<List<BookingEntity>>

    @Query("SELECT * FROM bookings WHERE customerId = :customerId ORDER BY id DESC")
    fun getBookingsForCustomer(customerId: Long): Flow<List<BookingEntity>>

    @Query("SELECT COUNT(*) FROM bookings WHERE companyId = :companyId")
    suspend fun getTotalCount(companyId: Long = 1): Int

    @Query("SELECT COUNT(*) FROM bookings WHERE companyId = :companyId AND status = 'Active'")
    suspend fun getActiveCount(companyId: Long = 1): Int

    @Query("SELECT SUM(totalAmount) FROM bookings WHERE companyId = :companyId AND status IN ('Completed', 'Active')")
    suspend fun getTotalRevenue(companyId: Long = 1): Double?

    @Query("SELECT SUM(totalAmount) FROM bookings WHERE companyId = :companyId AND startDate LIKE :month || '%' AND status != 'Cancelled'")
    suspend fun getMonthlyRevenue(month: String, companyId: Long = 1): Double?

    @Query("SELECT * FROM bookings WHERE companyId = :companyId AND (customerName LIKE '%' || :query || '%' OR vehicleNumber LIKE '%' || :query || '%' OR bookingNumber LIKE '%' || :query || '%')")
    fun searchBookings(query: String, companyId: Long = 1): Flow<List<BookingEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertBooking(booking: BookingEntity): Long

    @Update
    suspend fun updateBooking(booking: BookingEntity)

    @Query("UPDATE bookings SET status = :status WHERE id = :id")
    suspend fun updateStatus(id: Long, status: String)

    @Query("SELECT * FROM bookings WHERE companyId = :companyId ORDER BY id DESC LIMIT :limit")
    fun getRecentBookings(limit: Int = 10, companyId: Long = 1): Flow<List<BookingEntity>>
}
