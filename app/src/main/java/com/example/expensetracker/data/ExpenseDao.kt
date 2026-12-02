
package com.example.expensetracker.data

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface ExpenseDao {

    // Retrieve all expenses, ordered by newest first
    @Query("SELECT * FROM expenses ORDER BY dateMillis DESC")
    fun observeAll(): Flow<List<Expense>>

    // Retrieve one expense using its ID
    @Query("SELECT * FROM expenses WHERE id = :id")
    suspend fun getById(id: Long): Expense?

    // Insert a new expense or replace an existing one
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(expense: Expense)

    // Delete an expense
    @Delete
    suspend fun delete(expense: Expense)

    // Retrieve expenses within a specified date range
    @Query(
        """
        SELECT * FROM expenses
        WHERE dateMillis BETWEEN :from AND :to
        ORDER BY dateMillis DESC
        """
    )
    fun observeBetween(
        from: Long,
        to: Long
    ): Flow<List<Expense>>
}
