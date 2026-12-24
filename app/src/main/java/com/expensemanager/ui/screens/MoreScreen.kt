package com.expensemanager.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import com.expensemanager.ui.components.Divider
import com.expensemanager.ui.components.TopBar
import com.expensemanager.ui.theme.LocalExtended

@Composable
fun MoreScreen(nav: NavController) {
    val e = LocalExtended.current
    val items = listOf(
        MoreItem("Accounts", Icons.Default.AccountBalance, "accounts"),
        MoreItem("Budgets", Icons.Default.AccountBalanceWallet, "budgets"),
        MoreItem("Savings", Icons.Default.Savings, "savings"),
        MoreItem("Goals", Icons.Default.Flag, "goals"),
        MoreItem("Recurring", Icons.Default.Repeat, "recurring"),
        MoreItem("To-Do", Icons.Default.CheckCircle, "todo"),
        MoreItem("To-Buy", Icons.Default.ShoppingCart, "tobuy"),
        MoreItem("Purchase Assistant", Icons.Default.Psychology, "purchase"),
        MoreItem("Settings", Icons.Default.Settings, "settings")
    )
    Column(Modifier.fillMaxSize().background(e.bg)) {
        TopBar("More")
        LazyColumn(Modifier.fillMaxSize().padding(16.dp)) {
            items(items) { item ->
                Row(Modifier.fillMaxWidth().clickable { nav.navigate(item.route) }.padding(vertical = 16.dp),
                    verticalAlignment = androidx.compose.ui.Alignment.CenterVertically) {
                    Icon(item.icon, null, tint = e.textSecondary, modifier = Modifier.size(22.dp))
                    Spacer(Modifier.width(16.dp))
                    Text(item.label, modifier = Modifier.weight(1f), style = MaterialTheme.typography.titleMedium, color = e.textPrimary)
                    Icon(Icons.Default.ChevronRight, null, tint = e.textTertiary)
                }
                Divider()
            }
        }
    }
}

data class MoreItem(val label: String, val icon: ImageVector, val route: String)