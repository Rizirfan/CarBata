package com.carbata.app.data.repository

import com.carbata.app.data.local.dao.CustomerDao
import com.carbata.app.data.local.entity.CustomerEntity
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class CustomerRepository @Inject constructor(private val dao: CustomerDao) {
    fun getAllCustomers(): Flow<List<CustomerEntity>> = dao.getAllCustomers()
    fun searchCustomers(query: String): Flow<List<CustomerEntity>> = dao.searchCustomers(query)
    suspend fun getCustomerById(id: Long): CustomerEntity? = dao.getCustomerById(id)
    suspend fun getTotalCount(): Int = dao.getTotalCount()
    suspend fun insertCustomer(customer: CustomerEntity): Long = dao.insertCustomer(customer)
    suspend fun updateCustomer(customer: CustomerEntity) = dao.updateCustomer(customer)
    suspend fun deleteCustomer(customer: CustomerEntity) = dao.deleteCustomer(customer)
}
