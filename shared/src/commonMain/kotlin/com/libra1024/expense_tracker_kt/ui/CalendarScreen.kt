package com.libra1024.expense_tracker_kt.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import com.libra1024.expense_tracker_kt.ui.components.ExpenseCard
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
            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.padding(bottom = 8.dp)) {
                Text("Modo Rango:", modifier = Modifier.padding(end = 8.dp))
                Switch(
                    checked = isRangeMode,
                    onCheckedChange = { 
                        isRangeMode = it
                        // Reset selection when switching modes
                        startDate = null
                        endDate = null
                    }
                )
            }
            
            val days = (1..31).toList()
            LazyVerticalGrid(columns = GridCells.Fixed(7), modifier = Modifier.fillMaxWidth().height(250.dp).padding(bottom = 16.dp)) {
                items(days) { day ->
                    val dateString = "2026-07-${day.toString().padStart(2, '0')}"
                    
                    val totalSpent = allExpenses.filter { it.date == dateString }.sumOf { it.amount }
                    val cellColor = when {
                        totalSpent == 0.0 -> Color.Transparent
                        totalSpent < dailyLimit * 0.5 -> Color(0xFF81C784) // Green
                        totalSpent < dailyLimit -> Color(0xFFFFD54F) // Yellow
                        else -> Color(0xFFE57373) // Red
                    }
                    
                    val isSelected = if (isRangeMode) {
                        if (startDate != null && endDate != null) {
                            dateString >= minOf(startDate!!, endDate!!) && dateString <= maxOf(startDate!!, endDate!!)
                        } else if (startDate != null) {
                            dateString == startDate
                        } else {
                            false
                        }
                    } else {
                        dateString == startDate
                    }
                    
                    Box(
                        modifier = Modifier.padding(4.dp).aspectRatio(1f).clip(CircleShape)
                            .background(cellColor)
                            .border(
                                width = if (isSelected) 3.dp else 0.dp, 
                                color = if (isSelected) MaterialTheme.colorScheme.primary else Color.Transparent, 
                                shape = CircleShape
                            )
                            .clickable {
                                if (isRangeMode) {
                                    if (startDate == null || (startDate != null && endDate != null)) {
                                        startDate = dateString
                                        endDate = null
                                    } else {
                                        endDate = dateString
                                    }
                                } else {
                                    startDate = dateString
                                    endDate = null
                                }
                            },
                        contentAlignment = Alignment.Center
                    ) {
                        Text(day.toString(), color = MaterialTheme.colorScheme.onSurface)
                    }
                }
            }

            if (startDate != null) {
                val headerText = if (isRangeMode && endDate != null) {
                    val s = minOf(startDate!!, endDate!!)
                    val e = maxOf(startDate!!, endDate!!)
                    "Gastos del $s al $e"
                } else {
                    "Gastos del $startDate"
                }
                
                Text(headerText, style = MaterialTheme.typography.titleMedium, modifier = Modifier.padding(bottom = 8.dp))
                if (expenses.isEmpty()) {
                    Text("No hay gastos registrados en esta fecha.")
                } else {
                    LazyColumn(modifier = Modifier.fillMaxWidth().weight(1f)) {
                        items(items = expenses, key = { it.id }) { expense ->
                            ExpenseCard(expense = expense)
                        }
                    }
                }
            } else {
                Text("Selecciona ${if (isRangeMode) "un rango de fechas" else "una fecha"} para ver los gastos.")
            }
        }
    }
}
