package com.libra1024.expense_tracker_kt.service

import com.libra1024.expense_tracker_kt.model.Expense
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.map

class ExpenseService {
    // Mock Data Initializer
    private val initialMockData = listOf(
        Expense(id = "1", amount = 15.50, category = "Comida", description = "Almuerzo", date = "2026-07-04", paymentMethod = "Efectivo"),
        Expense(id = "2", amount = 45.00, category = "Transporte", description = "Gasolina", date = "2026-07-04", paymentMethod = "Tarjeta"),
        Expense(id = "3", amount = 120.00, category = "Entretenimiento", description = "Cine", date = "2026-07-03", paymentMethod = "Tarjeta"),
        Expense(id = "4", amount = 5.00, category = "Comida", description = "Café", date = "2026-07-03", paymentMethod = "Efectivo"),
        Expense(id = "5", amount = 80.00, category = "Compras", description = "Ropa", date = "2026-07-01", paymentMethod = "Tarjeta")
    )

    private val _expenses = MutableStateFlow<List<Expense>>(initialMockData)
    val expenses: StateFlow<List<Expense>> = _expenses.asStateFlow()

    private val _categories = MutableStateFlow<List<String>>(listOf("Comida", "Transporte", "Entretenimiento", "Compras"))
    val categories: StateFlow<List<String>> = _categories.asStateFlow()

    private val _paymentMethods = MutableStateFlow<List<String>>(listOf("Efectivo", "Tarjeta", "Transferencia"))
    val paymentMethods: StateFlow<List<String>> = _paymentMethods.asStateFlow()

    private val _appTheme = MutableStateFlow<String>("Sistema")
    val appTheme: StateFlow<String> = _appTheme.asStateFlow()

    private val _dailyLimit = MutableStateFlow<Double>(50.0) // Default $50/day
    val dailyLimit: StateFlow<Double> = _dailyLimit.asStateFlow()

    private val _appLanguage = MutableStateFlow<String>("es")
    val appLanguage: StateFlow<String> = _appLanguage.asStateFlow()

    fun setLanguage(language: String) {
        _appLanguage.value = language
    }

    fun setDailyLimit(limit: Double) {
        _dailyLimit.value = limit
    }

    fun addExpense(expense: Expense) {
        val currentList = _expenses.value.toMutableList()
        currentList.add(expense)
        _expenses.value = currentList
    }

    fun addCategory(category: String) {
        if (category.isNotBlank() && !_categories.value.contains(category)) {
            _categories.value = _categories.value + category
        }
    }

    fun addPaymentMethod(method: String) {
        if (method.isNotBlank() && !_paymentMethods.value.contains(method)) {
            _paymentMethods.value = _paymentMethods.value + method
        }
    }

    fun setTheme(theme: String) {
        _appTheme.value = theme
    }

    fun getExpenses(): List<Expense> {
        return _expenses.value.sortedByDescending { it.date }
    }

    fun getExpenseById(id: String): Expense? {
        return _expenses.value.find { it.id == id }
    }

    fun getExpensesFiltered(startDate: String? = null, endDate: String? = null, category: String? = null): List<Expense> {
        var filtered = _expenses.value
        if (startDate != null && endDate != null) {
            filtered = filtered.filter { it.date in startDate..endDate }
        } else if (startDate != null) {
            filtered = filtered.filter { it.date.startsWith(startDate) }
        }
        if (category != null && category != "Todas") {
            filtered = filtered.filter { it.category == category }
        }
        return filtered.sortedByDescending { it.date }
    }

    fun observeExpensesFiltered(startDate: String? = null, endDate: String? = null, category: String? = null): Flow<List<Expense>> {
        return _expenses.map { list ->
            var filtered = list
            if (startDate != null && endDate != null) {
                filtered = filtered.filter { it.date in startDate..endDate }
            } else if (startDate != null) {
                filtered = filtered.filter { it.date.startsWith(startDate) }
            }
            if (category != null && category != "Todas") {
                filtered = filtered.filter { it.category == category }
            }
            filtered.sortedByDescending { it.date }
        }
    }
}
