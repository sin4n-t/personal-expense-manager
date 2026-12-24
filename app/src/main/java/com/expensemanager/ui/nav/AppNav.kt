package com.expensemanager.ui.nav

import com.expensemanager.data.db.entity.TxType
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavType
import androidx.navigation.compose.*
import androidx.navigation.navArgument
import com.expensemanager.ui.screens.*
import com.expensemanager.ui.theme.LocalExtended
import com.expensemanager.viewmodel.AppViewModel

@Composable
fun AppRoot(vm: AppViewModel) {
    val pinEnabled by vm.pinEnabled.collectAsStateWithLifecycle()
    var unlocked by remember { mutableStateOf(false) }

    if (pinEnabled && !unlocked) {
        LockScreen(onUnlocked = { unlocked = true }, onVerify = { vm.verifyPin(it) })
        return
    }

    val nav = rememberNavController()
    val backStack by nav.currentBackStackEntryAsState()
    val route = backStack?.destination?.route ?: "dashboard"

    val bottomItems = listOf(
        BottomItem("dashboard", "Home", Icons.Default.Home),
        BottomItem("transactions", "History", Icons.Default.Receipt),
        BottomItem("analytics", "Insights", Icons.Default.BarChart),
        BottomItem("more", "More", Icons.Default.MoreHoriz)
    )
    val showBottom = route in bottomItems.map { it.route }

    Scaffold(
        bottomBar = {
            if (showBottom) {
                NavigationBar(containerColor = LocalExtended.current.bgSecondary, tonalElevation = 0.dp) {
                    bottomItems.forEach { item ->
                        NavigationBarItem(
                            selected = route == item.route,
                            onClick = {
                                nav.navigate(item.route) {
                                    popUpTo(nav.graph.startDestinationId) { saveState = true }
                                    launchSingleTop = true; restoreState = true
                                }
                            },
                            icon = { Icon(item.icon, item.label) },
                            label = { Text(item.label, style = MaterialTheme.typography.labelSmall) },
                            colors = NavigationBarItemDefaults.colors(
                                selectedIconColor = LocalExtended.current.textPrimary,
                                selectedTextColor = LocalExtended.current.textPrimary,
                                indicatorColor = LocalExtended.current.surfaceSecondary,
                                unselectedIconColor = LocalExtended.current.textTertiary,
                                unselectedTextColor = LocalExtended.current.textTertiary
                            )
                        )
                    }
                }
            }
        }
    ) { padding ->
        NavHost(nav, startDestination = "dashboard", modifier = Modifier.padding(padding)) {
            composable("dashboard") { DashboardScreen(vm, nav) }
            composable("transactions") { TransactionsScreen(vm, nav) }
            composable("tx_add/{type}") { entry ->
                val type = entry.arguments?.getString("type") ?: "EXPENSE"
                AddTransactionScreen(vm, nav, type = TxType.valueOf(type))
            }
            composable("tx_detail/{id}", arguments = listOf(navArgument("id") { type = NavType.LongType })) { entry ->
                TransactionDetailScreen(vm, nav, entry.arguments?.getLong("id") ?: 0L)
            }
            composable("tx_edit/{id}", arguments = listOf(navArgument("id") { type = NavType.LongType })) { entry ->
                val id = entry.arguments?.getLong("id") ?: 0L
                AddTransactionScreen(vm, nav, editId = id)
            }
            composable("accounts") { AccountsScreen(vm, nav) }
            composable("budgets") { BudgetsScreen(vm, nav) }
            composable("savings") { SavingsScreen(vm, nav) }
            composable("goals") { GoalsScreen(vm, nav) }
            composable("analytics") { AnalyticsScreen(vm, nav) }
            composable("settings") { SettingsScreen(vm, nav) }
            composable("more") { MoreScreen(nav) }
            composable("recurring") { RecurringScreen(vm, nav) }
            composable("todo") { TodoScreen(vm, nav) }
            composable("tobuy") { ToBuyScreen(vm, nav) }
            composable("purchase") { PurchaseAssistantScreen(vm, nav) }
        }
    }
}

data class BottomItem(val route: String, val label: String, val icon: ImageVector)