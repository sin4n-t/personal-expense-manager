package com.expensemanager.domain

import com.expensemanager.data.db.entity.*
import java.time.*

data class AnalyticsSnapshot(
    val totalExpense: Money,
    val totalIncome: Money,
    val netSavings: Money,
    val averageDaily: Money,
    val highestSpendDay: Pair<LocalDate, Money>?,
    val topCategory: Pair<Long, Money>?,
    val largestExpense: TransactionEntity?,
    val essential: Money,
    val nonEssential: Money,
    val cashSpend: Money,
    val bankSpend: Money,
    val wastefulSpend: Money
)

data class Forecast(
    val expectedDaily: Money,
    val expectedWeekly: Money,
    val expectedMonthly: Money,
    val expectedEndOfMonthBalance: Money,
    val expectedEndOfMonthSavings: Money,
    val categoryPredictions: Map<Long, Money>
)

data class SafeToSpend(
    val safeAmount: Money,
    val safeDaily: Money,
    val safeWeekly: Money,
    val remainingAllowance: Money,
    val expectedBalanceAfterCommitments: Money
)

object FinancialEngine {

    fun analytics(
        transactions: List<TransactionEntity>,
        accounts: List<AccountEntity>,
        categories: List<CategoryEntity>,
        from: Long, to: Long
    ): AnalyticsSnapshot {
        val inRange = transactions.filter { it.timestamp in from..to }
        val expenses = inRange.filter { it.type == TxType.EXPENSE }
        val incomes = inRange.filter { it.type == TxType.INCOME }

        val totalExpense = Money(expenses.sumOf { it.amountMinor })
        val totalIncome = Money(incomes.sumOf { it.amountMinor })
        val net = totalIncome - totalExpense

        val days = ((to - from) / (24 * 3600 * 1000L)).coerceAtLeast(1)
        val avgDaily = Money(totalExpense.minor / days)

        val byDay = expenses.groupBy { Instant.ofEpochMilli(it.timestamp).atZone(ZoneId.systemDefault()).toLocalDate() }
            .mapValues { Money(it.value.sumOf { t -> t.amountMinor }) }
        val highest = byDay.maxByOrNull { it.value.minor }
        val highestPair = highest?.let { it.key to it.value }

        val byCat = expenses.filter { it.categoryId != null }
            .groupBy { it.categoryId!! }.mapValues { Money(it.value.sumOf { t -> t.amountMinor }) }
        val topCat = byCat.maxByOrNull { it.value.minor }?.let { it.key to it.value }

        val largest = expenses.maxByOrNull { it.amountMinor }

        val essential = Money(expenses.filter { it.isEssential }.sumOf { it.amountMinor })
        val nonEssential = Money(expenses.filter { !it.isEssential }.sumOf { it.amountMinor })

        val accMap = accounts.associateBy { it.id }
        val cash = Money(expenses.filter { accMap[it.accountId]?.type == AccountType.CASH }.sumOf { it.amountMinor })
        val bank = Money(expenses.filter { accMap[it.accountId]?.type == AccountType.BANK }.sumOf { it.amountMinor })

        val wasteful = Money(expenses.filter {
            it.wasteLevel == WasteLevel.WASTE || it.wasteLevel == WasteLevel.IMPULSE
        }.sumOf { it.amountMinor })

        return AnalyticsSnapshot(
            totalExpense, totalIncome, net, avgDaily,
            highestPair, topCat, largest,
            essential, nonEssential, cash, bank, wasteful
        )
    }

    fun forecast(
        transactions: List<TransactionEntity>,
        recurring: List<RecurringExpenseEntity>,
        accounts: List<AccountEntity>,
        funds: List<SavingsFundEntity>
    ): Forecast {
        val now = System.currentTimeMillis()
        val thirtyDaysAgo = now - 30L * 24 * 3600 * 1000
        val last30 = transactions.filter { it.type == TxType.EXPENSE && it.timestamp in thirtyDaysAgo..now }
        val totalLast30 = last30.sumOf { it.amountMinor }
        val expectedDaily = Money(totalLast30 / 30)
        val expectedWeekly = Money(expectedDaily.minor * 7)
        val expectedMonthly = Money(expectedDaily.minor * 30)

        val recurringNext30 = recurring.filter { it.isActive && it.nextDueMillis in now..(now + 30L * 24 * 3600 * 1000) }
            .sumOf { it.amountMinor }

        val currentBalance = accounts.filter { !it.archived }.sumOf { it.balanceMinor }
        val currentSavings = funds.sumOf { it.balanceMinor }
        val endOfMonthBalance = Money(currentBalance - expectedMonthly.minor - recurringNext30)
        val endOfMonthSavings = Money(currentSavings + expectedMonthly.minor * 0) // no auto projection

        val catPred = last30.filter { it.categoryId != null }
            .groupBy { it.categoryId!! }.mapValues { Money(it.value.sumOf { t -> t.amountMinor }) }

        return Forecast(expectedDaily, expectedWeekly, expectedMonthly, endOfMonthBalance, endOfMonthSavings, catPred)
    }

