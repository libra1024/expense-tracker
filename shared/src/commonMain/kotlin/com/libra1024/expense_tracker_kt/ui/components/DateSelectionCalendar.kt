package com.libra1024.expense_tracker_kt.ui.components

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.libra1024.expense_tracker_kt.ui.LocalAppStrings
import com.libra1024.expense_tracker_kt.util.stringToEpoch
import com.libra1024.expense_tracker_kt.util.epochToString
import com.libra1024.expense_tracker_kt.util.getCurrentYearAndMonth
import com.libra1024.expense_tracker_kt.util.isDateWithinOrBeforeCurrentMonth
import kotlinx.datetime.Instant
import kotlinx.datetime.TimeZone
import kotlinx.datetime.toLocalDateTime

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DateSelectionCalendar(
    isRangeMode: Boolean,
    onRangeModeChange: (Boolean) -> Unit,
    startDate: String?,
    endDate: String?,
    onStartDateChange: (String?) -> Unit,
    onEndDateChange: (String?) -> Unit
) {
    val currentOnStartDateChange by rememberUpdatedState(onStartDateChange)
    val currentOnEndDateChange by rememberUpdatedState(onEndDateChange)
    val currentOnRangeModeChange by rememberUpdatedState(onRangeModeChange)

    val initialStart = stringToEpoch(startDate)
    val initialEnd = stringToEpoch(endDate)

    val selectableDates = remember(initialStart, initialEnd) {
        object : SelectableDates {
            override fun isSelectableDate(utcTimeMillis: Long): Boolean {
                return isDateWithinOrBeforeCurrentMonth(utcTimeMillis) || 
                       utcTimeMillis == initialStart || 
                       utcTimeMillis == initialEnd
            }

            override fun isSelectableYear(year: Int): Boolean {
                val (currentYear, _) = getCurrentYearAndMonth()
                val startYear = initialStart?.let { Instant.fromEpochMilliseconds(it).toLocalDateTime(TimeZone.UTC).year }
                val endYear = initialEnd?.let { Instant.fromEpochMilliseconds(it).toLocalDateTime(TimeZone.UTC).year }
                return year <= currentYear || year == startYear || year == endYear
            }
        }
    }

    Column {
        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.padding(start = 16.dp, end = 16.dp, top = 16.dp)) {
            Text(LocalAppStrings.current.rangeMode, modifier = Modifier.padding(end = 8.dp))
            Switch(
                checked = isRangeMode,
                onCheckedChange = { 
                    currentOnRangeModeChange(it)
                    // Retain startDate when switching modes to provide a smoother UX
                    currentOnEndDateChange(null)
                }
            )
        }
        val calendarColors = DatePickerDefaults.colors(
            containerColor = MaterialTheme.colorScheme.background,
            titleContentColor = MaterialTheme.colorScheme.onBackground,
            headlineContentColor = MaterialTheme.colorScheme.onBackground,
            weekdayContentColor = MaterialTheme.colorScheme.onSurfaceVariant,
            subheadContentColor = MaterialTheme.colorScheme.onSurfaceVariant,
            yearContentColor = MaterialTheme.colorScheme.onSurfaceVariant,
            currentYearContentColor = MaterialTheme.colorScheme.primary,
            selectedYearContentColor = MaterialTheme.colorScheme.onPrimary,
            selectedYearContainerColor = MaterialTheme.colorScheme.primary,
            dayContentColor = MaterialTheme.colorScheme.onBackground,
            disabledDayContentColor = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.38f),
            selectedDayContentColor = MaterialTheme.colorScheme.onPrimary,
            selectedDayContainerColor = MaterialTheme.colorScheme.primary,
            todayContentColor = MaterialTheme.colorScheme.primary,
            todayDateBorderColor = MaterialTheme.colorScheme.primary,
            dayInSelectionRangeContainerColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.1f),
            dayInSelectionRangeContentColor = MaterialTheme.colorScheme.onBackground
        )
        
        if (isRangeMode) {
            val state = rememberDateRangePickerState(
                initialSelectedStartDateMillis = stringToEpoch(startDate),
                initialSelectedEndDateMillis = stringToEpoch(endDate),
                selectableDates = selectableDates,
                initialDisplayMode = DisplayMode.Input
            )
            
            // Sync from state to parent
            LaunchedEffect(state.selectedStartDateMillis, state.selectedEndDateMillis) {
                val newStart = epochToString(state.selectedStartDateMillis)
                val newEnd = epochToString(state.selectedEndDateMillis)
                if (newStart != startDate) currentOnStartDateChange(newStart)
                if (newEnd != endDate) currentOnEndDateChange(newEnd)
            }
            
            // Sync from parent to state
            LaunchedEffect(startDate, endDate) {
                val newStartMillis = stringToEpoch(startDate)
                val newEndMillis = stringToEpoch(endDate)
                if (state.selectedStartDateMillis != newStartMillis || state.selectedEndDateMillis != newEndMillis) {
                    state.setSelection(newStartMillis, newEndMillis)
                }
            }
            
            DateRangePicker(
                state = state,
                modifier = Modifier.fillMaxWidth(),
                title = null,
                headline = null,
                showModeToggle = true,
                colors = calendarColors
            )
        } else {
            val state = rememberDatePickerState(
                initialSelectedDateMillis = stringToEpoch(startDate),
                selectableDates = selectableDates,
                initialDisplayMode = DisplayMode.Input
            )
            
            // Sync from state to parent
            LaunchedEffect(state.selectedDateMillis) {
                val newStart = epochToString(state.selectedDateMillis)
                if (newStart != startDate) currentOnStartDateChange(newStart)
            }
            
            // Sync from parent to state
            LaunchedEffect(startDate) {
                val newStartMillis = stringToEpoch(startDate)
                if (state.selectedDateMillis != newStartMillis) {
                    state.selectedDateMillis = newStartMillis
                }
            }
            
            DatePicker(
                state = state,
                modifier = Modifier.fillMaxWidth(),
                title = null,
                headline = null,
                showModeToggle = true,
                colors = calendarColors
            )
        }
    }
}
