
package com.example.expensetracker.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.DatePickerState
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.SnackbarResult
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.expensetracker.data.Expense
import kotlinx.coroutines.launch
import kotlinx.coroutines.withTimeoutOrNull
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.TimeZone

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ExpenseListScreen(
    state: ExpenseUiState,
    onAdd: () -> Unit,
    onEdit: (Expense) -> Unit,
    onDelete: (Expense) -> Unit,
    onUndoDelete: (Expense) -> Unit,
    onFilter: (String?) -> Unit,
    onDateRange: (Long, Long) -> Unit
) {
    val snackbarHostState = remember {
        SnackbarHostState()
    }

    val coroutineScope = rememberCoroutineScope()

    var showFromDatePicker by remember {
        mutableStateOf(false)
    }

    var showToDatePicker by remember {
        mutableStateOf(false)
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text("Expenses")
                }
            )
        },
        snackbarHost = {
            SnackbarHost(hostState = snackbarHostState)
        },
        floatingActionButton = {
            FloatingActionButton(onClick = onAdd) {
                Icon(
                    Icons.Default.Add,
                    contentDescription = "Add expense"
                )
            }
        }
    ) { padding ->

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(16.dp)
        ) {

            Text(
                text = "This month: ₦%.2f".format(state.totalForMonth),
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold
            )

            Spacer(Modifier.height(6.dp))

            Text(
                text = "Selected range total: ₦%.2f".format(state.filteredTotal),
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.primary,
                fontWeight = FontWeight.SemiBold
            )

            Spacer(Modifier.height(14.dp))

            Text(
                text = "Filter by date range",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold
            )

            Spacer(Modifier.height(8.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedButton(
                    onClick = {
                        showFromDatePicker = true
                    },
                    modifier = Modifier.weight(1f)
                ) {
                    Text(
                        text = "From\n${formatExpenseListDate(state.fromDateMillis)}"
                    )
                }

                OutlinedButton(
                    onClick = {
                        showToDatePicker = true
                    },
                    modifier = Modifier.weight(1f)
                ) {
                    Text(
                        text = "To\n${formatExpenseListDate(state.toDateMillis)}"
                    )
                }
            }

            Spacer(Modifier.height(14.dp))

            Text(
                text = "Filter by category",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold
            )

            Spacer(Modifier.height(8.dp))

            CategoryChips(
                selected = state.filterCategory,
                onSelect = onFilter
            )

            Spacer(Modifier.height(12.dp))

            if (state.isLoading) {
                Text("Loading expenses...")
            } else if (state.items.isEmpty()) {
                Text(
                    text = "No expenses found in this date range. Try changing the dates or adding an expense.",
                    color = Color.Gray,
                    modifier = Modifier.padding(top = 24.dp)
                )
            } else {
                LazyColumn(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(
                        items = state.items,
                        key = { it.id }
                    ) { expense ->

                        ExpenseRow(
                            expense = expense,
                            onEdit = {
                                onEdit(expense)
                            },
                            onDelete = {
                                coroutineScope.launch {

                                    onDelete(expense)

                                    val result = withTimeoutOrNull(7_000L) {
                                        snackbarHostState.showSnackbar(
                                            message = "Expense deleted. Undo available for 8 seconds.",
                                            actionLabel = "Undo",
                                            withDismissAction = true,
                                            duration = SnackbarDuration.Indefinite
                                        )
                                    }

                                    if (result == SnackbarResult.ActionPerformed) {
                                        onUndoDelete(expense)
                                    }
                                }
                            }
                        )
                    }
                }
            }
        }
    }

    if (showFromDatePicker) {
        ExpenseDatePickerDialog(
            title = "Select starting date",
            initialDateMillis = state.fromDateMillis,
            onDismiss = {
                showFromDatePicker = false
            },
            onDateSelected = { selectedDate ->
                onDateRange(
                    selectedDate,
                    state.toDateMillis
                )
                showFromDatePicker = false
            }
        )
    }

    if (showToDatePicker) {
        ExpenseDatePickerDialog(
            title = "Select ending date",
            initialDateMillis = state.toDateMillis,
            onDismiss = {
                showToDatePicker = false
            },
            onDateSelected = { selectedDate ->
                onDateRange(
                    state.fromDateMillis,
                    selectedDate
                )
                showToDatePicker = false
            }
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun ExpenseDatePickerDialog(
    title: String,
    initialDateMillis: Long,
    onDismiss: () -> Unit,
    onDateSelected: (Long) -> Unit
) {
    val datePickerState = rememberDatePickerState(
        initialSelectedDateMillis = initialDateMillis
    )

    DatePickerDialog(
        onDismissRequest = onDismiss,
        confirmButton = {
            TextButton(
                onClick = {
                    datePickerState.selectedDateMillis?.let {
                        onDateSelected(it)
                    }
                }
            ) {
                Text("Confirm")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel")
            }
        }
    ) {
        Column {
            Text(
                text = title,
                modifier = Modifier.padding(
                    start = 24.dp,
                    top = 16.dp
                ),
                style = MaterialTheme.typography.titleMedium
            )

            DatePicker(
                state = datePickerState
            )
        }
    }
}

@Composable
private fun CategoryChips(
    selected: String?,
    onSelect: (String?) -> Unit
) {
    val categories = listOf(
        "All",
        "Food",
        "Transport",
        "Shopping",
        "Bills",
        "Health",
        "Education",
        "Entertainment",
        "Other"
    )

    LazyRow(
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        items(categories) { category ->

            val categoryValue =
                if (category == "All") null else category

            FilterChip(
                selected = selected == categoryValue,
                onClick = {
                    onSelect(categoryValue)
                },
                label = {
                    Text(category)
                }
            )
        }
    }
}

@Composable
private fun ExpenseRow(
    expense: Expense,
    onEdit: () -> Unit,
    onDelete: () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = Color.White
        )
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(
                modifier = Modifier.weight(1f)
            ) {
                Text(
                    text = expense.category,
                    fontWeight = FontWeight.SemiBold,
                    style = MaterialTheme.typography.titleMedium
                )

                if (expense.note.isNotBlank()) {
                    Text(
                        text = expense.note,
                        color = Color.Gray,
                        style = MaterialTheme.typography.bodySmall
                    )
                }

                Spacer(Modifier.height(4.dp))

                Text(
                    text = formatExpenseListDate(expense.dateMillis),
                    color = Color.Gray,
                    style = MaterialTheme.typography.labelSmall
                )
            }

            Text(
                text = "₦%.2f".format(expense.amount),
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary
            )

            Spacer(Modifier.width(4.dp))

            IconButton(onClick = onEdit) {
                Icon(
                    Icons.Default.Edit,
                    contentDescription = "Edit expense"
                )
            }

            IconButton(onClick = onDelete) {
                Icon(
                    Icons.Default.Delete,
                    contentDescription = "Delete expense"
                )
            }
        }
    }
}

private fun formatExpenseListDate(dateMillis: Long): String {
    val formatter = SimpleDateFormat(
        "dd MMM yyyy",
        Locale.getDefault()
    )

    formatter.timeZone = TimeZone.getTimeZone("UTC")

    return formatter.format(Date(dateMillis))
}
