package com.libra1024.expense_tracker_kt

import androidx.compose.foundation.layout.padding
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.libra1024.expense_tracker_kt.service.ExpenseService
import com.libra1024.expense_tracker_kt.ui.AddExpenseScreen
import com.libra1024.expense_tracker_kt.ui.DashboardScreen

@Composable
fun App() {
    MaterialTheme {
        val navController = rememberNavController()
        val expenseService = remember { ExpenseService() }

        Scaffold { innerPadding ->
            NavHost(
                navController = navController,
                startDestination = "dashboard",
                modifier = Modifier.padding(innerPadding)
            ) {
                composable("dashboard") {
                    DashboardScreen(
                        expenseService = expenseService,
                        onNavigateToAddExpense = { navController.navigate("add_expense") }
                    )
                }
                composable("add_expense") {
                    AddExpenseScreen(
                        expenseService = expenseService,
                        onNavigateBack = { navController.popBackStack() }
                    )
                }
                composable("calendar") {
                    Text("Calendar Screen")
                }
                composable("settings") {
                    Text("Settings Screen")
                }
            }
        }
    }
}