package com.libra1024.expense_tracker_kt.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.libra1024.expense_tracker_kt.service.ExpenseService

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CalendarScreen(
    expenseService: ExpenseService,
    onOpenDrawer: () -> Unit
) {
    var dateFilter by remember { mutableStateOf("") }
    val expenses by remember(dateFilter) { 
        expenseService.observeExpensesFiltered(dateStr = dateFilter.takeIf { it.isNotBlank() }) 
    }.collectAsState(initial = emptyList())

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Calendario") },
                navigationIcon = {
                    IconButton(onClick = onOpenDrawer) {
                        Icon(Icons.Default.Menu, contentDescription = "Menu")
                    }
                }
            )
        }
    ) { padding ->
        Column(modifier = Modifier.padding(padding).fillMaxSize().padding(16.dp)) {
            val days = (1..31).toList()
            LazyVerticalGrid(columns = GridCells.Fixed(7), modifier = Modifier.fillMaxWidth().height(250.dp).padding(bottom = 16.dp)) {
                items(days) { day ->
                    val dateString = "2026-07-${day.toString().padStart(2, '0')}"
                    val isSelected = dateFilter == dateString
                    Box(
                        modifier = Modifier.padding(4.dp).aspectRatio(1f).clip(CircleShape)
                            .background(if (isSelected) MaterialTheme.colorScheme.primary else Color.Transparent)
                            .clickable { dateFilter = dateString },
                        contentAlignment = Alignment.Center
                    ) {
                        Text(day.toString(), color = if (isSelected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurface)
                    }
                }
            }

            if (dateFilter.isNotBlank()) {
                Text("Gastos del $dateFilter", style = MaterialTheme.typography.titleMedium, modifier = Modifier.padding(bottom = 8.dp))
                if (expenses.isEmpty()) {
                    Text("No hay gastos registrados en esta fecha.")
                } else {
                    LazyColumn {
                        items(items = expenses, key = { it.id }) { expense ->
                            Card(modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp)) {
                                Row(
                                    modifier = Modifier.padding(16.dp).fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column {
                                        Text(expense.category, style = MaterialTheme.typography.titleMedium)
                                        Text(expense.description, style = MaterialTheme.typography.bodySmall)
                                        Text("Via: ${expense.paymentMethod}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                    }
                                    Text(
                                        text = "$${expense.amount}",
                                        color = MaterialTheme.colorScheme.tertiary,
                                        style = MaterialTheme.typography.titleMedium
                                    )
                                }
                            }
                        }
                    }
                }
            } else {
                Text("Ingresa una fecha para ver los gastos.")
            }
        }
    }
}
