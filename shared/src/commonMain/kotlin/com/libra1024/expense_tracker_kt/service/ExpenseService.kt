package com.libra1024.expense_tracker_kt.service

import com.libra1024.expense_tracker_kt.model.Expense

class ExpenseService {
    // Note: This is a single-threaded stub meant to be replaced by a real database. It is not thread-safe.
    private val expenses = mutableListOf<Expense>()

    fun addExpense(expense: Expense) {
        expenses.add(expense)
    }

    fun getExpenses(): List<Expense> {
        return expenses.sortedByDescending { it.date }
    }

    fun getExpensesFiltered(dateStr: String? = null, category: String? = null): List<Expense> {
        var filtered = expenses.toList()
        if (dateStr != null) {
            filtered = filtered.filter { it.date.startsWith(dateStr) }
        }
        if (category != null) {
            filtered = filtered.filter { it.category == category }
        }
        return filtered.sortedByDescending { it.date }
    }
}
