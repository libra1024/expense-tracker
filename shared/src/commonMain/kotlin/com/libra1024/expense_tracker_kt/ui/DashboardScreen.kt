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
import androidx.compose.ui.window.Dialog

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DashboardScreen(
    expenseService: ExpenseService,
    onNavigateToAddExpense: () -> Unit,
    onNavigateToDetail: (String) -> Unit = {},
    onOpenDrawer: () -> Unit = {}
) {
    var categoryFilter by remember { mutableStateOf<String?>(null) }
    var dateFilter by remember { mutableStateOf<String?>(null) }
    var endDateFilter by remember { mutableStateOf<String?>(null) }
    var expandedCategory by remember { mutableStateOf(false) }
    var showDatePicker by remember { mutableStateOf(false) }
    var isRangeMode by remember { mutableStateOf(false) }

    val datePickerState = rememberDatePickerState()
    val dateRangePickerState = rememberDateRangePickerState()

    // Place the dialog at the top level of the Scaffold or inside the Column
    if (showDatePicker) {
        DatePickerDialog(
            onDismissRequest = { showDatePicker = false },
            confirmButton = {
                TextButton(onClick = {
                    if (isRangeMode) {
                        dateRangePickerState.selectedStartDateMillis?.let { startMillis ->
                            val endMillis = dateRangePickerState.selectedEndDateMillis ?: startMillis
                            dateFilter = "2026-07-${(startMillis / 86400000 % 31 + 1).toString().padStart(2, '0')}" // MOCK
                            endDateFilter = "2026-07-${(endMillis / 86400000 % 31 + 1).toString().padStart(2, '0')}" // MOCK
                        }
                    } else {
                        datePickerState.selectedDateMillis?.let { millis ->
                            dateFilter = "2026-07-${(millis / 86400000 % 31 + 1).toString().padStart(2, '0')}" // MOCK
                            endDateFilter = null
                        }
                    }
                    showDatePicker = false
                }) { Text("Aceptar") }
            },
            dismissButton = {
                TextButton(onClick = { showDatePicker = false }) { Text("Cancelar") }
            }
        ) {
            Column {
                Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.padding(16.dp)) {
                    Text("Modo Rango:", modifier = Modifier.padding(end = 8.dp))
                    Switch(
                        checked = isRangeMode,
                        onCheckedChange = { isRangeMode = it }
                    )
                }
                if (isRangeMode) {
                    DateRangePicker(
                        state = dateRangePickerState,
                        modifier = Modifier.weight(1f)
                    )
                } else {
                    DatePicker(
                        state = datePickerState,
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }
    }

    val expenses by remember(dateFilter, endDateFilter, categoryFilter) { 
        expenseService.observeExpensesFiltered(startDate = dateFilter, endDate = endDateFilter, category = categoryFilter) 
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
                        value = if (dateFilter != null && endDateFilter != null) "$dateFilter - $endDateFilter" else dateFilter ?: "Todas",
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
                        ExpenseCard(
                            expense = expense,
                            modifier = Modifier.clickable { onNavigateToDetail(expense.id) }
                        )
                    }
                }
            }
        }
    }
}
