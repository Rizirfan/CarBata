package com.carbata.app.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "expenses")
data class ExpenseEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val category: String,       // Fuel, DriverSalary, VehicleEMI, Insurance, Maintenance, Office
    val description: String,
    val amount: Double,
    val vehicleId: Long? = null,
    val driverId: Long? = null,
    val date: String,
    val companyId: Long = 1
)
