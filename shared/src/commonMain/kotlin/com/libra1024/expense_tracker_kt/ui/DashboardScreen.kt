package com.libra1024.expense_tracker_kt.ui

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.libra1024.expense_tracker_kt.service.ExpenseService

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DashboardScreen(
    expenseService: ExpenseService,
    onNavigateToAddExpense: () -> Unit,
    onOpenDrawer: () -> Unit = {}
) {
    var categoryFilter by remember { mutableStateOf<String?>(null) }
    val expenses by remember(categoryFilter) { 
        expenseService.observeExpensesFiltered(category = categoryFilter) 
    }.collectAsState(initial = emptyList())

    Scaffold(
        topBar = { TopAppBar(title = { Text("Mis Gastos") }) },
        floatingActionButton = {
            FloatingActionButton(onClick = onNavigateToAddExpense) {
                Text("+")
            }
        }
    ) { padding ->
        Column(modifier = Modifier.padding(padding).fillMaxSize().padding(16.dp)) {
            Text("Categoría: ${categoryFilter ?: "Todas"}")
            Row(modifier = Modifier.padding(bottom = 16.dp)) {
                Button(onClick = { categoryFilter = null }) { Text("Todas") }
                Spacer(Modifier.width(8.dp))
                Button(onClick = { categoryFilter = "Comida" }) { Text("Comida") }
            }

            if (expenses.isEmpty()) {
                Text("No tienes gastos registrados con este filtro.")
            } else {
                LazyColumn {
                    items(items = expenses, key = { it.id }) { expense ->
                        Card(modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp)) {
                            Column(modifier = Modifier.padding(16.dp)) {
                                Text(expense.category, style = MaterialTheme.typography.titleMedium)
                                Text(expense.date, style = MaterialTheme.typography.bodySmall)
                                Text("$${expense.amount}", color = MaterialTheme.colorScheme.primary)
                            }
                        }
                    }
                }
            }
        }
    }
}
