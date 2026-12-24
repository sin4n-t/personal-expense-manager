package com.expensemanager.viewmodel

import androidx.room.withTransaction
import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.expensemanager.ExpenseApp
import com.expensemanager.data.db.entity.*
import com.expensemanager.domain.*
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import java.time.LocalDate
import java.time.ZoneId

class AppViewModel(app: Application) : AndroidViewModel(app) {
    private val a = app as ExpenseApp
    private val prefs = a.prefs

    val accounts = a.accountRepo.observeAll().stateIn(viewModelScope, SharingStarted.Eagerly, emptyList())
    val transactions = a.transactionRepo.observeAll().stateIn(viewModelScope, SharingStarted.Eagerly, emptyList())
    val categories = a.categoryRepo.observeAll().stateIn(viewModelScope, SharingStarted.Eagerly, emptyList())
    val budgets = a.budgetRepo.observeActive().stateIn(viewModelScope, SharingStarted.Eagerly, emptyList())
    val savingsFunds = a.savingsRepo.observeFunds().stateIn(viewModelScope, SharingStarted.Eagerly, emptyList())
    val goals = a.goalRepo.observeAll().stateIn(viewModelScope, SharingStarted.Eagerly, emptyList())
    val recurring = a.database.recurringExpenseDao().observeAll().stateIn(viewModelScope, SharingStarted.Eagerly, emptyList())
    val todoTasks = a.database.todoTaskDao().observeAll().stateIn(viewModelScope, SharingStarted.Eagerly, emptyList())
    val toBuyItems = a.database.toBuyItemDao().observeAll().stateIn(viewModelScope, SharingStarted.Eagerly, emptyList())
    val travelPlans = a.database.travelPlanDao().observeAll().stateIn(viewModelScope, SharingStarted.Eagerly, emptyList())
    val incomeSources = a.database.incomeSourceDao().observeAll().stateIn(viewModelScope, SharingStarted.Eagerly, emptyList())

    val darkTheme = prefs.darkTheme.stateIn(viewModelScope, SharingStarted.Eagerly, false)
    val amoled = prefs.amoled.stateIn(viewModelScope, SharingStarted.Eagerly, false)
    val hideAmounts = prefs.hideAmounts.stateIn(viewModelScope, SharingStarted.Eagerly, false)
    val currency = prefs.currency.stateIn(viewModelScope, SharingStarted.Eagerly, "₹")
    val pinEnabled = prefs.pinEnabled.stateIn(viewModelScope, SharingStarted.Eagerly, false)
    val setupDone = prefs.setupDone.stateIn(viewModelScope, SharingStarted.Eagerly, false)

    // Derived state
    val totalBalance: StateFlow<Money> = accounts.map { list -> Money(list.sumOf { it.balanceMinor }) }
        .stateIn(viewModelScope, SharingStarted.Eagerly, Money.ZERO)
    val totalSavings: StateFlow<Money> = savingsFunds.map { list -> Money(list.sumOf { it.balanceMinor }) }
        .stateIn(viewModelScope, SharingStarted.Eagerly, Money.ZERO)

    fun setDark(v: Boolean) = viewModelScope.launch { prefs.setDark(v) }
    fun setAmoled(v: Boolean) = viewModelScope.launch { prefs.setAmoled(v) }
    fun setHideAmounts(v: Boolean) = viewModelScope.launch { prefs.setHideAmounts(v) }
    fun setCurrency(v: String) = viewModelScope.launch { prefs.setCurrency(v) }
    fun setPin(pin: String) = viewModelScope.launch { prefs.setPin(pin) }
    fun clearPin() = viewModelScope.launch { prefs.clearPin() }
    suspend fun verifyPin(pin: String) = prefs.verifyPin(pin)
    fun setSetupDone(v: Boolean) = viewModelScope.launch { prefs.setSetupDone(v) }

    // Account ops
    fun addAccount(name: String, type: AccountType, initialMinor: Long, onDone: () -> Unit = {}) = viewModelScope.launch {
        a.accountRepo.add(name, type, initialMinor); onDone()
    }
    fun updateAccount(acc: AccountEntity) = viewModelScope.launch { a.accountRepo.update(acc) }
    fun deleteAccount(acc: AccountEntity) = viewModelScope.launch { a.accountRepo.delete(acc) }

    fun adjustAccount(id: Long, balance: Long) = viewModelScope.launch {
        val dao = a.database.accountDao()
        val current = dao.get(id) ?: return@launch
        dao.setBalance(id, balance)
    }

