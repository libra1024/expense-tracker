# Port Ionic UI to Kotlin Multiplatform Implementation Plan

> **For agentic workers:** REQUIRED SUB-SKILL: Use superpowers:subagent-driven-development (recommended) or superpowers:executing-plans to implement this plan task-by-task. Steps use checkbox (`- [ ]`) syntax for tracking.

**Goal:** Port the UI features from the Ionic `expense-tracker` app to the `expense-tracker-kt` Compose Multiplatform app to achieve feature parity in UI.

**Architecture:** We will use Compose Material 3 components to implement the Drawer Navigation, Dropdown menus, Date Pickers, and missing screens (Calendar and Settings).

**Tech Stack:** Kotlin, Compose Multiplatform, Material 3

---

### Task 1: Setup Drawer Navigation

**Files:**
- Modify: `shared/src/commonMain/kotlin/com/libra1024/expense_tracker_kt/App.kt`

- [ ] **Step 1: Write the Drawer Content composable**

```kotlin
// Inside App.kt (or a new file, but putting it in App.kt is fine for now)
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material.icons.filled.List
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.DrawerState
import androidx.compose.material3.Icon
import androidx.compose.material3.ModalDrawerSheet
import androidx.compose.material3.NavigationDrawerItem
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.launch

@Composable
fun AppDrawer(
    currentRoute: String,
    navigateTo: (String) -> Unit,
    closeDrawer: () -> Unit,
    coroutineScope: CoroutineScope
) {
    ModalDrawerSheet {
        Spacer(Modifier.height(12.dp))
        NavigationDrawerItem(
            icon = { Icon(Icons.Default.List, contentDescription = null) },
            label = { Text("Mis Gastos") },
            selected = currentRoute == "dashboard",
            onClick = { navigateTo("dashboard"); coroutineScope.launch { closeDrawer() } }
        )
        NavigationDrawerItem(
            icon = { Icon(Icons.Default.DateRange, contentDescription = null) },
            label = { Text("Calendario") },
            selected = currentRoute == "calendar",
            onClick = { navigateTo("calendar"); coroutineScope.launch { closeDrawer() } }
        )
        NavigationDrawerItem(
            icon = { Icon(Icons.Default.Settings, contentDescription = null) },
            label = { Text("Ajustes") },
            selected = currentRoute == "settings",
            onClick = { navigateTo("settings"); coroutineScope.launch { closeDrawer() } }
        )
    }
}
```

- [ ] **Step 2: Update App composable to use ModalNavigationDrawer**

```kotlin
// Replace the App composable in App.kt
import androidx.compose.material3.DrawerValue
import androidx.compose.material3.ModalNavigationDrawer
import androidx.compose.material3.rememberDrawerState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberCoroutineScope
import androidx.navigation.compose.currentBackStackEntryAsState

@Composable
fun App() {
    MaterialTheme {
        val navController = rememberNavController()
        val expenseService = remember { ExpenseService() }
        val drawerState = rememberDrawerState(initialValue = DrawerValue.Closed)
        val coroutineScope = rememberCoroutineScope()
        val navBackStackEntry by navController.currentBackStackEntryAsState()
        val currentRoute = navBackStackEntry?.destination?.route ?: "dashboard"

        ModalNavigationDrawer(
            drawerState = drawerState,
            drawerContent = {
                AppDrawer(
                    currentRoute = currentRoute,
                    navigateTo = { route ->
                        navController.navigate(route) {
                            popUpTo(navController.graph.startDestinationId) { saveState = true }
                            launchSingleTop = true
                            restoreState = true
                        }
                    },
                    closeDrawer = { drawerState.close() },
                    coroutineScope = coroutineScope
                )
            }
        ) {
            Scaffold { innerPadding ->
                NavHost(
                    navController = navController,
                    startDestination = "dashboard",
                    modifier = Modifier.padding(innerPadding)
                ) {
                    composable("dashboard") {
                        DashboardScreen(
                            expenseService = expenseService,
                            onNavigateToAddExpense = { navController.navigate("add_expense") },
                            onOpenDrawer = { coroutineScope.launch { drawerState.open() } }
                        )
                    }
                    composable("add_expense") {
                        AddExpenseScreen(
                            expenseService = expenseService,
                            onNavigateBack = { navController.popBackStack() }
                        )
                    }
                    composable("calendar") {
                        CalendarScreen(
                            expenseService = expenseService,
                            onOpenDrawer = { coroutineScope.launch { drawerState.open() } }
                        )
                    }
                    composable("settings") {
                        SettingsScreen(
                            onOpenDrawer = { coroutineScope.launch { drawerState.open() } }
                        )
                    }
                }
            }
        }
    }
}
```

