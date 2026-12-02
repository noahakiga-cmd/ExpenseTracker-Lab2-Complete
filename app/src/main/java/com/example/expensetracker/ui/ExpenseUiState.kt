
package com.example.expensetracker.ui

import com.example.expensetracker.data.Expense

data class ExpenseUiState(
    val items: List<Expense> = emptyList(),
    val totalForMonth: Double = 0.0,
    val filteredTotal: Double = 0.0,
    val filterCategory: String? = null,
    val fromDateMillis: Long = 0L,
    val toDateMillis: Long = 0L,
    val isLoading: Boolean = true
)
