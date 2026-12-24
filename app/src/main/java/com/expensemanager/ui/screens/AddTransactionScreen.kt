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
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavController
import com.expensemanager.data.db.entity.*
import com.expensemanager.domain.Money
import com.expensemanager.ui.components.*
import com.expensemanager.ui.theme.LocalExtended
import com.expensemanager.viewmodel.AppViewModel

@Composable
fun AddTransactionScreen(vm: AppViewModel, nav: NavController, type: TxType = TxType.EXPENSE, editId: Long? = null) {
    val e = LocalExtended.current
    val accounts by vm.accounts.collectAsStateWithLifecycle()
    val categories by vm.categories.collectAsStateWithLifecycle()
    val transactions by vm.transactions.collectAsStateWithLifecycle()
    val existing = editId?.let { transactions.firstOrNull { it.id == editId } }
    val txType = existing?.type ?: type

    var amount by remember { mutableStateOf(existing?.amountMinor?.let { (it / 100.0).toString() } ?: "") }
    var note by remember { mutableStateOf(existing?.note ?: "") }
    var accountId by remember { mutableStateOf(existing?.accountId ?: accounts.firstOrNull()?.id) }
    var toAccountId by remember { mutableStateOf(existing?.toAccountId) }
    var categoryId by remember { mutableStateOf(existing?.categoryId) }
    var essential by remember { mutableStateOf(existing?.isEssential ?: false) }
    var waste by remember { mutableStateOf(existing?.wasteLevel ?: WasteLevel.NEUTRAL) }

    val catList = categories.filter { it.type == TxType.EXPENSE || it.type == TxType.INCOME }

    var confirmDelete by remember { mutableStateOf(false) }
    Column(Modifier.fillMaxSize().background(e.bg).verticalScroll(rememberScrollState())) {
        TopBar(if (existing != null) "Edit transaction" else "New ${txType.name.lowercase()}", onBack = { nav.popBackStack() })

        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
            LabeledField("Amount", amount, { amount = it })

            Column {
                Text("ACCOUNT", style = MaterialTheme.typography.labelSmall, color = e.textTertiary)
                Spacer(Modifier.height(6.dp))
                if (accounts.isEmpty()) {
                    Text("Create an account first.", color = e.danger)
                } else {
                    accounts.forEach { acc ->
                        Row(
                            Modifier.fillMaxWidth()
                                .background(if (acc.id == accountId) e.surfaceSecondary else e.surface, RoundedCornerShape(8.dp))
                                .clickable { accountId = acc.id }
                                .padding(12.dp)
                        ) {
                            Text(acc.name, modifier = Modifier.weight(1f), color = e.textPrimary)
                            Text(Money(acc.balanceMinor).format(vm.currency.value), color = e.textSecondary)
                        }
                    }
                }
            }

            if (txType == TxType.TRANSFER) {
                Column {
                    Text("TO ACCOUNT", style = MaterialTheme.typography.labelSmall, color = e.textTertiary)
                    Spacer(Modifier.height(6.dp))
                    accounts.filter { it.id != accountId }.forEach { acc ->
                        Row(
                            Modifier.fillMaxWidth()
                                .background(if (acc.id == toAccountId) e.surfaceSecondary else e.surface, RoundedCornerShape(8.dp))
                                .clickable { toAccountId = acc.id }
                                .padding(12.dp)
                        ) { Text(acc.name, color = e.textPrimary) }
                    }
                }
            }

            if (txType == TxType.EXPENSE) {
                Column {
                    Text("CATEGORY", style = MaterialTheme.typography.labelSmall, color = e.textTertiary)
                    Spacer(Modifier.height(6.dp))
                    catList.filter { it.type == TxType.EXPENSE }.forEach { cat ->
                        Row(
                            Modifier.fillMaxWidth()
                                .background(if (cat.id == categoryId) e.surfaceSecondary else e.surface, RoundedCornerShape(8.dp))
                                .clickable { categoryId = cat.id }
                                .padding(12.dp)
                        ) { Text(cat.name, color = e.textPrimary) }
                    }
                }

                Row(Modifier.fillMaxWidth()) {
                    Text("Essential", modifier = Modifier.weight(1f), color = e.textPrimary)
                    Switch(checked = essential, onCheckedChange = { essential = it },
                        colors = SwitchDefaults.colors(checkedThumbColor = e.buttonText, checkedTrackColor = e.textPrimary))
                }

                Column {
                    Text("FEELING", style = MaterialTheme.typography.labelSmall, color = e.textTertiary)
                    Spacer(Modifier.height(6.dp))
                    WasteLevel.values().forEach { w ->
                        Row(
                            Modifier.fillMaxWidth()
                                .background(if (w == waste) e.surfaceSecondary else e.surface, RoundedCornerShape(8.dp))
                                .clickable { waste = w }
                                .padding(12.dp)
                        ) { Text(w.name.replace('_', ' ').lowercase().replaceFirstChar { it.uppercase() }, color = e.textPrimary) }
                    }
                }
            }

            LabeledField("Note", note, { note = it })

            PrimaryButton(
                text = if (existing != null) "Update" else "Save",
                enabled = Money.parse(amount) != null && accountId != null,
                modifier = Modifier.fillMaxWidth(),
                onClick = {
                    val money = Money.parse(amount) ?: return@PrimaryButton
                    if (existing != null) {
                        vm.updateTransaction(existing, existing.copy(
                            amountMinor = money.minor, note = note, accountId = accountId,
                            toAccountId = toAccountId, categoryId = categoryId,
                            isEssential = essential, wasteLevel = waste
                        ))
                    } else {
                        vm.addTransaction(TransactionEntity(
                            type = txType, amountMinor = money.minor,
                            accountId = accountId, toAccountId = toAccountId,
                            categoryId = categoryId, note = note,
                            timestamp = System.currentTimeMillis(),
                            isEssential = essential, wasteLevel = waste
                        ))
                    }
                    nav.popBackStack()
                }
            )

            if (existing != null) {
                SecondaryButton("Delete", onClick = { confirmDelete = true }, modifier = Modifier.fillMaxWidth())
            }
        }
    }
    if (confirmDelete && existing != null) ConfirmDelete({ confirmDelete = false }, {
        vm.deleteTransaction(existing); confirmDelete = false; nav.popBackStack()
    })
}
