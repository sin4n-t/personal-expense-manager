package com.expensemanager

import android.app.Application
import com.expensemanager.data.db.AppDatabase
import com.expensemanager.data.prefs.Prefs
import com.expensemanager.data.repo.*
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch

class ExpenseApp : Application() {
    val appScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
    val database by lazy { AppDatabase.create(this) }
    val prefs by lazy { Prefs(this) }
    val accountRepo by lazy { AccountRepository(database.accountDao(), database.transactionDao()) }
    val transactionRepo by lazy { TransactionRepository(database.transactionDao(), database.accountDao()) }
    val categoryRepo by lazy { CategoryRepository(database.categoryDao()) }
    val budgetRepo by lazy { BudgetRepository(database.budgetDao()) }
    val savingsRepo by lazy { SavingsRepository(database.savingsFundDao(), database.savingsTxnDao(), database.accountDao(), database.transactionDao()) }
    val goalRepo by lazy { GoalRepository(database.goalDao(), database.goalContributionDao()) }

    override fun onCreate() {
        super.onCreate()
        appScope.launch {
            if (categoryRepo.count() == 0) categoryRepo.seedDefaults()
        }
    }
}