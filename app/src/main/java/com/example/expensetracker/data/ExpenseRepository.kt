
package com.example.expensetracker.data

import kotlinx.coroutines.flow.Flow

class ExpenseRepository(
    private val expenseDao: ExpenseDao
) {

    // Observe all expenses
    val allExpenses: Flow<List<Expense>> =
        expenseDao.observeAll()

    // Retrieve a specific expense by its ID
    suspend fun getExpenseById(id: Long): Expense? {
        return expenseDao.getById(id)
    }

    // Insert a new expense or update an existing expense
    suspend fun saveExpense(expense: Expense) {
        expenseDao.upsert(expense)
    }

    // Delete an expense
    suspend fun deleteExpense(expense: Expense) {
        expenseDao.delete(expense)
    }

    // Observe expenses within a specified date range
    fun getExpensesBetween(
        from: Long,
        to: Long
    ): Flow<List<Expense>> {
        return expenseDao.observeBetween(from, to)
    }
}
