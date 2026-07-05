package com.libra1024.expense_tracker_kt

interface Platform {
    val name: String
}

expect fun getPlatform(): Platform

expect fun getPlatformLanguage(): String