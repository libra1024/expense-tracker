# Expense Tracker Migration Implementation Plan

> **For agentic workers:** REQUIRED SUB-SKILL: Use superpowers:subagent-driven-development (recommended) or superpowers:executing-plans to implement this plan task-by-task. Steps use checkbox (`- [ ]`) syntax for tracking.

**Goal:** Migrate the Ionic React Expense Tracker app to a Compose Multiplatform app.

**Architecture:** We will use Compose Multiplatform for the UI. The state will be managed by a common service layer. To establish the foundation, we will start with an in-memory `ExpenseService` to manage the domain logic. A navigation system will be set up to route between Dashboard, Add Expense, Calendar, and Settings.

**Tech Stack:** Kotlin Multiplatform, Compose Multiplatform, Jetbrains Navigation Compose.

---

### Task 1: Add Navigation Dependency

**Files:**
- Modify: `gradle/libs.versions.toml:1-41`
- Modify: `shared/build.gradle.kts:37-55`

- [ ] **Step 1: Add Navigation dependency to TOML**

Open `gradle/libs.versions.toml` and add the navigation library.

```toml
# Add to [versions]
navigationCompose = "2.8.0-alpha10"

# Add to [libraries]
navigation-compose = { module = "org.jetbrains.androidx.navigation:navigation-compose", version.ref = "navigationCompose" }
```

- [ ] **Step 2: Add Navigation dependency to build.gradle.kts**

Open `shared/build.gradle.kts` and add it to `commonMain.dependencies`.

```kotlin
        commonMain.dependencies {
            implementation(libs.compose.runtime)
            implementation(libs.compose.foundation)
            implementation(libs.compose.material3)
            implementation(libs.compose.ui)
            implementation(libs.compose.components.resources)
            implementation(libs.compose.uiToolingPreview)
            implementation(libs.androidx.lifecycle.viewmodelCompose)
            implementation(libs.androidx.lifecycle.runtimeCompose)
            implementation(libs.navigation.compose)
        }
```

- [ ] **Step 3: Sync project and Commit**

```bash
./gradlew build -x test
git add gradle/libs.versions.toml shared/build.gradle.kts
git commit -m "chore: add navigation compose dependency"
```

### Task 2: Create Expense Model and Service

**Files:**
- Create: `shared/src/commonMain/kotlin/com/libra1024/expense_tracker_kt/model/Expense.kt`
- Create: `shared/src/commonMain/kotlin/com/libra1024/expense_tracker_kt/service/ExpenseService.kt`
- Test: `shared/src/commonTest/kotlin/com/libra1024/expense_tracker_kt/service/ExpenseServiceTest.kt`

- [ ] **Step 1: Write the failing test**

```kotlin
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
```

- [ ] **Step 2: Run test to verify it fails**

Run: `./gradlew :shared:cleanTestDebugUnitTest :shared:testDebugUnitTest --tests "com.libra1024.expense_tracker_kt.service.ExpenseServiceTest"`
Expected: FAIL with compilation error (Expense and ExpenseService not defined)

- [ ] **Step 3: Write minimal implementation**

Create `shared/src/commonMain/kotlin/com/libra1024/expense_tracker_kt/model/Expense.kt`:
```kotlin
package com.libra1024.expense_tracker_kt.model

data class Expense(
    val id: String,
    val amount: Double,
    val category: String,
    val description: String,
    val date: String,
    val syncStatus: Int = 0
)
```

Create `shared/src/commonMain/kotlin/com/libra1024/expense_tracker_kt/service/ExpenseService.kt`:
```kotlin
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
```

- [ ] **Step 4: Run test to verify it passes**

Run: `./gradlew :shared:cleanTestDebugUnitTest :shared:testDebugUnitTest --tests "com.libra1024.expense_tracker_kt.service.ExpenseServiceTest"`
Expected: PASS

- [ ] **Step 5: Commit**

```bash
git add shared/src/commonMain/kotlin/com/libra1024/expense_tracker_kt/model/Expense.kt
git add shared/src/commonMain/kotlin/com/libra1024/expense_tracker_kt/service/
git add shared/src/commonTest/kotlin/com/libra1024/expense_tracker_kt/service/
git commit -m "feat: add Expense model and service"
```

### Task 3: Setup App Navigation

