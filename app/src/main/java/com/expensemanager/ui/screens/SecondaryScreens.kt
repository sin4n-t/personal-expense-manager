package com.expensemanager.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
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
fun RecurringScreen(vm: AppViewModel, nav: NavController) {
    val e = LocalExtended.current
    var deleting by remember { mutableStateOf<RecurringExpenseEntity?>(null) }
    val list by vm.recurring.collectAsStateWithLifecycle()
    val accounts by vm.accounts.collectAsStateWithLifecycle()
    val currency by vm.currency.collectAsStateWithLifecycle()
    val hide by vm.hideAmounts.collectAsStateWithLifecycle()
    var showAdd by remember { mutableStateOf(false) }

    Column(Modifier.fillMaxSize().background(e.bg)) {
        TopBar("Recurring expenses", onBack = { nav.popBackStack() }, actions = {
            IconButton(onClick = { showAdd = true }) { Icon(Icons.Default.Add, null, tint = e.textPrimary) }
        })
        if (list.isEmpty()) EmptyState(Icons.Default.Repeat, "No recurring expenses", "Add rent, bills, subscriptions.")
        else LazyColumn(Modifier.fillMaxSize().padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            items(list, key = { it.id }) { r ->
                AppCard(Modifier.fillMaxWidth()) {
                    Row(Modifier.fillMaxWidth()) {
                        Text(r.name, modifier = Modifier.weight(1f), style = MaterialTheme.typography.titleMedium, color = e.textPrimary)
                        Text(Money(r.amountMinor).format(currency, hide), color = e.textPrimary)
                    }
                    Text("Due ${Instant.ofEpochMilli(r.nextDueMillis).atZone(ZoneId.systemDefault()).format(DateTimeFormatter.ofPattern("dd MMM yyyy"))}",
                        color = e.textTertiary, style = MaterialTheme.typography.bodySmall)
                    Spacer(Modifier.height(8.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        SecondaryButton("Mark paid", onClick = { vm.markRecurringPaid(r) }, modifier = Modifier.weight(1f))
                        SecondaryButton("Delete", onClick = { deleting = r }, modifier = Modifier.weight(1f))
                    }
                }
            }
        }
    }
    deleting?.let { r -> ConfirmDelete({ deleting = null }, { vm.deleteRecurring(r); deleting = null }) }
    if (showAdd) AddRecurringDialog(vm, accounts) { showAdd = false }
}

@Composable
private fun AddRecurringDialog(vm: AppViewModel, accounts: List<AccountEntity>, onDismiss: () -> Unit) {
    var name by remember { mutableStateOf("") }
    var amount by remember { mutableStateOf("") }
    var freq by remember { mutableStateOf(RecurrenceType.MONTHLY) }
    AlertDialog(
        onDismissRequest = onDismiss, title = { Text("New recurring expense") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                LabeledField("Name", name, { name = it })
                LabeledField("Amount", amount, { amount = it })
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf(RecurrenceType.DAILY, RecurrenceType.WEEKLY, RecurrenceType.MONTHLY, RecurrenceType.YEARLY).forEach { f ->
                        FilterChip(selected = freq == f, onClick = { freq = f }, label = { Text(f.name.take(3)) })
                    }
                }
            }
        },
        confirmButton = { TextButton(onClick = {
            val m = Money.parse(amount) ?: return@TextButton
            if (name.isNotBlank()) {
                vm.addRecurring(RecurringExpenseEntity(
                    name = name, amountMinor = m.minor, frequency = freq,
                    nextDueMillis = System.currentTimeMillis() + 7L * 24 * 3600 * 1000,
                    accountId = accounts.firstOrNull()?.id
                ))
                onDismiss()
            }
        }) { Text("Add") } },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel") } }
    )
}

@Composable
fun TodoScreen(vm: AppViewModel, nav: NavController) {
    val e = LocalExtended.current
    var deleting by remember { mutableStateOf<TodoTaskEntity?>(null) }
    val list by vm.todoTasks.collectAsStateWithLifecycle()
    var showAdd by remember { mutableStateOf(false) }
    Column(Modifier.fillMaxSize().background(e.bg)) {
        TopBar("To-Do", onBack = { nav.popBackStack() }, actions = {
            IconButton(onClick = { showAdd = true }) { Icon(Icons.Default.Add, null, tint = e.textPrimary) }
        })
        if (list.isEmpty()) EmptyState(Icons.Default.CheckCircle, "No tasks", "Add a task to get started.")
        else LazyColumn(Modifier.fillMaxSize().padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            items(list, key = { it.id }) { t ->
                AppCard(Modifier.fillMaxWidth()) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Checkbox(checked = t.completed, onCheckedChange = { vm.toggleTodo(t) })
                        Text(t.title, modifier = Modifier.weight(1f), color = e.textPrimary)
                        IconButton(onClick = { deleting = t }) { Icon(Icons.Default.Delete, null, tint = e.textTertiary) }
                    }
                }
            }
        }
    }
    deleting?.let { t -> ConfirmDelete({ deleting = null }, { vm.deleteTodo(t); deleting = null }) }
    if (showAdd) {
        var title by remember { mutableStateOf("") }
        AlertDialog(onDismissRequest = { showAdd = false }, title = { Text("New task") },
            text = { LabeledField("Title", title, { title = it }) },
            confirmButton = { TextButton(onClick = {
                if (title.isNotBlank()) { vm.addTodo(title, null, Priority.MEDIUM); showAdd = false }
            }) { Text("Add") } },
            dismissButton = { TextButton(onClick = { showAdd = false }) { Text("Cancel") } })
    }
}

