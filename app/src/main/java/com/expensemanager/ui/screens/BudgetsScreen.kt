package com.expensemanager.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavController
import com.expensemanager.data.db.entity.BudgetEntity
import com.expensemanager.data.db.entity.BudgetPeriod
import com.expensemanager.data.db.entity.TxType
import com.expensemanager.domain.Money
import com.expensemanager.ui.components.*
import com.expensemanager.ui.theme.LocalExtended
import com.expensemanager.viewmodel.AppViewModel

@Composable
fun BudgetsScreen(vm: AppViewModel, nav: NavController) {
    var deleting by remember { mutableStateOf<com.expensemanager.data.db.entity.BudgetEntity?>(null) }
    val e = LocalExtended.current
    val budgets by vm.budgets.collectAsStateWithLifecycle()
    val transactions by vm.transactions.collectAsStateWithLifecycle()
    val currency by vm.currency.collectAsStateWithLifecycle()
    val hide by vm.hideAmounts.collectAsStateWithLifecycle()
    var showAdd by remember { mutableStateOf(false) }

    Column(Modifier.fillMaxSize().background(e.bg)) {
        TopBar("Budgets", onBack = { nav.popBackStack() }, actions = {
            IconButton(onClick = { showAdd = true }) { Icon(Icons.Default.Add, "Add", tint = e.textPrimary) }
        })
        if (budgets.isEmpty()) {
            EmptyState(Icons.Default.AccountBalanceWallet, "No budgets", "Set a limit and track progress.",
                action = "New budget", onAction = { showAdd = true })
        } else {
            LazyColumn(Modifier.fillMaxSize().padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                items(budgets, key = { it.id }) { b ->
                    val spent = transactions.filter { it.type == TxType.EXPENSE && it.timestamp >= b.startMillis && (b.categoryId == null || it.categoryId == b.categoryId) }.sumOf { it.amountMinor }
                    val frac = (spent.toFloat() / b.amountMinor.coerceAtLeast(1)).coerceIn(0f, 1f)
                    AppCard(Modifier.fillMaxWidth()) {
                        Row(Modifier.fillMaxWidth()) {
                            Text(b.name, modifier = Modifier.weight(1f), style = MaterialTheme.typography.titleMedium, color = e.textPrimary)
                            Text("${(frac * 100).toInt()}%", color = e.textSecondary)
                        }
                        Spacer(Modifier.height(8.dp))
                        LinearProgressIndicator(progress = { frac }, modifier = Modifier.fillMaxWidth().height(6.dp).clip(RoundedCornerShape(3.dp)),
                            color = e.textPrimary, trackColor = e.surfaceSecondary)
                        Spacer(Modifier.height(8.dp))
                        Row {
                            StatBlock("Spent", Money(spent).format(currency, hide), modifier = Modifier.weight(1f))
                            StatBlock("Budget", Money(b.amountMinor).format(currency, hide), modifier = Modifier.weight(1f))
                        }
                        Spacer(Modifier.height(8.dp))
                        SecondaryButton("Delete", onClick = { deleting = b }, modifier = Modifier.fillMaxWidth())
                    }
                }
            }
        }
    }

    deleting?.let { b -> ConfirmDelete({ deleting = null }, { vm.deleteBudget(b); deleting = null }) }
    if (showAdd) AddBudgetDialog(vm) { showAdd = false }
}

@Composable
private fun AddBudgetDialog(vm: AppViewModel, onDismiss: () -> Unit) {
    var name by remember { mutableStateOf("") }
    var amount by remember { mutableStateOf("") }
    var period by remember { mutableStateOf(BudgetPeriod.MONTHLY) }
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("New budget") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                LabeledField("Name", name, { name = it })
                LabeledField("Amount", amount, { amount = it })
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    BudgetPeriod.values().forEach { p ->
                        FilterChip(selected = period == p, onClick = { period = p },
                            label = { Text(p.name) })
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = {
                val m = Money.parse(amount) ?: return@TextButton
                if (name.isNotBlank()) {
                    val now = System.currentTimeMillis()
                    val start = when (period) {
                        BudgetPeriod.DAILY -> now
                        BudgetPeriod.WEEKLY -> now - 24L * 3600 * 1000 * 7
                        BudgetPeriod.MONTHLY -> java.time.LocalDate.now().withDayOfMonth(1)
                            .atStartOfDay(java.time.ZoneId.systemDefault()).toInstant().toEpochMilli()
                        BudgetPeriod.CUSTOM -> now
                    }
                    vm.addBudget(name, m.minor, null, period, start)
                    onDismiss()
                }
            }) { Text("Add") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel") } }
    )
}