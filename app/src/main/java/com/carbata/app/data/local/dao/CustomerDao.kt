package com.carbata.app.data.local.dao

import androidx.room.*
import com.carbata.app.data.local.entity.CustomerEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface CustomerDao {
    @Query("SELECT * FROM customers WHERE companyId = :companyId ORDER BY name ASC")
    fun getAllCustomers(companyId: Long = 1): Flow<List<CustomerEntity>>

    @Query("SELECT * FROM customers WHERE id = :id")
    suspend fun getCustomerById(id: Long): CustomerEntity?

    @Query("SELECT COUNT(*) FROM customers WHERE companyId = :companyId")
    suspend fun getTotalCount(companyId: Long = 1): Int

    @Query("SELECT * FROM customers WHERE companyId = :companyId AND (name LIKE '%' || :query || '%' OR mobileNumber LIKE '%' || :query || '%')")
    fun searchCustomers(query: String, companyId: Long = 1): Flow<List<CustomerEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertCustomer(customer: CustomerEntity): Long

    @Update
    suspend fun updateCustomer(customer: CustomerEntity)

    @Delete
    suspend fun deleteCustomer(customer: CustomerEntity)

    @Query("UPDATE customers SET totalBookings = totalBookings + 1, totalSpending = totalSpending + :amount WHERE id = :id")
    suspend fun updateStats(id: Long, amount: Double)
}