    fun safeToSpend(
        accounts: List<AccountEntity>,
        funds: List<SavingsFundEntity>,
        recurring: List<RecurringExpenseEntity>,
        budgets: List<BudgetEntity>,
        transactions: List<TransactionEntity>,
        periodDays: Int
    ): SafeToSpend {
        val now = System.currentTimeMillis()
        val periodEnd = now + periodDays * 24L * 3600 * 1000
        val available = accounts.filter { !it.archived }.sumOf { it.balanceMinor }
        val reservedSavings = funds.sumOf { it.balanceMinor }
        val upcomingNecessary = recurring.filter {
            it.isActive && it.isEssential && it.nextDueMillis in now..periodEnd
        }.sumOf { it.amountMinor }
        // Committed: active budgets for remaining amount (approx). We avoid double counting by taking max of remaining budgets vs 0.
        val remainingBudget = budgets.sumOf { b ->
            val spent = transactions.filter { t ->
                t.type == TxType.EXPENSE && t.timestamp >= b.startMillis &&
                    (b.categoryId == null || t.categoryId == b.categoryId)
            }.sumOf { it.amountMinor }
            (b.amountMinor - spent).coerceAtLeast(0)
        }
        val safe = (available - reservedSavings - upcomingNecessary - remainingBudget).coerceAtLeast(0)
        val safeDaily = safe / periodDays
        return SafeToSpend(
            safeAmount = Money(safe),
            safeDaily = Money(safeDaily),
            safeWeekly = Money(safeDaily * 7),
            remainingAllowance = Money(safe),
            expectedBalanceAfterCommitments = Money(available - upcomingNecessary - remainingBudget)
        )
    }

    /** Recommendations derived strictly from local data. */
    fun recommendations(
        transactions: List<TransactionEntity>,
        categories: List<CategoryEntity>,
        budgets: List<BudgetEntity>,
        accounts: List<AccountEntity>,
        funds: List<SavingsFundEntity>,
        recurring: List<RecurringExpenseEntity>
    ): List<Recommendation> {
        val out = mutableListOf<Recommendation>()
        val now = System.currentTimeMillis()
        val monthStart = LocalDate.now().withDayOfMonth(1).atStartOfDay(ZoneId.systemDefault()).toInstant().toEpochMilli()
        val monthExpenses = transactions.filter { it.type == TxType.EXPENSE && it.timestamp >= monthStart }
        val catMap = categories.associateBy { it.id }

        // 1. Category spikes
        monthExpenses.groupBy { it.categoryId }.forEach { (cid, list) ->
            val total = list.sumOf { it.amountMinor }
            if (total > 100_000L) { // > ₹1000
                val catName = catMap[cid]?.name ?: "Uncategorised"
                val potential = (total * 0.25).toLong()
                out += Recommendation(
                    title = "Reduce spending in $catName",
                    detail = "You've spent ${Money(total).format()} on $catName this month.",
                    potentialSaving = Money(potential),
                    action = "Try reducing by 25% — approximately ${Money(potential).format()} per month."
                )
            }
        }

        // 2. Wasteful spending
        val wasteful = monthExpenses.filter { it.wasteLevel == WasteLevel.WASTE || it.wasteLevel == WasteLevel.IMPULSE }
            .sumOf { it.amountMinor }
        if (wasteful > 50_000L) {
            out += Recommendation(
                title = "Cut back on impulse purchases",
                detail = "You've flagged ${Money(wasteful).format()} as wasteful or impulsive this month.",
                potentialSaving = Money(wasteful),
                action = "Setting aside even half could free up ${Money(wasteful / 2).format()}."
            )
        }

        // 3. Emergency fund low
        val essential30 = transactions.filter {
            it.type == TxType.EXPENSE && it.isEssential &&
                it.timestamp >= now - 30L * 24 * 3600 * 1000
        }.sumOf { it.amountMinor }
        val emergency = funds.filter { it.isEmergency }.sumOf { it.balanceMinor }
        if (essential30 > 0 && emergency < essential30 * 3) {
            out += Recommendation(
                title = "Build your emergency fund",
                detail = "Your monthly essentials average ${Money(essential30).format()}. A 3-month cushion would be ${Money(essential30 * 3).format()}.",
                potentialSaving = Money(essential30 * 3 - emergency),
                action = "Aim to add ${Money(essential30 / 3).format()} monthly to your emergency fund."
            )
        }

        // 4. Subscriptions
        val subs = monthExpenses.filter {
            val n = catMap[it.categoryId]?.name?.lowercase() ?: ""
            n.contains("subscription")
        }.sumOf { it.amountMinor }
        if (subs > 20_000L) {
            out += Recommendation(
                title = "Review your subscriptions",
                detail = "Subscription costs total ${Money(subs).format()} this month.",
                potentialSaving = Money(subs / 3),
                action = "Audit your active subscriptions — cancelling unused ones can save a lot."
            )
        }

        return out
    }
}

data class Recommendation(
    val title: String,
    val detail: String,
    val potentialSaving: Money,
    val action: String
)