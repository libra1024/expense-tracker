# UI Improvements Implementation Plan

> **For agentic workers:** REQUIRED SUB-SKILL: Use superpowers:subagent-driven-development (recommended) or superpowers:executing-plans to implement this plan task-by-task. Steps use checkbox (`- [ ]`) syntax for tracking.

**Goal:** Refine the UI of the Kotlin Multiplatform expense tracker by extracting a custom `ExpenseCard`, implementing a polished `AppTheme` (Color, Type, Theme), and upgrading the navigation drawer to achieve a premium, modern aesthetic.

**Architecture:** Create a `theme` package to hold UI tokens (`Color.kt`, `Type.kt`, `Theme.kt`). Extract the duplicated card rendering logic from `DashboardScreen` and `CalendarScreen` into a shared `ExpenseCard.kt` component to ensure consistency and easier animation/styling. Enhance `AppDrawer` layout.

**Tech Stack:** Jetpack Compose, Kotlin Multiplatform

---

### Task 1: Setup Theme Layer

**Files:**
- Create: `shared/src/commonMain/kotlin/com/libra1024/expense_tracker_kt/ui/theme/Color.kt`
- Create: `shared/src/commonMain/kotlin/com/libra1024/expense_tracker_kt/ui/theme/Type.kt`
- Create: `shared/src/commonMain/kotlin/com/libra1024/expense_tracker_kt/ui/theme/Theme.kt`
- Modify: `shared/src/commonMain/kotlin/com/libra1024/expense_tracker_kt/App.kt:66-77`

- [ ] **Step 1: Write `Color.kt`**

```kotlin
package com.libra1024.expense_tracker_kt.ui.theme

import androidx.compose.ui.graphics.Color

val md_theme_light_primary = Color(0xFF6750A4)
val md_theme_light_onPrimary = Color(0xFFFFFFFF)
val md_theme_light_primaryContainer = Color(0xFFEADDFF)
val md_theme_light_onPrimaryContainer = Color(0xFF21005D)
val md_theme_light_secondary = Color(0xFF625B71)
val md_theme_light_onSecondary = Color(0xFFFFFFFF)
val md_theme_light_secondaryContainer = Color(0xFFE8DEF8)
val md_theme_light_onSecondaryContainer = Color(0xFF1D192B)
val md_theme_light_tertiary = Color(0xFF7D5260)
val md_theme_light_onTertiary = Color(0xFFFFFFFF)
val md_theme_light_tertiaryContainer = Color(0xFFFFD8E4)
val md_theme_light_onTertiaryContainer = Color(0xFF31111D)
val md_theme_light_background = Color(0xFFFFFBFE)
val md_theme_light_onBackground = Color(0xFF1C1B1F)
val md_theme_light_surface = Color(0xFFFFFBFE)
val md_theme_light_onSurface = Color(0xFF1C1B1F)

val md_theme_dark_primary = Color(0xFFD0BCFF)
val md_theme_dark_onPrimary = Color(0xFF381E72)
val md_theme_dark_primaryContainer = Color(0xFF4F378B)
val md_theme_dark_onPrimaryContainer = Color(0xFFEADDFF)
val md_theme_dark_secondary = Color(0xFFCCC2DC)
val md_theme_dark_onSecondary = Color(0xFF332D41)
val md_theme_dark_secondaryContainer = Color(0xFF4A4458)
val md_theme_dark_onSecondaryContainer = Color(0xFFE8DEF8)
val md_theme_dark_tertiary = Color(0xFFEFB8C8)
val md_theme_dark_onTertiary = Color(0xFF492532)
val md_theme_dark_tertiaryContainer = Color(0xFF633B48)
val md_theme_dark_onTertiaryContainer = Color(0xFFFFD8E4)
val md_theme_dark_background = Color(0xFF1C1B1F)
val md_theme_dark_onBackground = Color(0xFFE6E1E5)
val md_theme_dark_surface = Color(0xFF1C1B1F)
val md_theme_dark_onSurface = Color(0xFFE6E1E5)
```

- [ ] **Step 2: Write `Type.kt`**

