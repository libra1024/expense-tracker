package com.libra1024.expense_tracker_kt

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material.icons.filled.List
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.libra1024.expense_tracker_kt.service.ExpenseService
import com.libra1024.expense_tracker_kt.ui.AddExpenseScreen
import com.libra1024.expense_tracker_kt.ui.CalendarScreen
import com.libra1024.expense_tracker_kt.ui.DashboardScreen
import com.libra1024.expense_tracker_kt.ui.SettingsScreen
import com.libra1024.expense_tracker_kt.ui.theme.AppTheme
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.launch

@Composable
fun AppDrawer(
    currentRoute: String,
    navigateTo: (String) -> Unit,
    closeDrawer: () -> Unit
) {
    ModalDrawerSheet {
        Spacer(Modifier.height(12.dp))
        NavigationDrawerItem(
            icon = { Icon(Icons.Default.List, contentDescription = null) },
            label = { Text("Mis Gastos") },
            selected = currentRoute == "dashboard",
            onClick = { navigateTo("dashboard"); closeDrawer() }
        )
        NavigationDrawerItem(
            icon = { Icon(Icons.Default.DateRange, contentDescription = null) },
            label = { Text("Calendario") },
            selected = currentRoute == "calendar",
            onClick = { navigateTo("calendar"); closeDrawer() }
        )
        NavigationDrawerItem(
            icon = { Icon(Icons.Default.Settings, contentDescription = null) },
            label = { Text("Ajustes") },
            selected = currentRoute == "settings",
            onClick = { navigateTo("settings"); closeDrawer() }
        )
    }
}

@Composable
fun App() {
    val navController = rememberNavController()
    val expenseService = remember { ExpenseService() }
    val appTheme by expenseService.appTheme.collectAsState()

    val darkTheme = when (appTheme) {
        "Dark" -> true
        "Light" -> false
        else -> isSystemInDarkTheme()
    }

    AppTheme(
        useDarkTheme = darkTheme
    ) {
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
                            popUpTo(navController.graph.startDestinationRoute ?: "dashboard") { saveState = true }
                            launchSingleTop = true
                            restoreState = true
                        }
                    },
                    closeDrawer = { coroutineScope.launch { drawerState.close() } }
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
                            appTheme = appTheme,
                            onThemeChange = { expenseService.setTheme(it) },
                            onOpenDrawer = { coroutineScope.launch { drawerState.open() } }
                        )
                    }
                }
            }
        }
    }
}
