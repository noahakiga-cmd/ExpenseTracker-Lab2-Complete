
package com.example.expensetracker.ui

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController

@Composable
fun AppNavHost(
    vm: ExpenseViewModel
) {
    val navController = rememberNavController()

    val state by vm.state.collectAsStateWithLifecycle()

    NavHost(
        navController = navController,
        startDestination = "list"
    ) {
        composable("list") {
            ExpenseListScreen(
                state = state,

                onAdd = {
                    navController.navigate("edit/0")
                },

                onEdit = { expense ->
                    navController.navigate("edit/${expense.id}")
                },

                onDelete = { expense ->
                    vm.delete(expense)
                },

                onUndoDelete = { expense ->
                    vm.save(expense)
                },

                onFilter = { category ->
                    vm.setFilter(category)
                },

                onDateRange = { from, to ->
                    vm.setDateRange(from, to)
                }
            )
        }

        composable("edit/{id}") { backStackEntry ->

            val id = backStackEntry.arguments
                ?.getString("id")
                ?.toLongOrNull() ?: 0L

            val existingExpense = state.items
                .firstOrNull { it.id == id }

            AddEditExpenseScreen(
                existing = existingExpense,

                onSave = { expense ->
                    vm.save(expense)
                    navController.popBackStack()
                },

                onBack = {
                    navController.popBackStack()
                }
            )
        }
    }
}