```kotlin
package com.libra1024.expense_tracker_kt.ui.theme

import androidx.compose.material3.Typography
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp

val AppTypography = Typography(
    titleLarge = TextStyle(
        fontFamily = FontFamily.Default,
        fontWeight = FontWeight.Bold,
        fontSize = 22.sp,
        lineHeight = 28.sp,
        letterSpacing = 0.sp
    ),
    titleMedium = TextStyle(
        fontFamily = FontFamily.Default,
        fontWeight = FontWeight.Medium,
        fontSize = 16.sp,
        lineHeight = 24.sp,
        letterSpacing = 0.15.sp
    ),
    bodyMedium = TextStyle(
        fontFamily = FontFamily.Default,
        fontWeight = FontWeight.Normal,
        fontSize = 14.sp,
        lineHeight = 20.sp,
        letterSpacing = 0.25.sp
    )
)
```

- [ ] **Step 3: Write `Theme.kt`**

```kotlin
package com.libra1024.expense_tracker_kt.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable

private val LightColors = lightColorScheme(
    primary = md_theme_light_primary,
    onPrimary = md_theme_light_onPrimary,
    primaryContainer = md_theme_light_primaryContainer,
    onPrimaryContainer = md_theme_light_onPrimaryContainer,
    secondary = md_theme_light_secondary,
    onSecondary = md_theme_light_onSecondary,
    secondaryContainer = md_theme_light_secondaryContainer,
    onSecondaryContainer = md_theme_light_onSecondaryContainer,
    tertiary = md_theme_light_tertiary,
    onTertiary = md_theme_light_onTertiary,
    tertiaryContainer = md_theme_light_tertiaryContainer,
    onTertiaryContainer = md_theme_light_onTertiaryContainer,
    background = md_theme_light_background,
    onBackground = md_theme_light_onBackground,
    surface = md_theme_light_surface,
    onSurface = md_theme_light_onSurface
)

private val DarkColors = darkColorScheme(
    primary = md_theme_dark_primary,
    onPrimary = md_theme_dark_onPrimary,
    primaryContainer = md_theme_dark_primaryContainer,
    onPrimaryContainer = md_theme_dark_onPrimaryContainer,
    secondary = md_theme_dark_secondary,
    onSecondary = md_theme_dark_onSecondary,
    secondaryContainer = md_theme_dark_secondaryContainer,
    onSecondaryContainer = md_theme_dark_onSecondaryContainer,
    tertiary = md_theme_dark_tertiary,
    onTertiary = md_theme_dark_onTertiary,
    tertiaryContainer = md_theme_dark_tertiaryContainer,
    onTertiaryContainer = md_theme_dark_onTertiaryContainer,
    background = md_theme_dark_background,
    onBackground = md_theme_dark_onBackground,
    surface = md_theme_dark_surface,
    onSurface = md_theme_dark_onSurface
)

@Composable
fun AppTheme(
    useDarkTheme: Boolean,
    content: @Composable () -> Unit
) {
    val colors = if (useDarkTheme) {
        DarkColors
    } else {
        LightColors
    }

    MaterialTheme(
        colorScheme = colors,
        typography = AppTypography,
        content = content
    )
}
```

- [ ] **Step 4: Update `App.kt` to use `AppTheme`**

Modify `shared/src/commonMain/kotlin/com/libra1024/expense_tracker_kt/App.kt:66-77`. Replace the `MaterialTheme` call with `AppTheme`. Add the import for `AppTheme`.

```kotlin
    val darkTheme = when (appTheme) {
        "Dark" -> true
        "Light" -> false
        else -> isSystemInDarkTheme()
    }

    import com.libra1024.expense_tracker_kt.ui.theme.AppTheme
    // Replace MaterialTheme(...) { with AppTheme(useDarkTheme = darkTheme) {
    AppTheme(
        useDarkTheme = darkTheme
    ) {
        val drawerState = rememberDrawerState(initialValue = DrawerValue.Closed)
```

- [ ] **Step 5: Verify & Commit**

Run: `./gradlew :shared:compileCommonMainKotlinMetadata`
Expected: PASS

```bash
git add .
git commit -m "feat: implement AppTheme with custom colors and typography"
```

---

### Task 2: Create Shared ExpenseCard

**Files:**
- Create: `shared/src/commonMain/kotlin/com/libra1024/expense_tracker_kt/ui/components/ExpenseCard.kt`
- Modify: `shared/src/commonMain/kotlin/com/libra1024/expense_tracker_kt/ui/DashboardScreen.kt:97-123`
- Modify: `shared/src/commonMain/kotlin/com/libra1024/expense_tracker_kt/ui/CalendarScreen.kt:70-90`

- [ ] **Step 1: Write `ExpenseCard.kt`**

