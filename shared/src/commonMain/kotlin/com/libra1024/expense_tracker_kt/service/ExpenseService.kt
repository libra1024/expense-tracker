package com.libra1024.expense_tracker_kt.service

import com.libra1024.expense_tracker_kt.getPlatformLanguage
import com.libra1024.expense_tracker_kt.model.AppTheme
import com.libra1024.expense_tracker_kt.model.Expense
import com.libra1024.expense_tracker_kt.ui.getStrings
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.map

class ExpenseService(useMockData: Boolean = true) {
    private val initialStrings = getStrings(getPlatformLanguage())

    private val _expenses = MutableStateFlow<List<Expense>>(emptyList())
    val expenses: StateFlow<List<Expense>> = _expenses.asStateFlow()

    private val _categories = MutableStateFlow<List<String>>(
        listOf(
            initialStrings.defaultCategoryFood, 
            initialStrings.defaultCategoryTransport, 
            initialStrings.defaultCategoryEntertainment, 
            initialStrings.defaultCategoryShopping
        )
    )
    val categories: StateFlow<List<String>> = _categories.asStateFlow()

    private val _paymentMethods = MutableStateFlow<List<String>>(
        listOf(
            initialStrings.pmCash, 
            initialStrings.pmDebitCard, 
            initialStrings.pmCreditCard, 
            initialStrings.pmTransfer
        )
    )
    val paymentMethods: StateFlow<List<String>> = _paymentMethods.asStateFlow()


    init {
        if (useMockData) {
            val mockData = mutableListOf<Expense>()
            val dates = listOf("2026-06-15", "2026-06-20", "2026-06-28", "2026-07-02", "2026-07-05")
            val amounts = listOf(15.5, 30.0, 120.0, 8.75, 45.0)
            
            for (i in dates.indices) {
                mockData.add(
                    Expense(
                        id = "mock_${i}",
                        amount = amounts[i],
                        category = _categories.value[i % _categories.value.size],
                        description = "Mock expense ${i}",
                        date = dates[i],
                        paymentMethod = _paymentMethods.value[i % _paymentMethods.value.size]
                    )
                )
            }
            _expenses.value = mockData
        }
    }

    private val _appTheme = MutableStateFlow<AppTheme>(AppTheme.SYSTEM)
    val appTheme: StateFlow<AppTheme> = _appTheme.asStateFlow()

    private val _dailyLimit = MutableStateFlow<Double>(50.0) // Default $50/day
    val dailyLimit: StateFlow<Double> = _dailyLimit.asStateFlow()

    private val _appLanguage = MutableStateFlow<String>(getPlatformLanguage())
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

    fun setTheme(theme: AppTheme) {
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
