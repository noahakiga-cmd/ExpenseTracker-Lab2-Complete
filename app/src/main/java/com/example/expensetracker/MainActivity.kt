
package com.example.expensetracker

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.lifecycle.ViewModelProvider
import com.example.expensetracker.data.AppDatabase
import com.example.expensetracker.data.ExpenseRepository
import com.example.expensetracker.ui.AppNavHost
import com.example.expensetracker.ui.ExpenseViewModel
import com.example.expensetracker.ui.ExpenseViewModelFactory
import com.example.expensetracker.ui.theme.ExpenseTrackerTheme

class MainActivity : ComponentActivity() {

    private lateinit var expenseViewModel: ExpenseViewModel

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        enableEdgeToEdge()

        // Initialize the Room database.
        val database = AppDatabase.getDatabase(applicationContext)

        // Create the repository.
        val repository = ExpenseRepository(database.expenseDao())

        // Create the ViewModel using its factory.
        val factory = ExpenseViewModelFactory(repository)

        expenseViewModel = ViewModelProvider(
            this,
            factory
        )[ExpenseViewModel::class.java]

        // Launch the application.
        setContent {
            ExpenseTrackerTheme {
                AppNavHost(
                    vm = expenseViewModel
                )
            }
        }
    }
}
