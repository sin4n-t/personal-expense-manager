package com.expensemanager.ui.screens

import androidx.compose.foundation.background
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
import com.expensemanager.data.db.entity.GoalEntity
import com.expensemanager.data.db.entity.Priority
import com.expensemanager.domain.Money
import com.expensemanager.ui.components.*
import com.expensemanager.ui.theme.LocalExtended
import com.expensemanager.viewmodel.AppViewModel
import java.time.LocalDate
import java.time.ZoneId

@Composable
fun GoalsScreen(vm: AppViewModel, nav: NavController) {
    val e = LocalExtended.current
    val goals by vm.goals.collectAsStateWithLifecycle()
    val currency by vm.currency.collectAsStateWithLifecycle()
    val hide by vm.hideAmounts.collectAsStateWithLifecycle()
    var showAdd by remember { mutableStateOf(false) }
    var contributing by remember { mutableStateOf<GoalEntity?>(null) }
    var deleting by remember { mutableStateOf<GoalEntity?>(null) }
    var revision by remember { mutableStateOf(0) }
    var totals by remember { mutableStateOf<Map<Long, Long>>(emptyMap()) }

    LaunchedEffect(goals, revision) {
        goals.forEach { g -> vm.goalTotal(g.id) { value -> totals = totals + (g.id to value) } }
    }

    Column(Modifier.fillMaxSize().background(e.bg)) {
        TopBar("Financial goals", onBack = { nav.popBackStack() }, actions = {
            IconButton(onClick = { showAdd = true }) { Icon(Icons.Default.Add, "Add", tint = e.textPrimary) }
        })
        if (goals.isEmpty()) {
            EmptyState(Icons.Default.Flag, "No goals", "Set a target and track progress.",
                action = "New goal", onAction = { showAdd = true })
        } else {
            LazyColumn(Modifier.fillMaxSize().padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                items(goals, key = { it.id }) { g ->
                    val saved = totals[g.id] ?: 0L
                    val frac = (saved.toFloat() / g.targetMinor.coerceAtLeast(1)).coerceIn(0f, 1f)
                    AppCard(Modifier.fillMaxWidth()) {
                        Row(Modifier.fillMaxWidth()) {
                            Text(g.name, modifier = Modifier.weight(1f), style = MaterialTheme.typography.titleMedium, color = e.textPrimary)
                            Text(g.priority.name, style = MaterialTheme.typography.labelSmall, color = e.textTertiary)
                        }
                        Spacer(Modifier.height(8.dp))
                        LinearProgressIndicator(progress = { frac }, modifier = Modifier.fillMaxWidth().height(6.dp),
                            color = e.textPrimary, trackColor = e.surfaceSecondary)
                        Spacer(Modifier.height(8.dp))
                        Row {
                            StatBlock("Saved", Money(saved).format(currency, hide), modifier = Modifier.weight(1f))
                            StatBlock("Target", Money(g.targetMinor).format(currency, hide), modifier = Modifier.weight(1f))
                        }
                        g.targetDate?.let { d ->
                            val daysLeft = ((d - System.currentTimeMillis()) / (24 * 3600 * 1000L)).coerceAtLeast(0)
                            val remaining = (g.targetMinor - saved).coerceAtLeast(0)
                            Spacer(Modifier.height(4.dp))
                            Text("${daysLeft} days left • need ${Money(remaining / daysLeft.coerceAtLeast(1)).format(currency, hide)}/day",
                                color = e.textTertiary, style = MaterialTheme.typography.bodySmall)
                        }
                        Spacer(Modifier.height(12.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            SecondaryButton("Contribute", onClick = {
                                contributing = g
                            }, modifier = Modifier.weight(1f))
                            SecondaryButton("Delete", onClick = { deleting = g }, modifier = Modifier.weight(1f))
                        }
                    }
                }
            }
        }
    }

    deleting?.let { g -> ConfirmDelete({ deleting = null }, { vm.deleteGoal(g); deleting = null }) }
    contributing?.let { g ->
        val accounts by vm.accounts.collectAsStateWithLifecycle()
        var amount by remember(g.id) { mutableStateOf("") }
        var account by remember(g.id) { mutableStateOf(accounts.firstOrNull()?.id) }
        var error by remember(g.id) { mutableStateOf("") }
        AlertDialog(onDismissRequest = { contributing = null }, title = { Text("Contribute to goal") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    LabeledField("Amount", amount, { amount = it })
                    Text("Pay from account")
                    accounts.forEach { a ->
                        FilterChip(selected = account == a.id, onClick = { account = a.id },
                            label = { Text(a.name) })
                    }
                    if (error.isNotEmpty()) Text(error)
                }
            },
            confirmButton = { TextButton(onClick = {
                val m = Money.parse(amount)
                val id = account
                if (m == null || m.minor <= 0 || id == null) error = "Enter an amount and select an account."
                else vm.contributeToGoal(g.id, m.minor, id) { ok ->
                    if (ok) { revision++; contributing = null } else error = "Insufficient balance or invalid goal."
                }
            }) { Text("Contribute") } },
            dismissButton = { TextButton(onClick = { contributing = null }) { Text("Cancel") } })
    }
    if (showAdd) {
        var name by remember { mutableStateOf("") }
        var target by remember { mutableStateOf("") }
        var priority by remember { mutableStateOf(Priority.MEDIUM) }
        var hasDate by remember { mutableStateOf(false) }
        var dateStr by remember { mutableStateOf(LocalDate.now().plusMonths(6).toString()) }
        AlertDialog(
            onDismissRequest = { showAdd = false },
            title = { Text("New goal") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    LabeledField("Name", name, { name = it })
                    LabeledField("Target amount", target, { target = it })
                    Row { Text("Has deadline", modifier = Modifier.weight(1f)); Switch(hasDate, { hasDate = it }) }
                    if (hasDate) LabeledField("Target date (YYYY-MM-DD)", dateStr, { dateStr = it })
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Priority.values().forEach { p ->
                            FilterChip(selected = priority == p, onClick = { priority = p }, label = { Text(p.name.take(4)) })
                        }
                    }
                }
            },
            confirmButton = { TextButton(onClick = {
                val m = Money.parse(target) ?: return@TextButton
                val date = if (hasDate) runCatching { LocalDate.parse(dateStr) }.getOrNull() ?: return@TextButton else null
                val d = date?.atStartOfDay(ZoneId.systemDefault())?.toInstant()?.toEpochMilli()
                if (name.isNotBlank() && m.minor > 0) { vm.addGoal(name, m.minor, d, priority); showAdd = false }
            }) { Text("Add") } },
            dismissButton = { TextButton(onClick = { showAdd = false }) { Text("Cancel") } }
        )
    }
}