### Task 2: Enhance Dashboard Screen

**Files:**
- Modify: `shared/src/commonMain/kotlin/com/libra1024/expense_tracker_kt/ui/DashboardScreen.kt`

- [ ] **Step 1: Update DashboardScreen signature and TopAppBar**

```kotlin
// Update imports and function signature
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DashboardScreen(
    expenseService: ExpenseService,
    onNavigateToAddExpense: () -> Unit,
    onOpenDrawer: () -> Unit
) {
// ...
    Scaffold(
        topBar = { 
            TopAppBar(
                title = { Text("Mis Gastos") },
                navigationIcon = {
                    IconButton(onClick = onOpenDrawer) {
                        Icon(Icons.Default.Menu, contentDescription = "Menu")
                    }
                }
            ) 
        },
// ...
```

- [ ] **Step 2: Add Date Filter and Dropdown for Category**

```kotlin
// Inside DashboardScreen content column
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.TextButton
import androidx.compose.foundation.layout.Arrangement

    var categoryFilter by remember { mutableStateOf<String?>(null) }
    var dateFilter by remember { mutableStateOf<String?>(null) }
    var expandedCategory by remember { mutableStateOf(false) }

    val expenses by remember(categoryFilter, dateFilter) { 
        expenseService.observeExpensesFiltered(dateStr = dateFilter, category = categoryFilter) 
    }.collectAsState(initial = emptyList())

// Replace the Row of category buttons with:
    Row(
        modifier = Modifier.fillMaxWidth().padding(bottom = 16.dp),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        ExposedDropdownMenuBox(
            expanded = expandedCategory,
            onExpandedChange = { expandedCategory = !expandedCategory },
            modifier = Modifier.weight(1f).padding(end = 8.dp)
        ) {
            OutlinedTextField(
                value = categoryFilter ?: "Todas",
                onValueChange = {},
                readOnly = true,
                label = { Text("Categoría") },
                trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expandedCategory) },
                colors = ExposedDropdownMenuDefaults.outlinedTextFieldColors(),
                modifier = Modifier.menuAnchor()
            )
            ExposedDropdownMenu(
                expanded = expandedCategory,
                onDismissRequest = { expandedCategory = false }
            ) {
                listOf(null, "Comida", "Transporte", "Entretenimiento").forEach { selectionOption ->
                    DropdownMenuItem(
                        text = { Text(selectionOption ?: "Todas") },
                        onClick = {
                            categoryFilter = selectionOption
                            expandedCategory = false
                        }
                    )
                }
            }
        }
        
        // Simple manual date filter for now (full date picker can be complex in commonMain)
        OutlinedTextField(
            value = dateFilter ?: "",
            onValueChange = { dateFilter = it.takeIf { it.isNotBlank() } },
            label = { Text("Fecha (YYYY-MM-DD)") },
            modifier = Modifier.weight(1f)
        )
    }
```

- [ ] **Step 3: Update Expense List Item UI**

```kotlin
// Update the Card in LazyColumn
import androidx.compose.ui.Alignment

                        Card(modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp)) {
                            Row(
                                modifier = Modifier.padding(16.dp).fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column {
                                    Text(expense.category, style = MaterialTheme.typography.titleMedium)
                                    Text(expense.date, style = MaterialTheme.typography.bodySmall)
                                }
                                Text(
                                    text = "$${expense.amount}",
                                    color = MaterialTheme.colorScheme.tertiary,
                                    style = MaterialTheme.typography.titleMedium
                                )
                            }
                        }
```

