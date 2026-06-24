package com.carbata.app.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "bookings")
data class BookingEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val bookingNumber: String,
    val customerId: Long,
    val customerName: String,
    val vehicleId: Long,
    val vehicleNumber: String,
    val vehicleModel: String,
    val driverId: Long? = null,
    val driverName: String = "",
    val bookingType: String,    // SelfDrive, DriverIncluded, Corporate, LongTerm
    val status: String,         // Created, Assigned, Active, Completed, Cancelled
    val pickupLocation: String,
    val dropLocation: String = "",
    val startDate: String,
    val endDate: String,
    val rentalDays: Int = 1,
    val dailyRate: Double,
    val totalAmount: Double,
    val paidAmount: Double = 0.0,
    val notes: String = "",
    val createdAt: String,
    val companyId: Long = 1
)
