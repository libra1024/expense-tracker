package com.libra1024.expense_tracker_kt.ui

import androidx.compose.foundation.layout.*
import com.libra1024.expense_tracker_kt.ui.components.ExpenseCard
import com.libra1024.expense_tracker_kt.ui.components.DateSelectionCalendar
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material.icons.filled.Add
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.libra1024.expense_tracker_kt.service.ExpenseService
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import com.libra1024.expense_tracker_kt.getTodayDate

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DashboardScreen(
    expenseService: ExpenseService,
    onNavigateToAddExpense: () -> Unit,
    onNavigateToDetail: (String) -> Unit = {},
    onOpenDrawer: () -> Unit = {}
) {
    var categoryFilter by remember { mutableStateOf<String?>(null) }
    
    // Initialize to current month
    val initialDateRange = remember {
        val today = com.libra1024.expense_tracker_kt.getTodayDate()
        val year = today.year
        val month = today.monthNumber
        
        val daysInMonth = com.libra1024.expense_tracker_kt.util.getDaysInMonth(year, month)
        
        val start = "$year-${month.toString().padStart(2, '0')}-01"
        val end = "$year-${month.toString().padStart(2, '0')}-${daysInMonth.toString().padStart(2, '0')}"
        Pair(start, end)
    }

    var dateFilter by remember { mutableStateOf<String?>(initialDateRange.first) }
    var endDateFilter by remember { mutableStateOf<String?>(initialDateRange.second) }
    var expandedCategory by remember { mutableStateOf(false) }
    var showDatePicker by remember { mutableStateOf(false) }
    var isRangeMode by remember { mutableStateOf(true) }

    val expenses by remember(dateFilter, endDateFilter, categoryFilter) { 
        expenseService.observeExpensesFiltered(startDate = dateFilter, endDate = endDateFilter, category = categoryFilter) 
    }.collectAsState(initial = emptyList())

    // Place the dialog at the top level of the Scaffold or inside the Column
    if (showDatePicker) {
        val allExpenses by expenseService.expenses.collectAsState(initial = emptyList())
        var tempStartDate by remember { mutableStateOf(dateFilter) }
        var tempEndDate by remember { mutableStateOf(endDateFilter) }

        DatePickerDialog(
            onDismissRequest = { showDatePicker = false },
            confirmButton = {
                TextButton(onClick = {
                    dateFilter = tempStartDate
                    endDateFilter = tempEndDate
                    showDatePicker = false
                }) {
                    Text(LocalAppStrings.current.ok)
                }
            },
            dismissButton = {
                TextButton(onClick = {
                    dateFilter = null
                    endDateFilter = null
                    showDatePicker = false
                }) {
                    Text(LocalAppStrings.current.clear)
                }
            }
        ) {
            DateSelectionCalendar(
                expenses = allExpenses,
                isRangeMode = isRangeMode,
                onRangeModeChange = { isRangeMode = it },
                startDate = tempStartDate,
                endDate = tempEndDate,
                onStartDateChange = { tempStartDate = it },
                onEndDateChange = { tempEndDate = it }
            )
        }
    }

    Scaffold(
        topBar = { 
            TopAppBar(
                title = { Text(LocalAppStrings.current.myExpenses) },
                navigationIcon = {
                    IconButton(onClick = onOpenDrawer) {
                        Icon(Icons.Default.Menu, contentDescription = LocalAppStrings.current.menu)
                    }
                }
            ) 
        },
        floatingActionButton = {
            FloatingActionButton(
                onClick = onNavigateToAddExpense,
                elevation = FloatingActionButtonDefaults.elevation(
                    defaultElevation = 0.dp,
                    pressedElevation = 0.dp,
                    focusedElevation = 0.dp,
                    hoveredElevation = 0.dp
                ),
                containerColor = MaterialTheme.colorScheme.primary
            ) {
                Icon(Icons.Default.Add, contentDescription = LocalAppStrings.current.addExpense)
            }
        }
    ) { padding ->
        Column(modifier = Modifier.padding(padding).fillMaxSize().padding(16.dp)) {
            val totalBalance = remember(expenses) { 
                val sum = expenses.sumOf { it.amount }
                kotlin.math.round(sum * 100.0) / 100.0
            }
            Text(
                text = "$${totalBalance}",
                style = MaterialTheme.typography.displayLarge,
                modifier = Modifier.padding(bottom = 24.dp)
            )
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
                    val interactionSource = remember { MutableInteractionSource() }
                    val isPressed by interactionSource.collectIsPressedAsState()
                    
                    LaunchedEffect(isPressed) {
                        if (isPressed) {
                            showDatePicker = true
                        }
                    }

                    OutlinedTextField(
                        value = if (dateFilter != null && endDateFilter != null) "$dateFilter - $endDateFilter" else dateFilter ?: LocalAppStrings.current.all,
                        onValueChange = {},
                        readOnly = true,
                        label = { Text(LocalAppStrings.current.date) },
                        trailingIcon = { Icon(Icons.Default.DateRange, contentDescription = LocalAppStrings.current.selectDate) },
                        modifier = Modifier.fillMaxWidth(),
                        interactionSource = interactionSource,
                        colors = ExposedDropdownMenuDefaults.outlinedTextFieldColors()
                    )
                }
            }

            if (expenses.isEmpty()) {
                Text(LocalAppStrings.current.noExpensesFlt)
            } else {
                LazyColumn(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                    contentPadding = PaddingValues(bottom = 80.dp) // extra padding for FAB
                ) {
                    items(items = expenses, key = { it.id }) { expense ->
                        ExpenseCard(
                            expense = expense,
                            onClick = { onNavigateToDetail(expense.id) }
                        )
                    }
                }
            }
        }
    }
}
