package com.libra1024.expense_tracker_kt.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.libra1024.expense_tracker_kt.model.Expense

@Composable
fun TrafficLightCalendar(
    allExpenses: List<Expense>,
    dailyLimit: Double,
    isRangeMode: Boolean,
    onRangeModeChange: (Boolean) -> Unit,
    startDate: String?,
    endDate: String?,
    onStartDateChange: (String?) -> Unit,
    onEndDateChange: (String?) -> Unit
) {
    Column(modifier = Modifier.fillMaxWidth()) {
        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.padding(bottom = 8.dp)) {
            Text("Modo Rango:", modifier = Modifier.padding(end = 8.dp))
            Switch(
                checked = isRangeMode,
                onCheckedChange = { 
                    onRangeModeChange(it)
                    // Reset selection when switching modes
                    onStartDateChange(null)
                    onEndDateChange(null)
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
                        dateString >= minOf(startDate, endDate) && dateString <= maxOf(startDate, endDate)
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
                                    onStartDateChange(dateString)
                                    onEndDateChange(null)
                                } else {
                                    onEndDateChange(dateString)
                                }
                            } else {
                                onStartDateChange(dateString)
                                onEndDateChange(null)
                            }
                        },
                    contentAlignment = Alignment.Center
                ) {
                    Text(day.toString(), color = MaterialTheme.colorScheme.onSurface)
                }
            }
        }
    }
}
