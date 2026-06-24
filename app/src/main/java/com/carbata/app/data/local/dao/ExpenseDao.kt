package com.carbata.app.data.local.dao

import androidx.room.*
import com.carbata.app.data.local.entity.ExpenseEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface ExpenseDao {
    @Query("SELECT * FROM expenses WHERE companyId = :companyId ORDER BY date DESC")
    fun getAllExpenses(companyId: Long = 1): Flow<List<ExpenseEntity>>

    @Query("SELECT SUM(amount) FROM expenses WHERE companyId = :companyId")
    suspend fun getTotalExpenses(companyId: Long = 1): Double?

    @Query("SELECT SUM(amount) FROM expenses WHERE companyId = :companyId AND date LIKE :month || '%'")
    suspend fun getMonthlyExpenses(month: String, companyId: Long = 1): Double?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertExpense(expense: ExpenseEntity): Long

    @Delete
    suspend fun deleteExpense(expense: ExpenseEntity)
}
