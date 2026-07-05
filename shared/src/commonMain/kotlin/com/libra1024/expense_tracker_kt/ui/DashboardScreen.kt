package com.libra1024.expense_tracker_kt.ui

import androidx.compose.foundation.layout.*
import com.libra1024.expense_tracker_kt.ui.components.ExpenseCard
import com.libra1024.expense_tracker_kt.ui.components.TrafficLightCalendar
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

    val dailyLimit by expenseService.dailyLimit.collectAsState()
    val allExpenses by expenseService.expenses.collectAsState()

    // Place the dialog at the top level of the Scaffold or inside the Column
    if (showDatePicker) {
        Dialog(onDismissRequest = { showDatePicker = false }) {
            Card(modifier = Modifier.fillMaxWidth().padding(16.dp)) {
                Column(modifier = Modifier.padding(16.dp)) {
                    TrafficLightCalendar(
                        allExpenses = allExpenses,
                        dailyLimit = dailyLimit,
                        isRangeMode = isRangeMode,
                        onRangeModeChange = { isRangeMode = it },
                        startDate = dateFilter,
                        endDate = endDateFilter,
                        onStartDateChange = { dateFilter = it },
                        onEndDateChange = { endDateFilter = it }
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.End
                    ) {
                        TextButton(onClick = { showDatePicker = false }) {
                            Text(LocalAppStrings.current.ok)
                        }
                    }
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
                title = { Text(LocalAppStrings.current.myExpenses) },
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
                        value = categoryFilter ?: LocalAppStrings.current.all,
                        onValueChange = {},
                        readOnly = true,
                        label = { Text(LocalAppStrings.current.category) },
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
                                text = { Text(selectionOption ?: LocalAppStrings.current.all) },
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
                        value = if (dateFilter != null && endDateFilter != null) "$dateFilter - $endDateFilter" else dateFilter ?: LocalAppStrings.current.all,
                        onValueChange = {},
                        readOnly = true,
                        label = { Text(LocalAppStrings.current.date) },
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
                Text(LocalAppStrings.current.noExpensesFlt)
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