### Task 3: Enhance Add Expense Screen

**Files:**
- Modify: `shared/src/commonMain/kotlin/com/libra1024/expense_tracker_kt/ui/AddExpenseScreen.kt`

- [ ] **Step 1: Use ExposedDropdownMenuBox for Category and multiline description**

```kotlin
// In AddExpenseScreen
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import kotlinx.datetime.Clock
import kotlinx.datetime.TimeZone
import kotlinx.datetime.toLocalDateTime

    var expandedCategory by remember { mutableStateOf(false) }

// Replace the Row of Category buttons with:
            ExposedDropdownMenuBox(
                expanded = expandedCategory,
                onExpandedChange = { expandedCategory = !expandedCategory },
                modifier = Modifier.fillMaxWidth().padding(bottom = 8.dp)
            ) {
                OutlinedTextField(
                    value = category,
                    onValueChange = {},
                    readOnly = true,
                    label = { Text("Categoría") },
                    trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expandedCategory) },
                    colors = ExposedDropdownMenuDefaults.outlinedTextFieldColors(),
                    modifier = Modifier.menuAnchor().fillMaxWidth()
                )
                ExposedDropdownMenu(
                    expanded = expandedCategory,
                    onDismissRequest = { expandedCategory = false }
                ) {
                    listOf("Comida", "Transporte", "Entretenimiento").forEach { selectionOption ->
                        DropdownMenuItem(
                            text = { Text(selectionOption) },
                            onClick = {
                                category = selectionOption
                                expandedCategory = false
                            }
                        )
                    }
                }
            }

// Update the Description OutlinedTextField to be multiline
            OutlinedTextField(
                value = description,
                onValueChange = { description = it },
                label = { Text("Descripción (Opcional)") },
                modifier = Modifier.fillMaxWidth().padding(bottom = 16.dp).height(100.dp),
                maxLines = 3
            )
```

- [ ] **Step 2: Update the save button logic to use current date**

```kotlin
// In the Button onClick:
                onClick = {
                    val amountDouble = amount.toDoubleOrNull() ?: 0.0
                    if (amountDouble > 0) {
                        // Needs kotlinx-datetime dependency, which is usually in KMP projects.
                        // If not available, we can use a hardcoded fallback or simple string.
                        // Assuming kotlinx-datetime is available or fallback to a simple approach.
                        val currentDate = Clock.System.now().toLocalDateTime(TimeZone.currentSystemDefault()).date.toString()
                        
                        val newExpense = Expense(
                            id = kotlin.random.Random.nextInt().toString(),
                            amount = amountDouble,
                            category = category,
                            description = description,
                            date = currentDate 
                        )
                        expenseService.addExpense(newExpense)
                        onNavigateBack()
                    }
                },
```
*Note: Ensure `kotlinx-datetime` is in `build.gradle.kts` for `shared` module, if not, use a simple fallback like `"2026-07-04"` for now or add the dependency.*

### Task 4: Create Calendar Screen

**Files:**
- Create: `shared/src/commonMain/kotlin/com/libra1024/expense_tracker_kt/ui/CalendarScreen.kt`

- [ ] **Step 1: Write CalendarScreen implementation**

