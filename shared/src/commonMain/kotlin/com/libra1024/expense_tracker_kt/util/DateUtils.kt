package com.libra1024.expense_tracker_kt.util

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

fun getCurrentYearAndMonth(forcedToday: LocalDate? = null): Pair<Int, Int> {
    val today = forcedToday ?: com.libra1024.expense_tracker_kt.getTodayDate()
    return Pair(today.year, today.monthNumber)
}

fun isDateWithinOrBeforeCurrentMonth(epochMillis: Long, forcedToday: LocalDate? = null): Boolean {
    val (currentYear, currentMonth) = getCurrentYearAndMonth(forcedToday)
    val targetDate = Instant.fromEpochMilliseconds(epochMillis).toLocalDateTime(TimeZone.UTC).date
    
    return targetDate.year < currentYear || (targetDate.year == currentYear && targetDate.monthNumber <= currentMonth)
}

fun isLeapYear(year: Int): Boolean = (year % 4 == 0 && year % 100 != 0) || (year % 400 == 0)

fun getDaysInMonth(year: Int, month: Int): Int {
    return when (month) {
        2 -> if (isLeapYear(year)) 29 else 28
        4, 6, 9, 11 -> 30
        else -> 31
    }
}