@Composable
fun ToBuyScreen(vm: AppViewModel, nav: NavController) {
    val e = LocalExtended.current
    var deleting by remember { mutableStateOf<ToBuyItemEntity?>(null) }
    var buying by remember { mutableStateOf<ToBuyItemEntity?>(null) }
    val accounts by vm.accounts.collectAsStateWithLifecycle()
    val list by vm.toBuyItems.collectAsStateWithLifecycle()
    val currency by vm.currency.collectAsStateWithLifecycle()
    val hide by vm.hideAmounts.collectAsStateWithLifecycle()
    var showAdd by remember { mutableStateOf(false) }
    Column(Modifier.fillMaxSize().background(e.bg)) {
        TopBar("To-Buy", onBack = { nav.popBackStack() }, actions = {
            IconButton(onClick = { showAdd = true }) { Icon(Icons.Default.Add, null, tint = e.textPrimary) }
        })
        if (list.isEmpty()) EmptyState(Icons.Default.ShoppingCart, "Nothing to buy", "Add items you plan to purchase.")
        else LazyColumn(Modifier.fillMaxSize().padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            items(list, key = { it.id }) { i ->
                AppCard(Modifier.fillMaxWidth()) {
                    Row {
                        Text(i.name, modifier = Modifier.weight(1f), color = e.textPrimary)
                        Text(Money(i.estimatedPriceMinor).format(currency, hide), color = e.textPrimary)
                    }
                    if (i.priority != Priority.MEDIUM) Text(i.priority.name, style = MaterialTheme.typography.labelSmall, color = e.textTertiary)
                    Spacer(Modifier.height(8.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        SecondaryButton("Purchased", onClick = { buying = i }, modifier = Modifier.weight(1f))
                        SecondaryButton("Delete", onClick = { deleting = i }, modifier = Modifier.weight(1f))
                    }
                }
            }
        }
    }
    deleting?.let { i -> ConfirmDelete({ deleting = null }, { vm.deleteToBuy(i); deleting = null }) }
    buying?.let { i ->
        var amount by remember(i.id) { mutableStateOf((i.estimatedPriceMinor / 100.0).toString()) }
        var account by remember(i.id) { mutableStateOf(accounts.firstOrNull()?.id) }
        var error by remember(i.id) { mutableStateOf("") }
        AlertDialog(onDismissRequest = { buying = null }, title = { Text("Confirm purchase") },
            text = { Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(i.name)
                LabeledField("Actual price", amount, { amount = it })
                Text("Pay from account")
                accounts.forEach { a -> FilterChip(selected = account == a.id, onClick = { account = a.id }, label = { Text(a.name) }) }
                if (error.isNotEmpty()) Text(error)
            } },
            confirmButton = { TextButton(onClick = {
                val m = Money.parse(amount)
                val id = account
                if (m == null || m.minor <= 0 || id == null) error = "Enter a valid price and account."
                else vm.purchaseItem(i, id, m.minor) { ok ->
                    if (ok) buying = null else error = "Insufficient balance or item already purchased."
                }
            }) { Text("Purchase") } },
            dismissButton = { TextButton(onClick = { buying = null }) { Text("Cancel") } })
    }
    if (showAdd) {
        var name by remember { mutableStateOf("") }
        var price by remember { mutableStateOf("") }
        AlertDialog(onDismissRequest = { showAdd = false }, title = { Text("New item") },
            text = { Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                LabeledField("Name", name, { name = it })
                LabeledField("Estimated price", price, { price = it })
            } },
            confirmButton = { TextButton(onClick = {
                val m = Money.parse(price) ?: return@TextButton
                if (name.isNotBlank()) { vm.addToBuy(name, m.minor, Priority.MEDIUM, false); showAdd = false }
            }) { Text("Add") } },
            dismissButton = { TextButton(onClick = { showAdd = false }) { Text("Cancel") } })
    }
}