```kotlin
package com.libra1024.expense_tracker_kt.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.unit.dp
import com.libra1024.expense_tracker_kt.model.Expense

@Composable
fun ExpenseCard(expense: Expense, modifier: Modifier = Modifier) {
    ElevatedCard(
        modifier = modifier.fillMaxWidth().padding(vertical = 6.dp),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.elevatedCardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.elevatedCardElevation(defaultElevation = 2.dp)
    ) {
        Row(
            modifier = Modifier.padding(16.dp).fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                // Circular icon placeholder
                Box(
                    modifier = Modifier
                        .size(40.dp)
                        .clip(CircleShape)
                        .background(MaterialTheme.colorScheme.primaryContainer),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = expense.category.take(1).uppercase(),
                        color = MaterialTheme.colorScheme.onPrimaryContainer,
                        style = MaterialTheme.typography.titleMedium
                    )
                }
                Spacer(modifier = Modifier.width(16.dp))
                Column {
                    Text(expense.category, style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.onSurface)
                    Text(expense.description, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Text("Via: ${expense.paymentMethod} • ${expense.date}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.outline)
                }
            }
            Text(
                text = "$${expense.amount}",
                color = MaterialTheme.colorScheme.primary,
                style = MaterialTheme.typography.titleLarge
            )
        }
    }
}
```

- [ ] **Step 2: Update `DashboardScreen.kt`**

Replace the `Card` rendering block with `ExpenseCard`.

```kotlin
                LazyColumn {
                    items(items = expenses, key = { it.id }) { expense ->
                        com.libra1024.expense_tracker_kt.ui.components.ExpenseCard(expense = expense)
                    }
                }
```

- [ ] **Step 3: Update `CalendarScreen.kt`**

Replace the `Card` rendering block with `ExpenseCard`.

```kotlin
                LazyColumn(modifier = Modifier.fillMaxWidth().weight(1f)) {
                    items(filteredExpenses) { expense ->
                        com.libra1024.expense_tracker_kt.ui.components.ExpenseCard(expense = expense)
                    }
                }
```

- [ ] **Step 4: Verify & Commit**

Run: `./gradlew :shared:compileCommonMainKotlinMetadata`
Expected: PASS

```bash
git add .
git commit -m "feat: extract ExpenseCard component and polish design"
```

---

### Task 3: Enhance AppDrawer

**Files:**
- Modify: `shared/src/commonMain/kotlin/com/libra1024/expense_tracker_kt/App.kt:31-62`

- [ ] **Step 1: Enhance `AppDrawer` header and spacing**

Update the `AppDrawer` in `App.kt` to include a polished header section with a gradient or solid primary background, and extra padding.

```kotlin
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material.icons.rounded.DateRange
import androidx.compose.material.icons.rounded.List
import androidx.compose.material.icons.rounded.Settings

@Composable
fun AppDrawer(
    currentRoute: String,
    navigateTo: (String) -> Unit,
    closeDrawer: () -> Unit
) {
    ModalDrawerSheet {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(150.dp)
                .background(MaterialTheme.colorScheme.primaryContainer),
            contentAlignment = Alignment.BottomStart
        ) {
            Text(
                text = "Expense Tracker",
                style = MaterialTheme.typography.titleLarge,
                color = MaterialTheme.colorScheme.onPrimaryContainer,
                modifier = Modifier.padding(16.dp)
            )
        }
        Spacer(Modifier.height(12.dp))
        NavigationDrawerItem(
            icon = { Icon(Icons.Rounded.List, contentDescription = null) },
            label = { Text("Mis Gastos") },
            selected = currentRoute == "dashboard",
            onClick = { navigateTo("dashboard"); closeDrawer() },
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp)
        )
        NavigationDrawerItem(
            icon = { Icon(Icons.Rounded.DateRange, contentDescription = null) },
            label = { Text("Calendario") },
            selected = currentRoute == "calendar",
            onClick = { navigateTo("calendar"); closeDrawer() },
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp)
        )
        NavigationDrawerItem(
            icon = { Icon(Icons.Rounded.Settings, contentDescription = null) },
            label = { Text("Ajustes") },
            selected = currentRoute == "settings",
            onClick = { navigateTo("settings"); closeDrawer() },
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp)
        )
    }
}
```

- [ ] **Step 2: Verify & Commit**

Run: `./gradlew :shared:compileCommonMainKotlinMetadata`
Expected: PASS

```bash
git add .
git commit -m "feat: polish AppDrawer header and styling"
```
