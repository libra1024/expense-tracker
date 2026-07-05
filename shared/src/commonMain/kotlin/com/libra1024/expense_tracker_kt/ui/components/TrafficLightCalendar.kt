package com.libra1024.expense_tracker_kt.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.libra1024.expense_tracker_kt.model.Expense
import kotlin.time.Clock
import kotlinx.datetime.LocalDate
import kotlinx.datetime.TimeZone
import kotlinx.datetime.todayIn
import kotlinx.datetime.isoDayNumber

fun isLeapYear(year: Int): Boolean {
    return year % 4 == 0 && (year % 100 != 0 || year % 400 == 0)
}

fun getDaysInMonth(year: Int, month: Int): Int {
    return when (month) {
        2 -> if (isLeapYear(year)) 29 else 28
        4, 6, 9, 11 -> 30
        else -> 31
    }
}

val monthNames = listOf(
    "Enero", "Febrero", "Marzo", "Abril", "Mayo", "Junio",
    "Julio", "Agosto", "Septiembre", "Octubre", "Noviembre", "Diciembre"
)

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
    val today = Clock.System.todayIn(TimeZone.currentSystemDefault())
    var currentYear by remember { mutableStateOf(today.year) }
    var currentMonth by remember { mutableStateOf(today.monthNumber) }

    Column(modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(bottom = 16.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = {
                if (currentMonth == 1) {
                    currentMonth = 12
                    currentYear--
                } else {
                    currentMonth--
                }
            }) {
                Icon(Icons.AutoMirrored.Filled.KeyboardArrowLeft, contentDescription = "Mes anterior")
            }
            
            Text(
                text = "${monthNames[currentMonth - 1]} $currentYear",
                style = MaterialTheme.typography.titleMedium
            )
            
            IconButton(onClick = {
                if (currentMonth == 12) {
                    currentMonth = 1
                    currentYear++
                } else {
                    currentMonth++
                }
            }) {
                Icon(Icons.AutoMirrored.Filled.KeyboardArrowRight, contentDescription = "Mes siguiente")
            }
        }
        
        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.padding(bottom = 16.dp)) {
            Text("Modo Rango:", modifier = Modifier.padding(end = 8.dp))
            Switch(
                checked = isRangeMode,
                onCheckedChange = { 
                    onRangeModeChange(it)
                    onStartDateChange(null)
                    onEndDateChange(null)
                }
            )
        }
        
        val daysInMonth = getDaysInMonth(currentYear, currentMonth)
        val firstDayOfMonth = LocalDate(currentYear, currentMonth, 1)
        val firstDayOfWeek = firstDayOfMonth.dayOfWeek.isoDayNumber // 1 = Monday
        val emptyCells = firstDayOfWeek - 1 // Start week on Monday

        val totalCells = emptyCells + daysInMonth
        
        LazyVerticalGrid(
            columns = GridCells.Fixed(7), 
            modifier = Modifier.fillMaxWidth().height(300.dp).padding(bottom = 16.dp)
        ) {
            items(listOf("L", "M", "X", "J", "V", "S", "D")) { dayName ->
                Text(
                    text = dayName, 
                    modifier = Modifier.fillMaxWidth().padding(bottom = 8.dp),
                    textAlign = TextAlign.Center,
                    style = MaterialTheme.typography.labelMedium
                )
            }
            
            items(totalCells) { index ->
                if (index < emptyCells) {
                    Box(modifier = Modifier.padding(4.dp).aspectRatio(1f))
                } else {
                    val day = index - emptyCells + 1
                    val dateString = "$currentYear-${currentMonth.toString().padStart(2, '0')}-${day.toString().padStart(2, '0')}"
                    
                    val totalSpent = allExpenses.filter { it.date == dateString }.sumOf { it.amount }
                    val cellColor = when {
                        totalSpent == 0.0 -> Color.Transparent
                        totalSpent < dailyLimit * 0.5 -> Color(0xFF81C784)
                        totalSpent < dailyLimit -> Color(0xFFFFD54F)
                        else -> Color(0xFFE57373)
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
}
