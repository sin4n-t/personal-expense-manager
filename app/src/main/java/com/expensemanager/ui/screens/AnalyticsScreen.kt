package com.expensemanager.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavController
import com.expensemanager.data.db.entity.TxType
import com.expensemanager.domain.Money
import com.expensemanager.ui.charts.BarChart
import com.expensemanager.ui.charts.LineChart
import com.expensemanager.ui.charts.PieChart
import com.expensemanager.ui.components.*
import com.expensemanager.ui.theme.LocalExtended
import com.expensemanager.viewmodel.AppViewModel
import java.time.LocalDate
import java.time.ZoneId

@Composable
fun AnalyticsScreen(vm: AppViewModel, nav: NavController) {
    val e = LocalExtended.current
    val transactions by vm.transactions.collectAsStateWithLifecycle()
    val accounts by vm.accounts.collectAsStateWithLifecycle()
    val categories by vm.categories.collectAsStateWithLifecycle()
    val currency by vm.currency.collectAsStateWithLifecycle()
    val hide by vm.hideAmounts.collectAsStateWithLifecycle()
    val recs = remember(transactions, categories) { vm.recommendations() }
    val forecast = remember(transactions, accounts) { vm.forecast() }

    val monthStart = LocalDate.now().withDayOfMonth(1).atStartOfDay(ZoneId.systemDefault()).toInstant().toEpochMilli()
    val monthEnd = System.currentTimeMillis()
    val snap = remember(transactions, accounts, categories) { vm.analytics(monthStart, monthEnd) }

    val catMap = categories.associateBy { it.id }

    // Daily expenses for last 14 days
    val dailyData = (13 downTo 0).map { offset ->
        val date = LocalDate.now().minusDays(offset.toLong())
        val dayStart = date.atStartOfDay(ZoneId.systemDefault()).toInstant().toEpochMilli()
        val dayEnd = date.plusDays(1).atStartOfDay(ZoneId.systemDefault()).toInstant().toEpochMilli()
        transactions.filter { it.type == TxType.EXPENSE && it.timestamp in dayStart until dayEnd }.sumOf { it.amountMinor }.toFloat() / 100f
    }

    Column(Modifier.fillMaxSize().background(e.bg).verticalScroll(rememberScrollState())) {
        TopBar("Insights", onBack = { nav.popBackStack() })
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
            AppCard(Modifier.fillMaxWidth()) {
                Row(Modifier.fillMaxWidth()) {
                    StatBlock("Spent", snap.totalExpense.format(currency, hide), modifier = Modifier.weight(1f))
                    StatBlock("Income", snap.totalIncome.format(currency, hide), modifier = Modifier.weight(1f))
                }
                Spacer(Modifier.height(12.dp))
                Row(Modifier.fillMaxWidth()) {
                    StatBlock("Net", snap.netSavings.format(currency, hide), modifier = Modifier.weight(1f))
                    StatBlock("Avg/day", snap.averageDaily.format(currency, hide), modifier = Modifier.weight(1f))
                }
            }

            AppCard(Modifier.fillMaxWidth()) {
                SectionHeader("Daily spending (14 days)")
                Spacer(Modifier.height(8.dp))
                LineChart(values = dailyData, color = e.textPrimary, modifier = Modifier.fillMaxWidth().height(120.dp))
            }

            AppCard(Modifier.fillMaxWidth()) {
                SectionHeader("Top categories")
                Spacer(Modifier.height(8.dp))
                val catSpend = transactions.filter { it.type == TxType.EXPENSE && it.timestamp >= monthStart && it.categoryId != null }
                    .groupBy { it.categoryId!! }.mapValues { it.value.sumOf { t -> t.amountMinor } }
                val sorted = catSpend.entries.sortedByDescending { it.value }.take(5)
                sorted.forEach { (cid, amt) ->
                    Row(Modifier.fillMaxWidth().padding(vertical = 6.dp)) {
                        Text(catMap[cid]?.name ?: "Other", modifier = Modifier.weight(1f), color = e.textPrimary)
                        Text(Money(amt).format(currency, hide), color = e.textPrimary)
                    }
                }
                Spacer(Modifier.height(8.dp))
                if (sorted.isNotEmpty()) {
                    PieChart(
                        values = sorted.map { it.value.toFloat() },
                        colors = listOf(Color(0xFF171717), Color(0xFF4D4D4D), Color(0xFF7A7A7A), Color(0xFFA6A6A6), Color(0xFFD0D0D0)),
                        modifier = Modifier.fillMaxWidth().height(180.dp)
                    )
                }
            }

            AppCard(Modifier.fillMaxWidth()) {
                SectionHeader("Essential vs non-essential")
                Spacer(Modifier.height(8.dp))
                Row(Modifier.fillMaxWidth()) {
                    StatBlock("Essential", snap.essential.format(currency, hide), modifier = Modifier.weight(1f))
                    StatBlock("Non-essential", snap.nonEssential.format(currency, hide), modifier = Modifier.weight(1f))
                }
                Spacer(Modifier.height(8.dp))
                Row(Modifier.fillMaxWidth()) {
                    StatBlock("Cash", snap.cashSpend.format(currency, hide), modifier = Modifier.weight(1f))
                    StatBlock("Bank", snap.bankSpend.format(currency, hide), modifier = Modifier.weight(1f))
                }
            }

            AppCard(Modifier.fillMaxWidth()) {
                SectionHeader("Forecast")
                Spacer(Modifier.height(8.dp))
                Row(Modifier.fillMaxWidth()) {
                    StatBlock("Daily", forecast.expectedDaily.format(currency, hide), modifier = Modifier.weight(1f))
                    StatBlock("Weekly", forecast.expectedWeekly.format(currency, hide), modifier = Modifier.weight(1f))
                    StatBlock("Monthly", forecast.expectedMonthly.format(currency, hide), modifier = Modifier.weight(1f))
                }
                Spacer(Modifier.height(8.dp))
                Text("These are estimates based on your last 30 days of spending.",
                    color = e.textTertiary, style = MaterialTheme.typography.bodySmall)
            }

            Spacer(Modifier.height(32.dp))
        }
    }
}