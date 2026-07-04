package com.libra1024.expense_tracker_kt.service

import com.libra1024.expense_tracker_kt.model.Expense

class ExpenseService {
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
        if (category != null && category != "Todas") {
            filtered = filtered.filter { it.category == category }
        }
        return filtered.sortedByDescending { it.date }
    }
}
