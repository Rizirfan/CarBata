package com.carbata.app.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "customers")
data class CustomerEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val name: String,
    val mobileNumber: String,
    val email: String = "",
    val address: String = "",
    val licenseNumber: String = "",
    val aadhaarNumber: String = "",
    val photoUrl: String = "",
    val totalBookings: Int = 0,
    val totalSpending: Double = 0.0,
    val cancellationCount: Int = 0,
    val customerScore: Int = 100,
    val registeredDate: String = "",
    val companyId: Long = 1
)
