package com.libra1024.expense_tracker_kt.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.libra1024.expense_tracker_kt.model.Expense
import com.libra1024.expense_tracker_kt.ui.LocalAppStrings
import kotlinx.datetime.LocalDate
import kotlinx.coroutines.launch
import com.libra1024.expense_tracker_kt.getTodayDate

fun isLeapYearLocal(year: Int): Boolean = (year % 4 == 0 && year % 100 != 0) || (year % 400 == 0)

fun getDaysInMonthLocal(year: Int, month: Int): Int {
    return when (month) {
        2 -> if (isLeapYearLocal(year)) 29 else 28
        4, 6, 9, 11 -> 30
        else -> 31
    }
}

// Helper to calculate page index from Year/Month
fun getPageIndexFromDate(year: Int, month: Int): Int {
    return (year - 2000) * 12 + (month - 1)
}

// Helper to calculate Year/Month from page index
fun getDateFromPageIndex(page: Int): Pair<Int, Int> {
    val year = 2000 + (page / 12)
    val month = (page % 12) + 1
    return Pair(year, month)
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DateSelectionCalendar(
    expenses: List<Expense>,
    isRangeMode: Boolean,
    onRangeModeChange: (Boolean) -> Unit,
    startDate: String?,
    endDate: String?,
    onStartDateChange: (String?) -> Unit,
    onEndDateChange: (String?) -> Unit,
    dailyLimit: Double = 1000.0
) {
    val today = getTodayDate()
    val initialPage = getPageIndexFromDate(today.year, today.monthNumber)
    
    val pagerState = rememberPagerState(
        initialPage = initialPage,
        pageCount = { (2100 - 2000) * 12 } // 100 years worth of months
    )
    
    val coroutineScope = rememberCoroutineScope()
    
    // Sync current year/month based on pager scroll
    val (currentYear, currentMonth) = getDateFromPageIndex(pagerState.currentPage)

    Column(modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 8.dp),
            horizontalArrangement = Arrangement.SpaceEvenly,
            verticalAlignment = Alignment.CenterVertically
        ) {
            var expandedMonth by remember { mutableStateOf(false) }
            ExposedDropdownMenuBox(
                expanded = expandedMonth,
                onExpandedChange = { expandedMonth = !expandedMonth },
                modifier = Modifier.weight(1f).padding(end = 4.dp)
            ) {
                OutlinedTextField(
                    value = LocalAppStrings.current.monthsList[currentMonth - 1],
                    onValueChange = {},
                    readOnly = true,
                    trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expandedMonth) },
                    modifier = Modifier.menuAnchor().fillMaxWidth(),
                    colors = ExposedDropdownMenuDefaults.outlinedTextFieldColors()
                )
                ExposedDropdownMenu(
                    expanded = expandedMonth,
                    onDismissRequest = { expandedMonth = false }
                ) {
                    LocalAppStrings.current.monthsList.forEachIndexed { index, name ->
                        DropdownMenuItem(
                            text = { Text(name) },
                            onClick = { 
                                expandedMonth = false
                                coroutineScope.launch {
                                    pagerState.animateScrollToPage(getPageIndexFromDate(currentYear, index + 1))
                                }
                            }
                        )
                    }
                }
            }

            var expandedYear by remember { mutableStateOf(false) }
            val yearRange = (today.year - 5)..(today.year + 5)
            ExposedDropdownMenuBox(
                expanded = expandedYear,
                onExpandedChange = { expandedYear = !expandedYear },
                modifier = Modifier.weight(1f).padding(start = 4.dp)
            ) {
                OutlinedTextField(
                    value = currentYear.toString(),
                    onValueChange = {},
                    readOnly = true,
                    trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expandedYear) },
                    modifier = Modifier.menuAnchor().fillMaxWidth(),
                    colors = ExposedDropdownMenuDefaults.outlinedTextFieldColors()
                )
                ExposedDropdownMenu(
                    expanded = expandedYear,
                    onDismissRequest = { expandedYear = false }
                ) {
                    yearRange.forEach { year ->
                        DropdownMenuItem(
                            text = { Text(year.toString()) },
                            onClick = { 
                                expandedYear = false
                                coroutineScope.launch {
                                    pagerState.animateScrollToPage(getPageIndexFromDate(year, currentMonth))
                                }
                            }
                        )
                    }
                }
            }
        }
        
        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.padding(start = 16.dp, bottom = 8.dp)) {
            Text(LocalAppStrings.current.rangeMode, modifier = Modifier.padding(end = 8.dp))
            Switch(
                checked = isRangeMode,
                onCheckedChange = { 
                    onRangeModeChange(it)
                    onEndDateChange(null)
                }
            )
        }
        
        HorizontalPager(
            state = pagerState,
            modifier = Modifier.fillMaxWidth().heightIn(max = 400.dp)
        ) { page ->
            val (pageYear, pageMonth) = getDateFromPageIndex(page)
            
            val daysInMonth = getDaysInMonthLocal(pageYear, pageMonth)
            val firstDayOfMonth = LocalDate(pageYear, pageMonth, 1)
            val firstDayOfWeek = firstDayOfMonth.dayOfWeek.ordinal + 1 // 1 = Monday
            val emptyCells = firstDayOfWeek - 1
            val totalCells = emptyCells + daysInMonth
            
            val primaryContainerColor = MaterialTheme.colorScheme.primaryContainer
            val warningColor = Color(0xFFFFD54F)
            val errorContainerColor = MaterialTheme.colorScheme.errorContainer
            val primaryColor = MaterialTheme.colorScheme.primary

            val expensesByDate = remember(expenses, pageYear, pageMonth) {
                val prefix = "$pageYear-${pageMonth.toString().padStart(2, '0')}"
                expenses.filter { it.date.startsWith(prefix) }.groupBy { it.date }
            }

            val daysOfWeek = LocalAppStrings.current.daysOfWeekList
            LazyVerticalGrid(
                columns = GridCells.Fixed(7), 
                modifier = Modifier.fillMaxWidth().padding(horizontal = 8.dp, vertical = 8.dp),
                userScrollEnabled = false // Disable vertical scroll inside pager if not needed
            ) {
                items(daysOfWeek) { dayName ->
                    Box(
                        modifier = Modifier.padding(4.dp).aspectRatio(1f),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = dayName, 
                            textAlign = TextAlign.Center,
                            style = MaterialTheme.typography.labelMedium
                        )
                    }
                }
                
                items(totalCells) { index ->
                    if (index < emptyCells) {
                        Box(modifier = Modifier.padding(4.dp).aspectRatio(1f))
                    } else {
                        val day = index - emptyCells + 1
                        val dateString = "$pageYear-${pageMonth.toString().padStart(2, '0')}-${day.toString().padStart(2, '0')}"
                        
                        val totalSpent = expensesByDate[dateString]?.sumOf { it.amount } ?: 0.0
                        val cellColor = when {
                            totalSpent <= 0.0 -> Color.Transparent
                            totalSpent < dailyLimit * 0.5 -> primaryContainerColor
                            totalSpent < dailyLimit -> warningColor
                            else -> errorContainerColor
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
                        
                        val isFuture = yearMonthDayGreaterThan(pageYear, pageMonth, day, today.year, today.monthNumber, today.dayOfMonth)
                        
                        val clickableModifier = if (!isFuture) {
                            Modifier.clickable {
                                if (isRangeMode) {
                                    if (startDate == null || (startDate != null && endDate != null)) {
                                        onStartDateChange(dateString)
                                        onEndDateChange(null)
                                    } else {
                                        if (dateString < startDate) {
                                            onEndDateChange(startDate)
                                            onStartDateChange(dateString)
                                        } else {
                                            onEndDateChange(dateString)
                                        }
                                    }
                                } else {
                                    onStartDateChange(dateString)
                                    onEndDateChange(null)
                                }
                            }
                        } else Modifier

                        Box(
                            modifier = Modifier.padding(4.dp).aspectRatio(1f).clip(CircleShape)
                                .background(cellColor)
                                .border(
                                    width = if (isSelected) 2.dp else 0.dp, 
                                    color = if (isSelected) primaryColor else Color.Transparent, 
                                    shape = CircleShape
                                )
                                .then(clickableModifier),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = day.toString(), 
                                color = if (isFuture) MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.38f) else MaterialTheme.colorScheme.onSurface
                            )
                        }
                    }
                }
            }
        }
    }
}

fun yearMonthDayGreaterThan(y1: Int, m1: Int, d1: Int, y2: Int, m2: Int, d2: Int): Boolean {
    if (y1 != y2) return y1 > y2
    if (m1 != m2) return m1 > m2
    return d1 > d2
}
