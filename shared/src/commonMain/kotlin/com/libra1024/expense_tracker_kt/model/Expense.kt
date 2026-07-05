package com.libra1024.expense_tracker_kt.model

data class Expense(
    val id: String,
    val amount: Double,
    val category: String,
    val description: String,
    // The date should be in ISO-8601 string format (e.g., "YYYY-MM-DD") as filtering and sorting logic relies on this format.
    val date: String,
    val paymentMethod: String = "Efectivo",
    val syncStatus: Int = 0
)