    // Transaction ops
    fun addTransaction(tx: TransactionEntity, onDone: () -> Unit = {}) = viewModelScope.launch {
        a.database.withTransaction { a.transactionRepo.add(tx) }; onDone()
    }
    fun updateTransaction(old: TransactionEntity, updated: TransactionEntity) = viewModelScope.launch {
        a.database.withTransaction { a.transactionRepo.update(old, updated) }
    }
    fun deleteTransaction(tx: TransactionEntity) = viewModelScope.launch { a.database.withTransaction { a.transactionRepo.delete(tx) } }

    // Category ops
    fun addCategory(name: String, iconKey: String = "category", type: TxType = TxType.EXPENSE) = viewModelScope.launch {
        a.categoryRepo.add(CategoryEntity(name = name, iconKey = iconKey, type = type))
    }
    fun deleteCategory(c: CategoryEntity) = viewModelScope.launch { a.categoryRepo.delete(c) }

    // Budget ops
    fun addBudget(name: String, amountMinor: Long, categoryId: Long?, period: BudgetPeriod, startMillis: Long) = viewModelScope.launch {
        a.budgetRepo.add(BudgetEntity(name = name, amountMinor = amountMinor, categoryId = categoryId, period = period, startMillis = startMillis))
    }
    fun deleteBudget(b: BudgetEntity) = viewModelScope.launch { a.budgetRepo.delete(b) }

    // Savings ops
    fun addFund(name: String, targetMinor: Long?, isEmergency: Boolean = false) = viewModelScope.launch {
        a.savingsRepo.addFund(name, targetMinor, isEmergency)
    }
    fun deleteFund(f: SavingsFundEntity) = viewModelScope.launch { a.savingsRepo.deleteFund(f) }
    fun depositToFund(fundId: Long, accountId: Long, amountMinor: Long, onDone: () -> Unit = {}) = viewModelScope.launch {
        a.savingsRepo.deposit(fundId, accountId, amountMinor); onDone()
    }
    fun withdrawFromFund(fundId: Long, accountId: Long, amountMinor: Long) = viewModelScope.launch {
        a.savingsRepo.withdraw(fundId, accountId, amountMinor)
    }

    // Goal ops
    fun addGoal(name: String, targetMinor: Long, targetDate: Long?, priority: Priority) = viewModelScope.launch {
        a.goalRepo.add(GoalEntity(name = name, targetMinor = targetMinor, targetDate = targetDate, priority = priority))
    }
    fun deleteGoal(g: GoalEntity) = viewModelScope.launch { a.goalRepo.delete(g) }
    fun contributeToGoal(goalId: Long, amountMinor: Long, accountId: Long, onDone: (Boolean) -> Unit) = viewModelScope.launch {
        val ok = a.database.withTransaction {
            val account = a.database.accountDao().get(accountId)
            if (amountMinor <= 0 || account == null || account.balanceMinor < amountMinor ||
                a.database.goalDao().get(goalId) == null) false
            else {
                a.database.accountDao().setBalance(accountId, account.balanceMinor - amountMinor)
                a.goalRepo.contribute(goalId, amountMinor)
                true
            }
        }
        onDone(ok)
    }
    fun purchaseItem(item: ToBuyItemEntity, accountId: Long, amount: Long, onDone: (Boolean) -> Unit) = viewModelScope.launch {
        val ok = a.database.withTransaction {
            val current = a.database.toBuyItemDao().get(item.id)
            val account = a.database.accountDao().get(accountId)
            if (current == null || current.purchased || amount <= 0 || account == null || account.balanceMinor < amount) false
            else {
                a.transactionRepo.add(TransactionEntity(type = TxType.EXPENSE, amountMinor = amount,
                    accountId = accountId, categoryId = current.categoryId, note = "Purchased: ${current.name}",
                    timestamp = System.currentTimeMillis(), isEssential = current.essential))
                a.database.toBuyItemDao().update(current.copy(purchased = true))
                true
            }
        }
        onDone(ok)
    }
    fun deleteToBuy(i: ToBuyItemEntity) = viewModelScope.launch { a.database.toBuyItemDao().delete(i) }
    fun markToBuyPurchased(i: ToBuyItemEntity, accountId: Long) = viewModelScope.launch {
        addTransaction(TransactionEntity(
            type = TxType.EXPENSE, amountMinor = i.estimatedPriceMinor, accountId = accountId,
            categoryId = i.categoryId, note = "Purchased: ${i.name}",
            timestamp = System.currentTimeMillis(), isEssential = i.essential
        ))
        a.database.toBuyItemDao().update(i.copy(purchased = true))
    }

    fun goalTotal(id: Long, onDone: (Long) -> Unit) = viewModelScope.launch {
        onDone(a.goalRepo.totalForGoal(id))
    }

