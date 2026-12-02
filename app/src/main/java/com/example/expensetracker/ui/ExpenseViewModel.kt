
package com.example.expensetracker.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.expensetracker.data.Expense
import com.example.expensetracker.data.ExpenseRepository
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.util.Calendar
import java.util.Locale
import java.util.TimeZone

@OptIn(ExperimentalCoroutinesApi::class)
class ExpenseViewModel(
    private val repo: ExpenseRepository
) : ViewModel() {

    private data class DateRange(
        val from: Long,
        val to: Long
    )

    private val initialDateRange = createDefaultDateRange()

    private val _filter = MutableStateFlow<String?>(null)

    private val _dateRange = MutableStateFlow(
        initialDateRange
    )

    val state: StateFlow<ExpenseUiState> =
        combine(_filter, _dateRange) { category, dateRange ->
            category to dateRange
        }
            .flatMapLatest { (category, dateRange) ->

                repo.getExpensesBetween(
                    dateRange.from,
                    dateRange.to
                ).map { expenses ->

                    val filteredExpenses =
                        if (category == null) {
                            expenses
                        } else {
                            expenses.filter {
                                it.category == category
                            }
                        }

                    val monthStart = startOfCurrentMonth()

                    val monthlyTotal = filteredExpenses
                        .filter {
                            it.dateMillis >= monthStart
                        }
                        .sumOf { it.amount }

                    val rangeTotal = filteredExpenses
                        .sumOf { it.amount }

                    ExpenseUiState(
                        items = filteredExpenses,
                        totalForMonth = monthlyTotal,
                        filteredTotal = rangeTotal,
                        filterCategory = category,
                        fromDateMillis = dateRange.from,
                        toDateMillis = dateRange.to,
                        isLoading = false
                    )
                }
            }
            .stateIn(
                viewModelScope,
                SharingStarted.WhileSubscribed(5_000),
                ExpenseUiState(
                    fromDateMillis = initialDateRange.from,
                    toDateMillis = initialDateRange.to
                )
            )

    fun setFilter(category: String?) {
        _filter.value = category
    }

    fun setDateRange(from: Long, to: Long) {
        val firstDate = minOf(from, to)
        val lastDate = maxOf(from, to)

        _dateRange.value = DateRange(
            from = firstDate,
            to = endOfSelectedDay(lastDate)
        )
    }

    fun save(expense: Expense) {
        viewModelScope.launch {
            repo.saveExpense(expense)
        }
    }

    fun delete(expense: Expense) {
        viewModelScope.launch {
            repo.deleteExpense(expense)
        }
    }

    private fun createDefaultDateRange(): DateRange {
        val calendar = Calendar.getInstance(
            TimeZone.getTimeZone("UTC"),
            Locale.US
        )

        calendar.set(Calendar.HOUR_OF_DAY, 0)
        calendar.set(Calendar.MINUTE, 0)
        calendar.set(Calendar.SECOND, 0)
        calendar.set(Calendar.MILLISECOND, 0)

        val today = calendar.timeInMillis

        calendar.add(Calendar.MONTH, -5)

        val sixMonthsAgo = calendar.timeInMillis

        return DateRange(
            from = sixMonthsAgo,
            to = endOfSelectedDay(today)
        )
    }

    private fun endOfSelectedDay(dateMillis: Long): Long {
        val calendar = Calendar.getInstance(
            TimeZone.getTimeZone("UTC"),
            Locale.US
        )

        calendar.timeInMillis = dateMillis

        calendar.set(Calendar.HOUR_OF_DAY, 23)
        calendar.set(Calendar.MINUTE, 59)
        calendar.set(Calendar.SECOND, 59)
        calendar.set(Calendar.MILLISECOND, 999)

        return calendar.timeInMillis
    }

    private fun startOfCurrentMonth(): Long {
        val calendar = Calendar.getInstance(
            TimeZone.getTimeZone("UTC"),
            Locale.US
        )

        calendar.set(Calendar.DAY_OF_MONTH, 1)
        calendar.set(Calendar.HOUR_OF_DAY, 0)
        calendar.set(Calendar.MINUTE, 0)
        calendar.set(Calendar.SECOND, 0)
        calendar.set(Calendar.MILLISECOND, 0)

        return calendar.timeInMillis
    }
}
