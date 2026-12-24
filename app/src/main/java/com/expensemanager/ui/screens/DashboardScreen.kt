package com.expensemanager.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavController
import com.expensemanager.data.db.entity.TxType
import com.expensemanager.domain.Money
import com.expensemanager.ui.components.*
import com.expensemanager.ui.theme.LocalExtended
import com.expensemanager.viewmodel.AppViewModel
import java.time.LocalDate
import java.time.ZoneId

@Composable
fun DashboardScreen(vm: AppViewModel, nav: NavController) {
    val e = LocalExtended.current
    val accounts by vm.accounts.collectAsStateWithLifecycle()
    val transactions by vm.transactions.collectAsStateWithLifecycle()
    val currency by vm.currency.collectAsStateWithLifecycle()
    val hide by vm.hideAmounts.collectAsStateWithLifecycle()
    val total by vm.totalBalance.collectAsStateWithLifecycle()
    val savings by vm.totalSavings.collectAsStateWithLifecycle()
    val budgets by vm.budgets.collectAsStateWithLifecycle()
    val goals by vm.goals.collectAsStateWithLifecycle()

    val today = LocalDate.now()
    val todayStart = today.atStartOfDay(ZoneId.systemDefault()).toInstant().toEpochMilli()
    val weekStart = today.minusDays(today.dayOfWeek.value - 1L).atStartOfDay(ZoneId.systemDefault()).toInstant().toEpochMilli()
    val monthStart = today.withDayOfMonth(1).atStartOfDay(ZoneId.systemDefault()).toInstant().toEpochMilli()

    val todayExpenses = Money(transactions.filter { it.type == TxType.EXPENSE && it.timestamp >= todayStart }.sumOf { it.amountMinor })
    val weekExpenses = Money(transactions.filter { it.type == TxType.EXPENSE && it.timestamp >= weekStart }.sumOf { it.amountMinor })
    val monthExpenses = Money(transactions.filter { it.type == TxType.EXPENSE && it.timestamp >= monthStart }.sumOf { it.amountMinor })
    val safe = remember(accounts, transactions, budgets) { vm.safeToSpend(30) }

    Column(Modifier.fillMaxSize().background(e.bg).verticalScroll(rememberScrollState())) {
        Column(Modifier.padding(20.dp)) {
            Text("Balance", style = MaterialTheme.typography.labelSmall, color = e.textTertiary)
            Spacer(Modifier.height(6.dp))
            Text(total.format(currency, hide), style = MaterialTheme.typography.displayLarge, color = e.textPrimary)

            Spacer(Modifier.height(20.dp))

            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                QuickAction("Expense", Icons.Default.Remove, Modifier.weight(1f)) { nav.navigate("tx_add/EXPENSE") }
                QuickAction("Income", Icons.Default.Add, Modifier.weight(1f)) { nav.navigate("tx_add/INCOME") }
                QuickAction("Transfer", Icons.Default.SwapHoriz, Modifier.weight(1f)) { nav.navigate("tx_add/TRANSFER") }
            }

            Spacer(Modifier.height(24.dp))
            SectionHeader("Accounts")
            AppCard(Modifier.fillMaxWidth().clickable { nav.navigate("accounts") }) {
                accounts.forEach { acc ->
                    Row(Modifier.fillMaxWidth().padding(vertical = 6.dp), verticalAlignment = Alignment.CenterVertically) {
                        Text(acc.name, modifier = Modifier.weight(1f), color = e.textPrimary, style = MaterialTheme.typography.bodyLarge)
                        Text(Money(acc.balanceMinor).format(currency, hide), color = e.textPrimary, fontWeight = FontWeight.Medium)
                    }
                }
                if (accounts.isEmpty()) Text("No accounts yet — tap to add", color = e.textTertiary, style = MaterialTheme.typography.bodyMedium)
            }

            Spacer(Modifier.height(24.dp))
            SectionHeader("This period")
            AppCard(Modifier.fillMaxWidth()) {
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    StatBlock("Today", todayExpenses.format(currency, hide), modifier = Modifier.weight(1f))
                    StatBlock("Week", weekExpenses.format(currency, hide), modifier = Modifier.weight(1f))
                    StatBlock("Month", monthExpenses.format(currency, hide), modifier = Modifier.weight(1f))
                }
            }

            Spacer(Modifier.height(24.dp))
            SectionHeader("Safe to spend")
            AppCard(Modifier.fillMaxWidth()) {
                Text(safe.safeAmount.format(currency, hide), style = MaterialTheme.typography.titleLarge, color = e.textPrimary, fontWeight = FontWeight.SemiBold)
                Spacer(Modifier.height(8.dp))
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    StatBlock("Per day", safe.safeDaily.format(currency, hide), modifier = Modifier.weight(1f))
                    StatBlock("Per week", safe.safeWeekly.format(currency, hide), modifier = Modifier.weight(1f))
                }
                Spacer(Modifier.height(8.dp))
                Text("Savings reserved: ${savings.format(currency, hide)}", color = e.textTertiary, style = MaterialTheme.typography.bodySmall)
            }

            if (budgets.isNotEmpty()) {
                Spacer(Modifier.height(24.dp))
                SectionHeader("Budgets")
                AppCard(Modifier.fillMaxWidth().clickable { nav.navigate("budgets") }) {
                    budgets.take(3).forEach { b ->
                        val spent = transactions.filter { it.type == TxType.EXPENSE && it.timestamp >= b.startMillis && (b.categoryId == null || it.categoryId == b.categoryId) }.sumOf { it.amountMinor }
                        val frac = (spent.toFloat() / b.amountMinor.coerceAtLeast(1)).coerceIn(0f, 1f)
                        Column(Modifier.padding(vertical = 6.dp)) {
                            Row(Modifier.fillMaxWidth()) {
                                Text(b.name, modifier = Modifier.weight(1f), color = e.textPrimary)
                                Text("${(frac * 100).toInt()}%", color = e.textSecondary)
                            }
                            Spacer(Modifier.height(4.dp))
                            LinearProgressIndicator(progress = { frac }, modifier = Modifier.fillMaxWidth().height(4.dp).clip(RoundedCornerShape(2.dp)),
                                color = e.textPrimary, trackColor = e.surfaceSecondary)
                        }
                    }
                }
            }

            if (goals.isNotEmpty()) {
                Spacer(Modifier.height(24.dp))
                SectionHeader("Goals")
                AppCard(Modifier.fillMaxWidth().clickable { nav.navigate("goals") }) {
                    goals.take(3).forEach { g ->
                        Row(Modifier.fillMaxWidth().padding(vertical = 6.dp)) {
                            Text(g.name, modifier = Modifier.weight(1f), color = e.textPrimary)
                            Text(Money(g.targetMinor).format(currency, hide), color = e.textSecondary)
                        }
                    }
                }
            }

            Spacer(Modifier.height(24.dp))
            SectionHeader("Recent transactions")
            AppCard(Modifier.fillMaxWidth().clickable { nav.navigate("transactions") }) {
                transactions.take(5).forEach { t ->
                    Row(Modifier.fillMaxWidth().padding(vertical = 8.dp)) {
                        Text(
                            when (t.type) {
                                TxType.EXPENSE -> "−"
                                TxType.INCOME -> "+"
                                TxType.TRANSFER -> "⇄"
                                TxType.SAVINGS_DEPOSIT -> "↓"
                                TxType.SAVINGS_WITHDRAWAL -> "↑"
                                TxType.ADJUSTMENT -> "~"
                            },
                            modifier = Modifier.width(20.dp), color = e.textSecondary
                        )
                        Text(t.note.ifBlank { t.type.name }, modifier = Modifier.weight(1f), color = e.textPrimary)
                        Text(Money(t.amountMinor).format(currency, hide), color = e.textPrimary)
                    }
                }
                if (transactions.isEmpty()) Text("No transactions yet", color = e.textTertiary, style = MaterialTheme.typography.bodyMedium)
            }

            Spacer(Modifier.height(32.dp))
        }
    }
}

@Composable
private fun QuickAction(label: String, icon: androidx.compose.ui.graphics.vector.ImageVector, modifier: Modifier = Modifier, onClick: () -> Unit) {
    val e = LocalExtended.current
    Column(modifier.clip(RoundedCornerShape(12.dp)).background(e.surface).clickable { onClick() }
        .padding(vertical = 16.dp), horizontalAlignment = Alignment.CenterHorizontally) {
        Icon(icon, null, tint = e.textPrimary)
        Spacer(Modifier.height(6.dp))
        Text(label, style = MaterialTheme.typography.labelMedium, color = e.textPrimary)
    }
}