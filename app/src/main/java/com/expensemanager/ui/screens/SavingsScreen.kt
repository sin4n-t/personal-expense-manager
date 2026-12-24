package com.expensemanager.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavController
import com.expensemanager.data.db.entity.SavingsFundEntity
import com.expensemanager.domain.Money
import com.expensemanager.ui.components.*
import com.expensemanager.ui.theme.LocalExtended
import com.expensemanager.viewmodel.AppViewModel

@Composable
fun SavingsScreen(vm: AppViewModel, nav: NavController) {
    val e = LocalExtended.current
    val funds by vm.savingsFunds.collectAsStateWithLifecycle()
    val accounts by vm.accounts.collectAsStateWithLifecycle()
    val currency by vm.currency.collectAsStateWithLifecycle()
    val hide by vm.hideAmounts.collectAsStateWithLifecycle()
    var showAdd by remember { mutableStateOf(false) }
    var activeFund by remember { mutableStateOf<SavingsFundEntity?>(null) }
    var depositMode by remember { mutableStateOf(true) }

    Column(Modifier.fillMaxSize().background(e.bg)) {
        TopBar("Savings", onBack = { nav.popBackStack() }, actions = {
            IconButton(onClick = { showAdd = true }) { Icon(Icons.Default.Add, "Add", tint = e.textPrimary) }
        })
        if (funds.isEmpty()) {
            EmptyState(Icons.Default.Savings, "No savings funds", "Create a fund to set money aside.",
                action = "New fund", onAction = { showAdd = true })
        } else {
            LazyColumn(Modifier.fillMaxSize().padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                items(funds, key = { it.id }) { f ->
                    AppCard(Modifier.fillMaxWidth()) {
                        Row(Modifier.fillMaxWidth()) {
                            Text(f.name, modifier = Modifier.weight(1f), style = MaterialTheme.typography.titleMedium, color = e.textPrimary)
                            if (f.isEmergency) Text("EMERGENCY", style = MaterialTheme.typography.labelSmall, color = e.textTertiary)
                        }
                        Text(Money(f.balanceMinor).format(currency, hide), style = MaterialTheme.typography.headlineMedium, color = e.textPrimary)
                        f.targetMinor?.let { target ->
                            val frac = (f.balanceMinor.toFloat() / target.coerceAtLeast(1)).coerceIn(0f, 1f)
                            Spacer(Modifier.height(8.dp))
                            LinearProgressIndicator(progress = { frac }, modifier = Modifier.fillMaxWidth().height(6.dp),
                                color = e.textPrimary, trackColor = e.surfaceSecondary)
                            Spacer(Modifier.height(4.dp))
                            Text("Target: ${Money(target).format(currency, hide)} (${(frac * 100).toInt()}%)",
                                color = e.textTertiary, style = MaterialTheme.typography.bodySmall)
                        }
                        Spacer(Modifier.height(12.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            SecondaryButton("Deposit", onClick = { activeFund = f; depositMode = true }, modifier = Modifier.weight(1f))
                            SecondaryButton("Withdraw", onClick = { activeFund = f; depositMode = false }, modifier = Modifier.weight(1f))
                        }
                    }
                }
            }
        }
    }

    if (showAdd) {
        var name by remember { mutableStateOf("") }
        var target by remember { mutableStateOf("") }
        var emergency by remember { mutableStateOf(false) }
        AlertDialog(
            onDismissRequest = { showAdd = false },
            title = { Text("New savings fund") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    LabeledField("Name", name, { name = it })
                    LabeledField("Target (optional)", target, { target = it })
                    Row { Text("Emergency fund", modifier = Modifier.weight(1f)); Switch(emergency, { emergency = it }) }
                }
            },
            confirmButton = { TextButton(onClick = {
                if (name.isNotBlank()) {
                    vm.addFund(name, Money.parse(target)?.minor, emergency)
                    showAdd = false
                }
            }) { Text("Add") } },
            dismissButton = { TextButton(onClick = { showAdd = false }) { Text("Cancel") } }
        )
    }

    activeFund?.let { fund ->
        var amount by remember { mutableStateOf("") }
        var accountId by remember { mutableStateOf(accounts.firstOrNull()?.id) }
        AlertDialog(
            onDismissRequest = { activeFund = null },
            title = { Text(if (depositMode) "Deposit to ${fund.name}" else "Withdraw from ${fund.name}") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    LabeledField("Amount", amount, { amount = it })
                    Text("Account", style = MaterialTheme.typography.labelSmall, color = e.textTertiary)
                    accounts.forEach { acc ->
                        Row(Modifier.fillMaxWidth().clickable { accountId = acc.id }.padding(8.dp)) {
                            Text(if (acc.id == accountId) "● " else "○ ", color = e.textPrimary)
                            Text(acc.name, color = e.textPrimary)
                        }
                    }
                }
            },
            confirmButton = { TextButton(onClick = {
                val m = Money.parse(amount) ?: return@TextButton
                val aId = accountId ?: return@TextButton
                if (depositMode) vm.depositToFund(fund.id, aId, m.minor) else vm.withdrawFromFund(fund.id, aId, m.minor)
                activeFund = null
            }) { Text(if (depositMode) "Deposit" else "Withdraw") } },
            dismissButton = { TextButton(onClick = { activeFund = null }) { Text("Cancel") } }
        )
    }
}