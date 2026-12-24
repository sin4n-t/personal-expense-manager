package com.expensemanager.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavController
import com.expensemanager.data.db.entity.*
import com.expensemanager.domain.Money
import com.expensemanager.ui.components.*
import com.expensemanager.ui.theme.LocalExtended
import com.expensemanager.viewmodel.AppViewModel
import java.time.Instant
import java.time.ZoneId
import java.time.format.DateTimeFormatter

@Composable
fun TransactionsScreen(vm: AppViewModel, nav: NavController) {
    val e = LocalExtended.current
    val transactions by vm.transactions.collectAsStateWithLifecycle()
    val categories by vm.categories.collectAsStateWithLifecycle()
    val accounts by vm.accounts.collectAsStateWithLifecycle()
    val currency by vm.currency.collectAsStateWithLifecycle()
    val hide by vm.hideAmounts.collectAsStateWithLifecycle()

    var query by remember { mutableStateOf("") }
    var filterType by remember { mutableStateOf<TxType?>(null) }

    var rating by remember { mutableStateOf<WasteLevel?>(null) }
    val catMap = categories.associateBy { it.id }
    val accMap = accounts.associateBy { it.id }
    val filtered = transactions.filter { t ->
        (query.isBlank() || t.note.contains(query, ignoreCase = true) || (catMap[t.categoryId]?.name?.contains(query, ignoreCase = true) ?: false))
            && (filterType == null || t.type == filterType) && (rating == null || t.wasteLevel == rating)
    }

    Column(Modifier.fillMaxSize().background(e.bg)) {
        TopBar("Transactions", actions = {
            IconButton(onClick = { nav.navigate("tx_add/EXPENSE") }) {
                Icon(Icons.Default.Add, "Add", tint = e.textPrimary)
            }
        })

        Row(Modifier.padding(horizontal = 16.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            FilterChip(selected = filterType == null, onClick = { filterType = null },
                label = { Text("All") },
                colors = FilterChipDefaults.filterChipColors(selectedContainerColor = e.textPrimary, selectedLabelColor = e.buttonText,
                    containerColor = e.surface, labelColor = e.textSecondary))
            FilterChip(selected = filterType == TxType.EXPENSE, onClick = { filterType = TxType.EXPENSE },
                label = { Text("Expense") },
                colors = FilterChipDefaults.filterChipColors(selectedContainerColor = e.textPrimary, selectedLabelColor = e.buttonText,
                    containerColor = e.surface, labelColor = e.textSecondary))
            FilterChip(selected = filterType == TxType.INCOME, onClick = { filterType = TxType.INCOME },
                label = { Text("Income") },
                colors = FilterChipDefaults.filterChipColors(selectedContainerColor = e.textPrimary, selectedLabelColor = e.buttonText,
                    containerColor = e.surface, labelColor = e.textSecondary))
        }
        Spacer(Modifier.height(8.dp))
        OutlinedTextField(
            value = query, onValueChange = { query = it },
            placeholder = { Text("Search") },
            leadingIcon = { Icon(Icons.Default.Search, null, tint = e.textTertiary) },
            modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp),
            shape = RoundedCornerShape(10.dp), singleLine = true,
            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = e.textPrimary, unfocusedBorderColor = e.border,
                focusedTextColor = e.textPrimary, unfocusedTextColor = e.textPrimary,
                cursorColor = e.textPrimary, focusedContainerColor = e.surface, unfocusedContainerColor = e.surface
            )
        )
        Spacer(Modifier.height(8.dp))

        Row(Modifier.fillMaxWidth().horizontalScroll(androidx.compose.foundation.rememberScrollState()).padding(horizontal = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            FilterChip(selected = rating == null, onClick = { rating = null }, label = { Text("All ratings") })
            WasteLevel.values().forEach { w ->
                FilterChip(selected = rating == w, onClick = { rating = w },
                    label = { Text(w.name.replace('_', ' ').lowercase()) })
            }
        }
        if (filtered.isEmpty()) {
            EmptyState(Icons.Default.Receipt, "No transactions", "Start by recording your first expense.",
                action = "Add expense", onAction = { nav.navigate("tx_add/EXPENSE") })
        } else {
            LazyColumn(Modifier.fillMaxSize().padding(horizontal = 16.dp)) {
                items(filtered, key = { it.id }) { t ->
                    Row(Modifier.fillMaxWidth().clickable { nav.navigate("tx_detail/${t.id}") }
                        .padding(vertical = 12.dp), verticalAlignment = Alignment.CenterVertically) {
                        Column(Modifier.weight(1f)) {
                            Text(catMap[t.categoryId]?.name ?: t.type.name, color = e.textPrimary, style = MaterialTheme.typography.bodyLarge)
                            Text(
                                "${accMap[t.accountId]?.name ?: ""} • ${
                                    Instant.ofEpochMilli(t.timestamp).atZone(ZoneId.systemDefault())
                                        .format(DateTimeFormatter.ofPattern("dd MMM, HH:mm"))
                                }",
                                color = e.textTertiary, style = MaterialTheme.typography.bodySmall
                            )
                        }
                        Text(
                            (if (t.type == TxType.EXPENSE) "−" else if (t.type == TxType.INCOME) "+" else "") + Money(t.amountMinor).format(currency, hide),
                            color = e.textPrimary
                        )
                    }
                    Divider()
                }
            }
        }
    }
}
@Composable
fun TransactionDetailScreen(vm: AppViewModel, nav: NavController, id: Long) {
    val e = LocalExtended.current
    val txs by vm.transactions.collectAsStateWithLifecycle()
    val cats by vm.categories.collectAsStateWithLifecycle()
    val accounts by vm.accounts.collectAsStateWithLifecycle()
    val currency by vm.currency.collectAsStateWithLifecycle()
    val hide by vm.hideAmounts.collectAsStateWithLifecycle()
    val t = txs.firstOrNull { it.id == id }
    var deleting by remember { mutableStateOf(false) }
    Column(Modifier.fillMaxSize().background(e.bg)) {
        TopBar("Transaction details", onBack = { nav.popBackStack() })
        if (t != null) Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            AppCard(Modifier.fillMaxWidth()) {
                StatBlock("Amount", Money(t.amountMinor).format(currency, hide))
                StatBlock("Name / note", t.note.ifBlank { "—" })
                StatBlock("Date and time", Instant.ofEpochMilli(t.timestamp).atZone(ZoneId.systemDefault())
                    .format(DateTimeFormatter.ofPattern("dd MMM yyyy, HH:mm")))
                StatBlock("Category", cats.firstOrNull { it.id == t.categoryId }?.name ?: "—")
                StatBlock("Account", accounts.firstOrNull { it.id == t.accountId }?.name ?: "—")
                StatBlock("Rating", t.wasteLevel.name.replace('_', ' ').lowercase())
                StatBlock("Type", t.type.name)
            }
            PrimaryButton("Edit", onClick = { nav.navigate("tx_edit/$id") }, modifier = Modifier.fillMaxWidth())
            SecondaryButton("Delete", onClick = { deleting = true }, modifier = Modifier.fillMaxWidth())
        }
    }
    if (deleting && t != null) ConfirmDelete({ deleting = false }, {
        vm.deleteTransaction(t); deleting = false; nav.popBackStack()
    })
}