    fun addRecurring(r: RecurringExpenseEntity) = viewModelScope.launch {
        a.database.recurringExpenseDao().insert(r)
    }
    fun deleteRecurring(r: RecurringExpenseEntity) = viewModelScope.launch {
        a.database.recurringExpenseDao().delete(r)
    }
    fun markRecurringPaid(r: RecurringExpenseEntity) = viewModelScope.launch {
        a.database.withTransaction {
            val dao = a.database.recurringExpenseDao()
            val current = dao.get(r.id) ?: return@withTransaction
            val account = current.accountId?.let { a.database.accountDao().get(it) } ?: return@withTransaction
            if (!current.isActive || current.amountMinor <= 0 || account.balanceMinor < current.amountMinor) return@withTransaction
            a.transactionRepo.add(TransactionEntity(type = TxType.EXPENSE, amountMinor = current.amountMinor,
                accountId = account.id, categoryId = current.categoryId, note = current.name,
                timestamp = System.currentTimeMillis(), isEssential = current.isEssential))
            val zone = ZoneId.systemDefault()
            val due = java.time.Instant.ofEpochMilli(current.nextDueMillis).atZone(zone)
            val next = when (current.frequency) {
                RecurrenceType.DAILY -> due.plusDays(1)
                RecurrenceType.WEEKLY -> due.plusWeeks(1)
                RecurrenceType.MONTHLY -> due.plusMonths(1)
                RecurrenceType.YEARLY -> due.plusYears(1)
                RecurrenceType.CUSTOM -> due.plusDays(current.intervalDays.coerceAtLeast(1).toLong())
            }
            dao.update(current.copy(nextDueMillis = next.toInstant().toEpochMilli()))
        }
    }
    fun addTodo(title: String, dueMillis: Long?, priority: Priority) = viewModelScope.launch {
        a.database.todoTaskDao().insert(TodoTaskEntity(title = title, dueMillis = dueMillis, priority = priority))
    }
    fun toggleTodo(t: TodoTaskEntity) = viewModelScope.launch {
        a.database.todoTaskDao().update(t.copy(completed = !t.completed))
    }
    fun deleteTodo(t: TodoTaskEntity) = viewModelScope.launch { a.database.todoTaskDao().delete(t) }
    fun addToBuy(name: String, price: Long, priority: Priority, essential: Boolean) = viewModelScope.launch {
        a.database.toBuyItemDao().insert(ToBuyItemEntity(name = name, estimatedPriceMinor = price,
            priority = priority, essential = essential))
    }

    // Travel
    fun addTravel(t: TravelPlanEntity) = viewModelScope.launch { a.database.travelPlanDao().insert(t) }
    fun deleteTravel(t: TravelPlanEntity) = viewModelScope.launch { a.database.travelPlanDao().delete(t) }

    // Analytics
    fun analytics(from: Long, to: Long): AnalyticsSnapshot = FinancialEngine.analytics(
        transactions.value, accounts.value, categories.value, from, to
    )
    fun forecast(): Forecast = FinancialEngine.forecast(transactions.value, recurring.value, accounts.value, savingsFunds.value)
    fun safeToSpend(days: Int = 30): SafeToSpend = FinancialEngine.safeToSpend(
        accounts.value, savingsFunds.value, recurring.value, budgets.value, transactions.value, days
    )
    fun recommendations(): List<Recommendation> = FinancialEngine.recommendations(
        transactions.value, categories.value, budgets.value, accounts.value, savingsFunds.value, recurring.value
    )

    // CSV Export
    suspend fun exportCsv(uri: android.net.Uri, ctx: android.content.Context): Int {
        val txs = transactions.value
        val catMap = categories.value.associateBy { it.id }
        val accMap = accounts.value.associateBy { it.id }
        val sb = StringBuilder("date,type,amount_major,category,account,note,essential\n")
        for (t in txs) {
            val d = java.time.Instant.ofEpochMilli(t.timestamp).atZone(ZoneId.systemDefault()).toLocalDate().toString()
            sb.append("${d},${t.type},${t.amountMinor / 100.0},${catMap[t.categoryId]?.name ?: ""},${accMap[t.accountId]?.name ?: ""},\"${t.note.replace("\"", "\"\"")}\",${t.isEssential}\n")
        }
        ctx.contentResolver.openOutputStream(uri)?.use { it.write(sb.toString().toByteArray()) }
        return txs.size
    }

    class Factory(private val app: Application) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : androidx.lifecycle.ViewModel> create(modelClass: Class<T>): T = AppViewModel(app) as T
    }
}