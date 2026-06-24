package com.carbata.app.data.repository

import com.carbata.app.data.local.dao.BookingDao
import com.carbata.app.data.local.entity.BookingEntity
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class BookingRepository @Inject constructor(private val dao: BookingDao) {
    fun getAllBookings(): Flow<List<BookingEntity>> = dao.getAllBookings()
    fun getBookingsByStatus(status: String): Flow<List<BookingEntity>> = dao.getBookingsByStatus(status)
    fun getRecentBookings(limit: Int = 10): Flow<List<BookingEntity>> = dao.getRecentBookings(limit)
    fun searchBookings(query: String): Flow<List<BookingEntity>> = dao.searchBookings(query)
    fun getBookingsForVehicle(vehicleId: Long): Flow<List<BookingEntity>> = dao.getBookingsForVehicle(vehicleId)
    fun getBookingsForDriver(driverId: Long): Flow<List<BookingEntity>> = dao.getBookingsForDriver(driverId)
    fun getBookingsForCustomer(customerId: Long): Flow<List<BookingEntity>> = dao.getBookingsForCustomer(customerId)
    suspend fun getBookingById(id: Long): BookingEntity? = dao.getBookingById(id)
    suspend fun getTotalCount(): Int = dao.getTotalCount()
    suspend fun getActiveCount(): Int = dao.getActiveCount()
    suspend fun getTotalRevenue(): Double = dao.getTotalRevenue() ?: 0.0
    suspend fun getMonthlyRevenue(month: String): Double = dao.getMonthlyRevenue(month) ?: 0.0
    suspend fun insertBooking(booking: BookingEntity): Long = dao.insertBooking(booking)
    suspend fun updateBooking(booking: BookingEntity) = dao.updateBooking(booking)
    suspend fun updateStatus(id: Long, status: String) = dao.updateStatus(id, status)
}