```kotlin
package com.libra1024.expense_tracker_kt.ui

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.libra1024.expense_tracker_kt.service.ExpenseService

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CalendarScreen(
    expenseService: ExpenseService,
    onOpenDrawer: () -> Unit
) {
    var dateFilter by remember { mutableStateOf("") }
    val expenses by remember(dateFilter) { 
        expenseService.observeExpensesFiltered(dateStr = dateFilter.takeIf { it.isNotBlank() }) 
    }.collectAsState(initial = emptyList())

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Calendario") },
                navigationIcon = {
                    IconButton(onClick = onOpenDrawer) {
                        Icon(Icons.Default.Menu, contentDescription = "Menu")
                    }
                }
            )
        }
    ) { padding ->
        Column(modifier = Modifier.padding(padding).fillMaxSize().padding(16.dp)) {
            // A simple Date input since a full custom calendar grid is large. 
            // In a real app we'd use a DatePicker or a custom grid.
            OutlinedTextField(
                value = dateFilter,
                onValueChange = { dateFilter = it },
                label = { Text("Seleccionar Fecha (YYYY-MM-DD)") },
                modifier = Modifier.fillMaxWidth().padding(bottom = 16.dp)
            )

            if (dateFilter.isNotBlank()) {
                Text("Gastos del $dateFilter", style = MaterialTheme.typography.titleMedium, modifier = Modifier.padding(bottom = 8.dp))
                if (expenses.isEmpty()) {
                    Text("No hay gastos registrados en esta fecha.")
                } else {
                    LazyColumn {
                        items(items = expenses, key = { it.id }) { expense ->
                            Card(modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp)) {
                                Row(
                                    modifier = Modifier.padding(16.dp).fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column {
                                        Text(expense.category, style = MaterialTheme.typography.titleMedium)
                                        Text(expense.description, style = MaterialTheme.typography.bodySmall)
                                    }
                                    Text(
                                        text = "$${expense.amount}",
                                        color = MaterialTheme.colorScheme.tertiary,
                                        style = MaterialTheme.typography.titleMedium
                                    )
                                }
                            }
                        }
                    }
                }
            } else {
                Text("Ingresa una fecha para ver los gastos.")
            }
        }
    }
}
```

### Task 5: Create Settings Screen

**Files:**
- Create: `shared/src/commonMain/kotlin/com/libra1024/expense_tracker_kt/ui/SettingsScreen.kt`

- [ ] **Step 1: Write SettingsScreen implementation**

```kotlin
package com.libra1024.expense_tracker_kt.ui

import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsScreen(
    onOpenDrawer: () -> Unit
) {
    var selectedLanguage by remember { mutableStateOf("es") }
    var expandedLanguage by remember { mutableStateOf(false) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Ajustes") },
                navigationIcon = {
                    IconButton(onClick = onOpenDrawer) {
                        Icon(Icons.Default.Menu, contentDescription = "Menu")
                    }
                }
            )
        }
    ) { padding ->
        Column(modifier = Modifier.padding(padding).fillMaxSize().padding(16.dp)) {
            
            Text("Idioma", style = MaterialTheme.typography.titleSmall, modifier = Modifier.padding(bottom = 8.dp))
            ExposedDropdownMenuBox(
                expanded = expandedLanguage,
                onExpandedChange = { expandedLanguage = !expandedLanguage },
                modifier = Modifier.fillMaxWidth().padding(bottom = 24.dp)
            ) {
                OutlinedTextField(
                    value = if (selectedLanguage == "es") "Español" else "English",
                    onValueChange = {},
                    readOnly = true,
                    trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expandedLanguage) },
                    colors = ExposedDropdownMenuDefaults.outlinedTextFieldColors(),
                    modifier = Modifier.menuAnchor().fillMaxWidth()
                )
                ExposedDropdownMenu(
                    expanded = expandedLanguage,
                    onDismissRequest = { expandedLanguage = false }
                ) {
                    DropdownMenuItem(
                        text = { Text("Español") },
                        onClick = { selectedLanguage = "es"; expandedLanguage = false }
                    )
                    DropdownMenuItem(
                        text = { Text("English") },
                        onClick = { selectedLanguage = "en"; expandedLanguage = false }
                    )
                }
            }

            Button(
                onClick = { /* Placeholder for Google Login */ },
                modifier = Modifier.fillMaxWidth().padding(bottom = 8.dp)
            ) {
                Text("Iniciar sesión con Google")
            }

            Button(
                onClick = { /* Placeholder for Google Sheets Sync */ },
                modifier = Modifier.fillMaxWidth(),
                enabled = false // Disabled until login is implemented
            ) {
                Text("Sincronizar con Google Sheets")
            }
        }
    }
}
```
