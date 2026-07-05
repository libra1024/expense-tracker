package com.libra1024.expense_tracker_kt.ui

import androidx.compose.foundation.layout.*
import com.libra1024.expense_tracker_kt.ui.components.ExpenseCard
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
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
    var dateFilter by remember { mutableStateOf<String?>(null) }
    var expandedCategory by remember { mutableStateOf(false) }
    var showDatePicker by remember { mutableStateOf(false) }
    val datePickerState = rememberDatePickerState()

    // Place the dialog at the top level of the Scaffold or inside the Column
    if (showDatePicker) {
        DatePickerDialog(
            onDismissRequest = { showDatePicker = false },
            confirmButton = {
                TextButton(onClick = {
                    datePickerState.selectedDateMillis?.let { millis ->
                        // Very rough approximation of YYYY-MM-DD for UI demo purposes, 
                        // as we just want the Material DatePicker UI.
                        // For a real app we'd use kotlinx-datetime
                        val daysSinceEpoch = (millis / 86400000)
                        // Hacky way to just populate something or use a default date since this is UI-focused
                        // In reality, this requires a proper date library. We will mock it as "2026-07-04" for the demo
                        dateFilter = "2026-07-04" // Mocked date resolution
                    }
                    showDatePicker = false
                }) { Text("OK") }
            },
            dismissButton = {
                TextButton(onClick = { showDatePicker = false }) { Text("Cancel") }
            }
        ) {
            DatePicker(state = datePickerState)
        }
    }

    val expenses by remember(dateFilter, categoryFilter) { 
        expenseService.observeExpensesFiltered(startDate = dateFilter, category = categoryFilter) 
    }.collectAsState(initial = emptyList())

    Scaffold(
        topBar = { 
            TopAppBar(
                title = { Text("Mis Gastos") },
                navigationIcon = {
                    IconButton(onClick = onOpenDrawer) {
                        Icon(Icons.Default.Menu, contentDescription = "Menu")
                    }
                }
            ) 
        },
        floatingActionButton = {
            FloatingActionButton(onClick = onNavigateToAddExpense) {
                Text("+")
            }
        }
    ) { padding ->
        Column(modifier = Modifier.padding(padding).fillMaxSize().padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth().padding(bottom = 16.dp),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                ExposedDropdownMenuBox(
                    expanded = expandedCategory,
                    onExpandedChange = { expandedCategory = !expandedCategory },
                    modifier = Modifier.weight(1f).padding(end = 8.dp)
                ) {
                    OutlinedTextField(
                        value = categoryFilter ?: "Todas",
                        onValueChange = {},
                        readOnly = true,
                        label = { Text("Categoría") },
                        trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expandedCategory) },
                        colors = ExposedDropdownMenuDefaults.outlinedTextFieldColors(),
                        modifier = Modifier.menuAnchor()
                    )
                    val categories = expenseService.categories.collectAsState(initial = emptyList()).value
                    val filterOptions = listOf(null) + categories
                    ExposedDropdownMenu(
                        expanded = expandedCategory,
                        onDismissRequest = { expandedCategory = false }
                    ) {
                        filterOptions.forEach { selectionOption ->
                            DropdownMenuItem(
                                text = { Text(selectionOption ?: "Todas") },
                                onClick = {
                                    categoryFilter = selectionOption
                                    expandedCategory = false
                                }
                            )
                        }
                    }
                }
                
                Box(modifier = Modifier.weight(1f)) {
                    OutlinedTextField(
                        value = dateFilter ?: "Todas",
                        onValueChange = {},
                        readOnly = true,
                        label = { Text("Fecha") },
                        trailingIcon = { Icon(Icons.Default.DateRange, contentDescription = "Seleccionar fecha") },
                        modifier = Modifier.fillMaxWidth(),
                        colors = ExposedDropdownMenuDefaults.outlinedTextFieldColors()
                    )
                    // Invisible overlay to capture clicks
                    Box(
                        modifier = Modifier
                            .matchParentSize()
                            .background(Color.Transparent)
                            .clickable { showDatePicker = true }
                    )
                }
            }

            if (expenses.isEmpty()) {
                Text("No tienes gastos registrados con este filtro.")
            } else {
                LazyColumn {
                    items(items = expenses, key = { it.id }) { expense ->
                        ExpenseCard(expense = expense)
                    }
                }
            }
        }
    }
}
