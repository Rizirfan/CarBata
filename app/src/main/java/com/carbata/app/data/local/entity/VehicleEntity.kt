package com.carbata.app.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "vehicles")
data class VehicleEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val registrationNumber: String,
    val vinNumber: String = "",
    val make: String,
    val model: String,
    val year: Int,
    val color: String,
    val fuelType: String,       // Petrol, Diesel, Electric, CNG
    val transmission: String,   // Manual, Automatic
    val seatingCapacity: Int,
    val status: String,         // Available, Booked, ActiveTrip, Maintenance, Accident, Retired
    val category: String,       // Car, Bike, Van, Luxury
    val dailyRate: Double = 0.0,
    val monthlyRate: Double = 0.0,
    val totalTrips: Int = 0,
    val totalRevenue: Double = 0.0,
    val photoUrl: String = "",
    val companyId: Long = 1
)
