package com.libra1024.expense_tracker_kt.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import com.libra1024.expense_tracker_kt.ui.components.ExpenseCard
import com.libra1024.expense_tracker_kt.ui.components.TrafficLightCalendar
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
    var isRangeMode by remember { mutableStateOf(false) }
    var startDate by remember { mutableStateOf<String?>(null) }
    var endDate by remember { mutableStateOf<String?>(null) }
    
    val dailyLimit by expenseService.dailyLimit.collectAsState()
    val allExpenses by expenseService.expenses.collectAsState()
    
    val expenses by remember(startDate, endDate) { 
        expenseService.observeExpensesFiltered(startDate = startDate, endDate = endDate) 
    }.collectAsState(initial = emptyList())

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
            TrafficLightCalendar(
                allExpenses = allExpenses,
                dailyLimit = dailyLimit,
                isRangeMode = isRangeMode,
                onRangeModeChange = { isRangeMode = it },
                startDate = startDate,
                endDate = endDate,
                onStartDateChange = { startDate = it },
                onEndDateChange = { endDate = it }
            )

            if (startDate != null) {
                val headerText = if (isRangeMode && endDate != null) {
                    val s = minOf(startDate!!, endDate!!)
                    val e = maxOf(startDate!!, endDate!!)
                    LocalAppStrings.current.expensesFromTo(s, e)
                } else {
                    LocalAppStrings.current.expensesOf(startDate!!)
                }
                
                Text(headerText, style = MaterialTheme.typography.titleMedium, modifier = Modifier.padding(bottom = 8.dp))
                if (expenses.isEmpty()) {
                    Text(LocalAppStrings.current.noExpensesDate)
                } else {
                    LazyColumn(modifier = Modifier.fillMaxWidth().weight(1f)) {
                        items(items = expenses, key = { it.id }) { expense ->
                            ExpenseCard(expense = expense)
                        }
                    }
                }
            } else {
                Text(LocalAppStrings.current.selectDateToView)
            }
        }
    }
}
