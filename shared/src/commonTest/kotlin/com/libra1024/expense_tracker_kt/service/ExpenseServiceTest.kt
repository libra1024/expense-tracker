package com.libra1024.expense_tracker_kt.service

import com.libra1024.expense_tracker_kt.model.Expense
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class ExpenseServiceTest {
    @Test
    fun testAddAndGetExpenses() {
        val service = ExpenseService()
        val expense = Expense("1", 100.0, "Comida", "Almuerzo", "2026-07-04")
        service.addExpense(expense)
        
        val expenses = service.getExpenses()
        assertEquals(1, expenses.size)
        assertEquals("Comida", expenses[0].category)
    }

    @Test
    fun testGetExpensesFiltered() {
        val service = ExpenseService()
        service.addExpense(Expense("1", 100.0, "Comida", "", "2026-07-04"))
        service.addExpense(Expense("2", 50.0, "Transporte", "", "2026-07-05"))

        val filteredByDate = service.getExpensesFiltered(dateStr = "2026-07-04")
        assertEquals(1, filteredByDate.size)
        
        val filteredByCategory = service.getExpensesFiltered(category = "Transporte")
        assertEquals(1, filteredByCategory.size)
        assertEquals("Transporte", filteredByCategory[0].category)
    }
}
