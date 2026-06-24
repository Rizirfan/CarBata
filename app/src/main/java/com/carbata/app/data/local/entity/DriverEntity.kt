package com.carbata.app.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "drivers")
data class DriverEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val name: String,
    val mobileNumber: String,
    val email: String = "",
    val address: String = "",
    val licenseNumber: String,
    val licenseExpiry: String = "",
    val aadhaarNumber: String = "",
    val status: String,         // Available, Assigned, OnTrip, OnLeave, Suspended
    val photoUrl: String = "",
    val rating: Float = 5.0f,
    val totalTrips: Int = 0,
    val totalRevenue: Double = 0.0,
    val accidentCount: Int = 0,
    val complaintCount: Int = 0,
    val joinDate: String = "",
    val companyId: Long = 1
)
