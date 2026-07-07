package com.libra1024.expense_tracker_kt

import androidx.compose.animation.AnimatedContentTransitionScope
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.background
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.DateRange
import androidx.compose.material.icons.automirrored.rounded.List
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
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
import com.libra1024.expense_tracker_kt.ui.ExpenseDetailScreen
import com.libra1024.expense_tracker_kt.ui.LocalAppStrings
import com.libra1024.expense_tracker_kt.ui.SettingsScreen
import com.libra1024.expense_tracker_kt.ui.getStrings
import com.libra1024.expense_tracker_kt.ui.theme.AppTheme as ComposeAppTheme
import com.libra1024.expense_tracker_kt.model.AppTheme
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.launch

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
                text = LocalAppStrings.current.appTitle,
                style = MaterialTheme.typography.titleLarge,
                color = MaterialTheme.colorScheme.onPrimaryContainer,
                modifier = Modifier.padding(16.dp)
            )
        }
        Spacer(Modifier.height(12.dp))
        NavigationDrawerItem(
            icon = { Icon(Icons.AutoMirrored.Rounded.List, contentDescription = null) },
            label = { Text(LocalAppStrings.current.myExpenses) },
            selected = currentRoute == "dashboard",
            onClick = { navigateTo("dashboard"); closeDrawer() },
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp)
        )
        NavigationDrawerItem(
            icon = { Icon(Icons.Rounded.DateRange, contentDescription = null) },
            label = { Text(LocalAppStrings.current.calendar) },
            selected = currentRoute == "calendar",
            onClick = { navigateTo("calendar"); closeDrawer() },
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp)
        )
        NavigationDrawerItem(
            icon = { Icon(Icons.Rounded.Settings, contentDescription = null) },
            label = { Text(LocalAppStrings.current.settings) },
            selected = currentRoute == "settings",
            onClick = { navigateTo("settings"); closeDrawer() },
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp)
        )
    }
}

@Composable
fun App() {
    val navController = rememberNavController()
    val expenseService = remember { ExpenseService() }
    val appTheme by expenseService.appTheme.collectAsState()
    val appLanguage by expenseService.appLanguage.collectAsState()

    val darkTheme = when (appTheme) {
        AppTheme.DARK -> true
        AppTheme.LIGHT -> false
        AppTheme.SYSTEM -> isSystemInDarkTheme()
    }

    ComposeAppTheme(
        useDarkTheme = darkTheme
    ) {
        CompositionLocalProvider(LocalAppStrings provides getStrings(appLanguage)) {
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
                    modifier = Modifier.padding(innerPadding),
                    enterTransition = {
                        slideIntoContainer(
                            AnimatedContentTransitionScope.SlideDirection.Left,
                            animationSpec = tween(300)
                        ) + fadeIn(animationSpec = tween(300))
                    },
                    exitTransition = {
                        slideOutOfContainer(
                            AnimatedContentTransitionScope.SlideDirection.Left,
                            animationSpec = tween(300)
                        ) + fadeOut(animationSpec = tween(300))
                    },
                    popEnterTransition = {
                        slideIntoContainer(
                            AnimatedContentTransitionScope.SlideDirection.Right,
                            animationSpec = tween(300)
                        ) + fadeIn(animationSpec = tween(300))
                    },
                    popExitTransition = {
                        slideOutOfContainer(
                            AnimatedContentTransitionScope.SlideDirection.Right,
                            animationSpec = tween(300)
                        ) + fadeOut(animationSpec = tween(300))
                    }
                ) {
                    composable("dashboard") {
                        DashboardScreen(
                            expenseService = expenseService,
                            onNavigateToAddExpense = { navController.navigate("add_expense") },
                            onNavigateToDetail = { id -> navController.navigate("expense_detail/$id") },
                            onOpenDrawer = { coroutineScope.launch { drawerState.open() } }
                        )
                    }
                    composable("expense_detail/{id}") { backStackEntry ->
                        val id = backStackEntry.arguments?.getString("id")
                        val expense = id?.let { expenseService.getExpenseById(it) }
                        ExpenseDetailScreen(
                            expense = expense,
                            onNavigateBack = { navController.popBackStack() }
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
                            onNavigateToDetail = { id -> navController.navigate("expense_detail/$id") },
                            onOpenDrawer = { coroutineScope.launch { drawerState.open() } }
                        )
                    }
                    composable("settings") {
                        val dailyLimit by expenseService.dailyLimit.collectAsState()
                        SettingsScreen(
                            currentTheme = appTheme,
                            dailyLimit = dailyLimit,
                            currentLanguage = appLanguage,
                            onApplySettings = { newTheme, newLimit, newLanguage ->
                                expenseService.setTheme(newTheme)
                                expenseService.setDailyLimit(newLimit)
                                expenseService.setLanguage(newLanguage)
                            },
                            onOpenDrawer = { coroutineScope.launch { drawerState.open() } }
                        )
                    }
                }
            }
        }
        }
    }
}
