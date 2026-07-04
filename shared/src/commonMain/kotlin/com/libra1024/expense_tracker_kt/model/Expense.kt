package com.libra1024.expense_tracker_kt.model

data class Expense(
    val id: String,
    val amount: Double,
    val category: String,
    val description: String,
    val date: String,
    val syncStatus: Int = 0
)
