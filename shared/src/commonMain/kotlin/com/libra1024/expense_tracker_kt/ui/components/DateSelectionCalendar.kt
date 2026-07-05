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
    Column {
        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.padding(start = 16.dp, end = 16.dp, top = 16.dp)) {
            Text(LocalAppStrings.current.rangeMode, modifier = Modifier.padding(end = 8.dp))
            Switch(
                checked = isRangeMode,
                onCheckedChange = { 
                    onRangeModeChange(it)
                    onStartDateChange(null)
                    onEndDateChange(null)
                }
            )
        }
        
        if (isRangeMode) {
            val state = rememberDateRangePickerState(
                initialSelectedStartDateMillis = stringToEpoch(startDate),
                initialSelectedEndDateMillis = stringToEpoch(endDate)
            )
            LaunchedEffect(state.selectedStartDateMillis, state.selectedEndDateMillis) {
                val newStart = epochToString(state.selectedStartDateMillis)
                val newEnd = epochToString(state.selectedEndDateMillis)
                if (newStart != startDate) onStartDateChange(newStart)
                if (newEnd != endDate) onEndDateChange(newEnd)
            }
            DateRangePicker(
                state = state,
                modifier = Modifier.fillMaxWidth().height(400.dp),
                title = null,
                headline = null,
                showModeToggle = false
            )
        } else {
            val state = rememberDatePickerState(
                initialSelectedDateMillis = stringToEpoch(startDate)
            )
            LaunchedEffect(state.selectedDateMillis) {
                val newStart = epochToString(state.selectedDateMillis)
                if (newStart != startDate) onStartDateChange(newStart)
            }
            DatePicker(
                state = state,
                modifier = Modifier.fillMaxWidth().height(400.dp),
                title = null,
                headline = null,
                showModeToggle = false
            )
        }
    }
}
