package com.libra1024.expense_tracker_kt.ui

import com.libra1024.expense_tracker_kt.ui.components.DateSelectionCalendar
import com.libra1024.expense_tracker_kt.ui.components.ExpenseCard
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.libra1024.expense_tracker_kt.service.ExpenseService

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CalendarScreen(
    expenseService: ExpenseService,
    onNavigateToDetail: (String) -> Unit = {},
    onOpenDrawer: () -> Unit
) {
    var isRangeMode by remember { mutableStateOf(false) }
    var startDate by remember { mutableStateOf<String?>(null) }
    var endDate by remember { mutableStateOf<String?>(null) }
    
    val expenses by remember(startDate, endDate) { 
        expenseService.observeExpensesFiltered(startDate = startDate, endDate = endDate) 
    }.collectAsState(initial = emptyList())
    
    val allExpenses by expenseService.expenses.collectAsState()

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(LocalAppStrings.current.calendar) },
                navigationIcon = {
                    IconButton(onClick = onOpenDrawer) {
                        Icon(Icons.Default.Menu, contentDescription = "Menu")
                    }
                }
            )
        }
    ) { padding ->
        Column(modifier = Modifier.padding(padding).fillMaxSize().padding(16.dp)) {
            DateSelectionCalendar(
                expenses = allExpenses,
                isRangeMode = isRangeMode,
                onRangeModeChange = { isRangeMode = it },
                startDate = startDate,
                endDate = endDate,
                onStartDateChange = { startDate = it },
                onEndDateChange = { endDate = it }
            )

            if (startDate != null) {
                val headerText = if (isRangeMode && endDate != null) {
                    LocalAppStrings.current.expensesFromTo(startDate!!, endDate!!)
                } else {
                    LocalAppStrings.current.expensesOf(startDate!!)
                }
                
                Text(headerText, style = MaterialTheme.typography.titleMedium, modifier = Modifier.padding(vertical = 12.dp))
                if (expenses.isEmpty()) {
                    Text(LocalAppStrings.current.noExpensesDate)
                } else {
                    LazyColumn(
                        modifier = Modifier.fillMaxWidth().weight(1f),
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                        contentPadding = PaddingValues(bottom = 16.dp)
                    ) {
                        items(items = expenses, key = { it.id }) { expense ->
                            ExpenseCard(
                                expense = expense,
                                onClick = { onNavigateToDetail(expense.id) }
                            )
                        }
                    }
                }
            } else {
                Text(LocalAppStrings.current.selectDateToView, modifier = Modifier.padding(top = 12.dp))
            }
        }
    }
}
