package com.libra1024.expense_tracker_kt.ui

import androidx.compose.runtime.staticCompositionLocalOf

data class AppStrings(
    val appTitle: String = "Expense Tracker",
    val myExpenses: String = "Mis Gastos",
    val calendar: String = "Calendario",
    val settings: String = "Ajustes",
    val addExpense: String = "Agregar Gasto",
    val expenseDetail: String = "Detalle del Gasto",
    val save: String = "Guardar",
    val cancel: String = "Cancelar",
    val ok: String = "Aceptar",
    val clear: String = "Limpiar",
    val menu: String = "Menú",
    val applyChanges: String = "Aplicar Cambios",
    val category: String = "Categoría",
    val date: String = "Fecha",
    val amount: String = "Monto",
    val description: String = "Descripción",
    val all: String = "Todas",
    val rangeMode: String = "Modo Rango:",
    val noExpensesFlt: String = "No tienes gastos registrados con este filtro.",
    val noExpensesDate: String = "No hay gastos registrados en esta fecha.",
    val selectDateToView: String = "Selecciona una fecha o rango para ver los gastos.",
    val selectDate: String = "Seleccionar fecha",
    val dailyLimit: String = "Meta de Ahorro",
    val dailyLimitAmount: String = "Límite Diario ($)",
    val theme: String = "Tema",
    val language: String = "Idioma",
    val sysTheme: String = "Sistema",
    val lightTheme: String = "Claro",
    val darkTheme: String = "Oscuro",
    val prevMonth: String = "Mes anterior",
    val nextMonth: String = "Mes siguiente",
    val expensesFromTo: (String, String) -> String = { s, e -> "Gastos del \$s al \$e" },
    val expensesOf: (String) -> String = { d -> "Gastos del $d" },
    val back: String = "Atrás",
    val expenseNotFound: String = "Gasto no encontrado.",
    val paymentMethod: String = "Método de Pago"
)

val esStrings = AppStrings()

val enStrings = AppStrings(
    appTitle = "Expense Tracker",
    myExpenses = "My Expenses",
    calendar = "Calendar",
    settings = "Settings",
    addExpense = "Add Expense",
    expenseDetail = "Expense Detail",
    save = "Save",
    cancel = "Cancel",
    ok = "OK",
    clear = "Clear",
    menu = "Menu",
    applyChanges = "Apply Changes",
    category = "Category",
    date = "Date",
    amount = "Amount",
    description = "Description",
    all = "All",
    rangeMode = "Range Mode:",
    noExpensesFlt = "No expenses recorded with this filter.",
    noExpensesDate = "No expenses recorded on this date.",
    selectDateToView = "Select a date or range to view expenses.",
    selectDate = "Select date",
    dailyLimit = "Savings Goal",
    dailyLimitAmount = "Daily Limit ($)",
    theme = "Theme",
    language = "Language",
    sysTheme = "System",
    lightTheme = "Light",
    darkTheme = "Dark",
    prevMonth = "Previous Month",
    nextMonth = "Next Month",
    expensesFromTo = { s, e -> "Expenses from $s to $e" },
    expensesOf = { d -> "Expenses of $d" },
    back = "Back",
    expenseNotFound = "Expense not found.",
    paymentMethod = "Payment Method"
)

fun getStrings(language: String): AppStrings {
    return if (language.lowercase().startsWith("en")) enStrings else esStrings
}

val LocalAppStrings = staticCompositionLocalOf { esStrings }