**Files:**
- Modify: `shared/src/commonMain/kotlin/com/libra1024/expense_tracker_kt/App.kt`

- [ ] **Step 1: Write the failing test**

We will skip standard unit tests for Compose UI routing here, relying on manual verification for the setup.

- [ ] **Step 2: Run test to verify it fails**

N/A

- [ ] **Step 3: Write minimal implementation**

Modify `shared/src/commonMain/kotlin/com/libra1024/expense_tracker_kt/App.kt`:
```kotlin
package com.libra1024.expense_tracker_kt

import androidx.compose.foundation.layout.padding
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.libra1024.expense_tracker_kt.service.ExpenseService

@Composable
fun App() {
    MaterialTheme {
        val navController = rememberNavController()
        val expenseService = remember { ExpenseService() }

        Scaffold { innerPadding ->
            NavHost(
                navController = navController,
                startDestination = "dashboard",
                modifier = Modifier.padding(innerPadding)
            ) {
                composable("dashboard") {
                    Text("Dashboard Screen")
                }
                composable("add_expense") {
                    Text("Add Expense Screen")
                }
                composable("calendar") {
                    Text("Calendar Screen")
                }
                composable("settings") {
                    Text("Settings Screen")
                }
            }
        }
    }
}
```

- [ ] **Step 4: Run test to verify it passes**

Run: `./gradlew :shared:assembleDebug`
Expected: Build SUCCESS

- [ ] **Step 5: Commit**

```bash
git add shared/src/commonMain/kotlin/com/libra1024/expense_tracker_kt/App.kt
git commit -m "feat: setup navigation in App composable"
```

### Task 4: Implement Dashboard Screen

**Files:**
- Create: `shared/src/commonMain/kotlin/com/libra1024/expense_tracker_kt/ui/DashboardScreen.kt`
- Modify: `shared/src/commonMain/kotlin/com/libra1024/expense_tracker_kt/App.kt`

- [ ] **Step 1: Write the failing test**
Skip unit testing for UI. We rely on manual build check.

- [ ] **Step 2: Run test to verify it fails**
N/A

- [ ] **Step 3: Write minimal implementation**

Create `shared/src/commonMain/kotlin/com/libra1024/expense_tracker_kt/ui/DashboardScreen.kt`:
```kotlin
package com.libra1024.expense_tracker_kt.ui

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.libra1024.expense_tracker_kt.service.ExpenseService

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DashboardScreen(
    expenseService: ExpenseService,
    onNavigateToAddExpense: () -> Unit
) {
    var categoryFilter by remember { mutableStateOf("Todas") }
    val expenses = remember(categoryFilter) { expenseService.getExpensesFiltered(category = categoryFilter) }

    Scaffold(
        topBar = { TopAppBar(title = { Text("Mis Gastos") }) },
        floatingActionButton = {
            FloatingActionButton(onClick = onNavigateToAddExpense) {
                Text("+")
            }
        }
    ) { padding ->
        Column(modifier = Modifier.padding(padding).fillMaxSize().padding(16.dp)) {
            // Very simple filter dropdown mock
            Text("Categoría: $categoryFilter")
            Row(modifier = Modifier.padding(bottom = 16.dp)) {
                Button(onClick = { categoryFilter = "Todas" }) { Text("Todas") }
                Spacer(Modifier.width(8.dp))
                Button(onClick = { categoryFilter = "Comida" }) { Text("Comida") }
            }

            if (expenses.isEmpty()) {
                Text("No tienes gastos registrados con este filtro.")
            } else {
                LazyColumn {
                    items(expenses) { expense ->
                        Card(modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp)) {
                            Column(modifier = Modifier.padding(16.dp)) {
                                Text(expense.category, style = MaterialTheme.typography.titleMedium)
                                Text(expense.date, style = MaterialTheme.typography.bodySmall)
                                Text("$${expense.amount}", color = MaterialTheme.colorScheme.primary)
                            }
                        }
                    }
                }
            }
        }
    }
}
```

Modify `shared/src/commonMain/kotlin/com/libra1024/expense_tracker_kt/App.kt` to use it:
```kotlin
// ... imports ...
import com.libra1024.expense_tracker_kt.ui.DashboardScreen

@Composable
fun App() {
// ... inside NavHost:
                composable("dashboard") {
                    DashboardScreen(
                        expenseService = expenseService,
                        onNavigateToAddExpense = { navController.navigate("add_expense") }
                    )
                }
// ...
```

