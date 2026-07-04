package com.libra1024.expense_tracker_kt.service

import com.libra1024.expense_tracker_kt.model.Expense
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.map

class ExpenseService {
    // Note: This is a single-threaded stub meant to be replaced by a real database. It is not thread-safe.
    private val _expenses = MutableStateFlow<List<Expense>>(emptyList())
    val expenses: StateFlow<List<Expense>> = _expenses.asStateFlow()

    fun addExpense(expense: Expense) {
        val currentList = _expenses.value.toMutableList()
        currentList.add(expense)
        _expenses.value = currentList
    }

    fun getExpenses(): List<Expense> {
        return _expenses.value.sortedByDescending { it.date }
    }

    fun getExpensesFiltered(dateStr: String? = null, category: String? = null): List<Expense> {
        var filtered = _expenses.value
        if (dateStr != null) {
            filtered = filtered.filter { it.date.startsWith(dateStr) }
        }
        if (category != null) {
            filtered = filtered.filter { it.category == category }
        }
        return filtered.sortedByDescending { it.date }
    }

    fun observeExpensesFiltered(dateStr: String? = null, category: String? = null): Flow<List<Expense>> {
        return _expenses.map { list ->
            var filtered = list
            if (dateStr != null) {
                filtered = filtered.filter { it.date.startsWith(dateStr) }
            }
            if (category != null) {
                filtered = filtered.filter { it.category == category }
            }
            filtered.sortedByDescending { it.date }
        }
    }
}
