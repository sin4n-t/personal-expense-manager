package com.expensemanager.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavController
import com.expensemanager.data.db.entity.AccountEntity
import com.expensemanager.data.db.entity.AccountType
import com.expensemanager.domain.Money
import com.expensemanager.ui.components.*
import com.expensemanager.ui.theme.LocalExtended
import com.expensemanager.viewmodel.AppViewModel

@Composable
fun AccountsScreen(vm: AppViewModel, nav: NavController) {
    val e = LocalExtended.current
    val accounts by vm.accounts.collectAsStateWithLifecycle()
    val currency by vm.currency.collectAsStateWithLifecycle()
    val hide by vm.hideAmounts.collectAsStateWithLifecycle()
    var showAdd by remember { mutableStateOf(false) }
    var adjust by remember { mutableStateOf<AccountEntity?>(null) }
    var delete by remember { mutableStateOf<AccountEntity?>(null) }

    Column(Modifier.fillMaxSize().background(e.bg)) {
        TopBar("Accounts", onBack = { nav.popBackStack() }, actions = {
            IconButton(onClick = { showAdd = true }) { Icon(Icons.Default.Add, "Add", tint = e.textPrimary) }
        })
        if (accounts.isEmpty()) {
            EmptyState(Icons.Default.AccountBalance, "No accounts", "Create cash, bank or wallet accounts.",
                action = "New account", onAction = { showAdd = true })
        } else {
            LazyColumn(Modifier.fillMaxSize().padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                items(accounts, key = { it.id }) { acc ->
                    AppCard(Modifier.fillMaxWidth()) {
                        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                            Column(Modifier.weight(1f)) {
                                Text(acc.name, style = MaterialTheme.typography.titleMedium, color = e.textPrimary)
                                Text(acc.type.name.lowercase().replaceFirstChar { it.uppercase() }, color = e.textTertiary, style = MaterialTheme.typography.bodySmall)
                            }
                            Text(Money(acc.balanceMinor).format(currency, hide), style = MaterialTheme.typography.titleLarge, color = e.textPrimary)
                        }
                        Spacer(Modifier.height(12.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            SecondaryButton("Adjust", onClick = { adjust = acc }, modifier = Modifier.weight(1f))
                            SecondaryButton("Delete", onClick = { delete = acc }, modifier = Modifier.weight(1f))
                        }
                    }
                }
            }
        }
    }

    delete?.let { acc -> ConfirmDelete({ delete = null }, { vm.deleteAccount(acc); delete = null }) }
    adjust?.let { acc ->
        var balance by remember(acc.id) { mutableStateOf((acc.balanceMinor / 100.0).toString()) }
        AlertDialog(onDismissRequest = { adjust = null }, title = { Text("Adjust balance") },
            text = { LabeledField("New balance", balance, { balance = it }) },
            confirmButton = { TextButton(onClick = {
                val m = Money.parse(balance) ?: return@TextButton
                vm.adjustAccount(acc.id, m.minor); adjust = null
            }) { Text("Save") } },
            dismissButton = { TextButton(onClick = { adjust = null }) { Text("Cancel") } })
    }
    if (showAdd) AddAccountDialog(vm) { showAdd = false }
}

@Composable
private fun AddAccountDialog(vm: AppViewModel, onDismiss: () -> Unit) {
    var name by remember { mutableStateOf("") }
    var type by remember { mutableStateOf(AccountType.CASH) }
    var balance by remember { mutableStateOf("") }
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("New account") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                LabeledField("Name", name, { name = it })
                LabeledField("Initial balance", balance, { balance = it })
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    AccountType.values().forEach { t ->
                        FilterChip(selected = type == t, onClick = { type = t },
                            label = { Text(t.name) })
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = {
                val m = Money.parse(balance) ?: Money.ZERO
                if (name.isNotBlank()) vm.addAccount(name, type, m.minor, onDismiss)
            }) { Text("Add") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel") } }
    )
}