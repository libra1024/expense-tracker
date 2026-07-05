package com.libra1024.expense_tracker_kt.util

import kotlinx.datetime.Clock
import kotlinx.datetime.Instant
import kotlinx.datetime.LocalDate
import kotlinx.datetime.TimeZone
import kotlinx.datetime.atStartOfDayIn
import kotlinx.datetime.toLocalDateTime

fun stringToEpoch(dateString: String?): Long? {
    if (dateString == null) return null
    return try {
        LocalDate.parse(dateString).atStartOfDayIn(TimeZone.UTC).toEpochMilliseconds()
    } catch (e: IllegalArgumentException) { null }
}

fun epochToString(epoch: Long?): String? {
    if (epoch == null) return null
    return Instant.fromEpochMilliseconds(epoch).toLocalDateTime(TimeZone.UTC).date.toString()
}

fun getCurrentYearAndMonth(clock: Clock = Clock.System): Pair<Int, Int> {
    val today = clock.now().toLocalDateTime(TimeZone.currentSystemDefault()).date
    return Pair(today.year, today.monthNumber)
}

fun isDateWithinOrBeforeCurrentMonth(epochMillis: Long, clock: Clock = Clock.System): Boolean {
    val (currentYear, currentMonth) = getCurrentYearAndMonth(clock)
    val targetDate = Instant.fromEpochMilliseconds(epochMillis).toLocalDateTime(TimeZone.UTC).date
    
    return targetDate.year < currentYear || (targetDate.year == currentYear && targetDate.monthNumber <= currentMonth)
}
