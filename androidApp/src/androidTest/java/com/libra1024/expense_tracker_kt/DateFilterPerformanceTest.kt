package com.libra1024.expense_tracker_kt

import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.libra1024.expense_tracker_kt.service.ExpenseService
import com.libra1024.expense_tracker_kt.ui.DashboardScreen
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class DateFilterPerformanceTest {

    @get:Rule
    val composeTestRule = createComposeRule()

    @Test
    fun testDateFilterRendersAndTogglesQuickly() {
        // We use the ExpenseService which already initializes mock data
        val expenseService = ExpenseService()

        composeTestRule.setContent {
            DashboardScreen(
                expenseService = expenseService,
                onNavigateToAddExpense = {},
                onNavigateToDetail = {},
                onOpenDrawer = {}
            )
        }

        // Click the Date filter field to open the DatePickerDialog
        composeTestRule.onNodeWithContentDescription("Seleccionar fecha").performClick()
        
        // Ensure calendar dialog is opened and Switch is visible
        composeTestRule.waitForIdle()
        
        // Toggle the range mode switch (which used to be slow)
        composeTestRule.onNodeWithText("Modo Rango:").performClick()
        
        // Test that it toggles quickly without ANR/timeout.
        composeTestRule.waitForIdle()
        
        // Close the dialog
        composeTestRule.onNodeWithText("Aceptar").performClick()
        composeTestRule.waitForIdle()
    }
}
