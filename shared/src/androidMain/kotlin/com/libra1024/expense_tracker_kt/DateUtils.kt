package com.libra1024.expense_tracker_kt

import kotlinx.datetime.Clock
import kotlinx.datetime.LocalDate
import kotlinx.datetime.TimeZone
import kotlinx.datetime.todayIn

actual fun getTodayDate(): LocalDate {
    val clock = Clock.System
    return clock.todayIn(TimeZone.currentSystemDefault())
}
