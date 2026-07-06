package com.libra1024.expense_tracker_kt.service

import com.libra1024.expense_tracker_kt.model.Expense
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class ExpenseServiceTest {
    @Test
    fun testAddAndGetExpenses() {
        val service = ExpenseService(useMockData = false)
        // Out of order dates
        service.addExpense(Expense("1", 100.0, "Comida", "Almuerzo", "2026-07-04"))
        service.addExpense(Expense("2", 150.0, "Transporte", "Taxi", "2026-07-06"))
        service.addExpense(Expense("3", 50.0, "Snacks", "Café", "2026-07-05"))
        
        val expenses = service.getExpenses()
        assertEquals(3, expenses.size)
        // Verify descending sorting behavior
        assertEquals("2026-07-06", expenses[0].date)
        assertEquals("2026-07-05", expenses[1].date)
        assertEquals("2026-07-04", expenses[2].date)
    }

    @Test
    fun testGetExpensesFiltered() {
        val service = ExpenseService(useMockData = false)
        service.addExpense(Expense("1", 100.0, "Comida", "", "2026-07-04"))
        service.addExpense(Expense("2", 50.0, "Transporte", "", "2026-07-05"))
        service.addExpense(Expense("3", 20.0, "Transporte", "", "2026-07-06"))

        val filteredByDate = service.getExpensesFiltered(startDate = "2026-07-04")
        assertEquals(1, filteredByDate.size)
        
        val filteredByCategory = service.getExpensesFiltered(category = "Transporte")
        assertEquals(2, filteredByCategory.size)
        // Verify sorting on filtered result
        assertEquals("2026-07-06", filteredByCategory[0].date)
        assertEquals("2026-07-05", filteredByCategory[1].date)
        
        // Test bypassing category filter with null
        val noFilter = service.getExpensesFiltered(category = null)
        assertEquals(3, noFilter.size)
    }
}
