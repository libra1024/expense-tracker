package com.libra1024.expense_tracker_kt.model

enum class AppTheme {
    SYSTEM, LIGHT, DARK;

    companion object {
        fun fromString(value: String): AppTheme {
            return entries.find { it.name.equals(value, ignoreCase = true) } ?: SYSTEM
        }
    }
}
