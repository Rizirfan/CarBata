package com.carbata.app.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "users")
data class UserEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val name: String,
    val email: String,
    val passwordHash: String,
    val role: String,           // SuperAdmin, CompanyOwner, BranchManager, Dispatcher, Driver
    val companyId: Long = 1,
    val branchId: Long? = null,
    val isActive: Boolean = true
)