- [ ] **Step 4: Run test to verify it passes**
Run: `./gradlew :shared:assembleDebug`
Expected: Build SUCCESS

- [ ] **Step 5: Commit**
```bash
git add shared/src/commonMain/kotlin/com/libra1024/expense_tracker_kt/ui/DashboardScreen.kt shared/src/commonMain/kotlin/com/libra1024/expense_tracker_kt/App.kt
git commit -m "feat: implement DashboardScreen"
```

### Task 5: Implement Add Expense Screen

**Files:**
- Create: `shared/src/commonMain/kotlin/com/libra1024/expense_tracker_kt/ui/AddExpenseScreen.kt`
- Modify: `shared/src/commonMain/kotlin/com/libra1024/expense_tracker_kt/App.kt`

- [ ] **Step 1: Write the failing test**
Skip unit testing for UI. 

- [ ] **Step 2: Run test to verify it fails**
N/A

- [ ] **Step 3: Write minimal implementation**

Create `shared/src/commonMain/kotlin/com/libra1024/expense_tracker_kt/ui/AddExpenseScreen.kt`:
```kotlin
package com.libra1024.expense_tracker_kt.ui

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.libra1024.expense_tracker_kt.model.Expense
import com.libra1024.expense_tracker_kt.service.ExpenseService
import kotlin.uuid.ExperimentalUuidApi
import kotlin.uuid.Uuid

@OptIn(ExperimentalMaterial3Api::class, ExperimentalUuidApi::class)
@Composable
fun AddExpenseScreen(
    expenseService: ExpenseService,
    onNavigateBack: () -> Unit
) {
    var amount by remember { mutableStateOf("") }
    var category by remember { mutableStateOf("Comida") }
    var description by remember { mutableStateOf("") }

    Scaffold(
        topBar = { TopAppBar(title = { Text("Registrar Gasto") }) }
    ) { padding ->
        Column(modifier = Modifier.padding(padding).padding(16.dp).fillMaxSize()) {
            OutlinedTextField(
                value = amount,
                onValueChange = { amount = it },
                label = { Text("Monto") },
                modifier = Modifier.fillMaxWidth().padding(bottom = 8.dp)
            )
            
            OutlinedTextField(
                value = category,
                onValueChange = { category = it },
                label = { Text("Categoría (Ej: Comida, Transporte)") },
                modifier = Modifier.fillMaxWidth().padding(bottom = 8.dp)
            )

            OutlinedTextField(
                value = description,
                onValueChange = { description = it },
                label = { Text("Descripción") },
                modifier = Modifier.fillMaxWidth().padding(bottom = 16.dp)
            )

            Button(
                onClick = {
                    val parsedAmount = amount.toDoubleOrNull() ?: 0.0
                    if (parsedAmount > 0) {
                        expenseService.addExpense(
                            Expense(
                                id = Uuid.random().toString(),
                                amount = parsedAmount,
                                category = category,
                                description = description,
                                date = "2026-07-04" // Mock date for now
                            )
                        )
                        onNavigateBack()
                    }
                },
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Guardar")
            }
        }
    }
}
```

Modify `shared/src/commonMain/kotlin/com/libra1024/expense_tracker_kt/App.kt` to use it:
```kotlin
// ... imports ...
import com.libra1024.expense_tracker_kt.ui.AddExpenseScreen

@Composable
fun App() {
// ... inside NavHost:
                composable("add_expense") {
                    AddExpenseScreen(
                        expenseService = expenseService,
                        onNavigateBack = { navController.popBackStack() }
                    )
                }
// ...
```

- [ ] **Step 4: Run test to verify it passes**
Run: `./gradlew :shared:assembleDebug`
Expected: Build SUCCESS

- [ ] **Step 5: Commit**
```bash
git add shared/src/commonMain/kotlin/com/libra1024/expense_tracker_kt/ui/AddExpenseScreen.kt shared/src/commonMain/kotlin/com/libra1024/expense_tracker_kt/App.kt
git commit -m "feat: implement AddExpenseScreen"
```