@Composable
fun TravelScreen(vm: AppViewModel, nav: NavController) {
    val e = LocalExtended.current
    val list by vm.travelPlans.collectAsStateWithLifecycle()
    val currency by vm.currency.collectAsStateWithLifecycle()
    val hide by vm.hideAmounts.collectAsStateWithLifecycle()
    var showAdd by remember { mutableStateOf(false) }
    Column(Modifier.fillMaxSize().background(e.bg)) {
        TopBar("Travel plans", onBack = { nav.popBackStack() }, actions = {
            IconButton(onClick = { showAdd = true }) { Icon(Icons.Default.Add, null, tint = e.textPrimary) }
        })
        if (list.isEmpty()) EmptyState(Icons.Default.DirectionsTransit, "No travel plans", "Plan a commute or a trip.")
        else LazyColumn(Modifier.fillMaxSize().padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            items(list, key = { it.id }) { t ->
                AppCard(Modifier.fillMaxWidth()) {
                    Row {
                        Text("${t.origin} → ${t.destination}", modifier = Modifier.weight(1f), color = e.textPrimary)
                        val total = t.estimatedFareMinor + t.returnFareMinor + t.foodMinor + t.additionalMinor
                        Text(Money(total).format(currency, hide), color = e.textPrimary)
                    }
                    Text("${t.method} • ${Instant.ofEpochMilli(t.travelMillis).atZone(ZoneId.systemDefault()).format(DateTimeFormatter.ofPattern("dd MMM yyyy"))}",
                        color = e.textTertiary, style = MaterialTheme.typography.bodySmall)
                    Spacer(Modifier.height(8.dp))
                    SecondaryButton("Delete", onClick = { vm.deleteTravel(t) }, modifier = Modifier.fillMaxWidth())
                }
            }
        }
    }
    if (showAdd) {
        var origin by remember { mutableStateOf("") }
        var dest by remember { mutableStateOf("") }
        var fare by remember { mutableStateOf("") }
        var method by remember { mutableStateOf("Bus") }
        AlertDialog(onDismissRequest = { showAdd = false }, title = { Text("New travel plan") },
            text = { Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                LabeledField("From", origin, { origin = it })
                LabeledField("To", dest, { dest = it })
                LabeledField("Estimated fare", fare, { fare = it })
                LabeledField("Method (bus, train, auto…)", method, { method = it })
            } },
            confirmButton = { TextButton(onClick = {
                val m = Money.parse(fare) ?: return@TextButton
                if (origin.isNotBlank() && dest.isNotBlank()) {
                    vm.addTravel(TravelPlanEntity(origin = origin, destination = dest,
                        travelMillis = System.currentTimeMillis(), method = method, estimatedFareMinor = m.minor))
                    showAdd = false
                }
            }) { Text("Add") } },
            dismissButton = { TextButton(onClick = { showAdd = false }) { Text("Cancel") } })
    }
}

@Composable
fun PurchaseAssistantScreen(vm: AppViewModel, nav: NavController) {
    val e = LocalExtended.current
    val accounts by vm.accounts.collectAsStateWithLifecycle()
    val currency by vm.currency.collectAsStateWithLifecycle()
    val hide by vm.hideAmounts.collectAsStateWithLifecycle()
    var amount by remember { mutableStateOf("") }
    val total by vm.totalBalance.collectAsStateWithLifecycle()
    val safe = remember(accounts) { vm.safeToSpend(30) }
    val price = Money.parse(amount) ?: Money.ZERO

    Column(Modifier.fillMaxSize().background(e.bg)) {
        TopBar("Purchase assistant", onBack = { nav.popBackStack() })
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
            Text("Should you buy it?", style = MaterialTheme.typography.titleLarge, color = e.textPrimary)
            LabeledField("Price", amount, { amount = it })
            AppCard(Modifier.fillMaxWidth()) {
                if (price.minor > 0) {
                    val affordable = price.minor <= safe.safeAmount.minor
                    val pct = if (total.minor > 0) (price.minor * 100 / total.minor) else 0
                    StatBlock("Affordable now", if (affordable) "Yes" else "No")
                    Spacer(Modifier.height(12.dp))
                    StatBlock("Safe to spend", safe.safeAmount.format(currency, hide))
                    Spacer(Modifier.height(12.dp))
                    StatBlock("Remaining after", (safe.safeAmount - price).format(currency, hide))
                    Spacer(Modifier.height(12.dp))
                    StatBlock("% of your money", "$pct%")
                } else {
                    Text("Enter a price to see assessment.", color = e.textTertiary)
                }
            }
        }
    }
}