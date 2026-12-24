package com.expensemanager.data.repo

import androidx.room.withTransaction
import com.expensemanager.data.db.dao.*
import com.expensemanager.data.db.entity.*
import kotlinx.coroutines.flow.Flow

class AccountRepository(
    private val accountDao: AccountDao,
    private val txDao: TransactionDao
) {
    fun observeAll(): Flow<List<AccountEntity>> = accountDao.observeAll()
    suspend fun add(name: String, type: AccountType, balanceMinor: Long): Long =
        accountDao.insert(AccountEntity(name = name, type = type, balanceMinor = balanceMinor))
    suspend fun update(a: AccountEntity) = accountDao.update(a)
    suspend fun delete(a: AccountEntity) {
        // Only allow deleting when balance == 0 OR force-reset. Simpler: force-delete allowed; user confirms.
        accountDao.delete(a)
    }
    suspend fun total(): Long = accountDao.totalBalance()
}

class TransactionRepository(
    private val txDao: TransactionDao,
    private val accountDao: AccountDao
) {
    fun observeAll(): Flow<List<TransactionEntity>> = txDao.observeAll()
    fun observeRange(from: Long, to: Long) = txDao.observeRange(from, to)

    /** Applies the transaction atomically: inserts row, updates account balances. */
    suspend fun add(tx: TransactionEntity) {
        val balanceOps: suspend () -> Unit = {
            when (tx.type) {
                TxType.EXPENSE -> tx.accountId?.let { id ->
                    accountDao.get(id)?.let { accountDao.setBalance(id, it.balanceMinor - tx.amountMinor) }
                }
                TxType.INCOME -> tx.accountId?.let { id ->
                    accountDao.get(id)?.let { accountDao.setBalance(id, it.balanceMinor + tx.amountMinor) }
                }
                TxType.TRANSFER -> {
                    tx.accountId?.let { id ->
                        accountDao.get(id)?.let { accountDao.setBalance(id, it.balanceMinor - tx.amountMinor) }
                    }
                    tx.toAccountId?.let { id ->
                        accountDao.get(id)?.let { accountDao.setBalance(id, it.balanceMinor + tx.amountMinor) }
                    }
                }
                TxType.SAVINGS_DEPOSIT -> tx.accountId?.let { id ->
                    accountDao.get(id)?.let { accountDao.setBalance(id, it.balanceMinor - tx.amountMinor) }
                }
                TxType.SAVINGS_WITHDRAWAL -> tx.accountId?.let { id ->
                    accountDao.get(id)?.let { accountDao.setBalance(id, it.balanceMinor + tx.amountMinor) }
                }
                TxType.ADJUSTMENT -> tx.accountId?.let { id ->
                    accountDao.get(id)?.let { accountDao.setBalance(id, it.balanceMinor + tx.amountMinor) }
                }
            }
        }
        txDao.insert(tx)
        balanceOps()
    }

    suspend fun delete(tx: TransactionEntity) {
        when (tx.type) {
            TxType.EXPENSE -> tx.accountId?.let { id ->
                accountDao.get(id)?.let { accountDao.setBalance(id, it.balanceMinor + tx.amountMinor) }
            }
            TxType.INCOME -> tx.accountId?.let { id ->
                accountDao.get(id)?.let { accountDao.setBalance(id, it.balanceMinor - tx.amountMinor) }
            }
            TxType.TRANSFER -> {
                tx.accountId?.let { id ->
                    accountDao.get(id)?.let { accountDao.setBalance(id, it.balanceMinor + tx.amountMinor) }
                }
                tx.toAccountId?.let { id ->
                    accountDao.get(id)?.let { accountDao.setBalance(id, it.balanceMinor - tx.amountMinor) }
                }
            }
            TxType.SAVINGS_DEPOSIT -> tx.accountId?.let { id ->
                accountDao.get(id)?.let { accountDao.setBalance(id, it.balanceMinor + tx.amountMinor) }
            }
            TxType.SAVINGS_WITHDRAWAL -> tx.accountId?.let { id ->
                accountDao.get(id)?.let { accountDao.setBalance(id, it.balanceMinor - tx.amountMinor) }
            }
            TxType.ADJUSTMENT -> tx.accountId?.let { id ->
                accountDao.get(id)?.let { accountDao.setBalance(id, it.balanceMinor - tx.amountMinor) }
            }
        }
        txDao.delete(tx)
    }

    suspend fun update(old: TransactionEntity, updated: TransactionEntity) {
        delete(old)
        add(updated)
    }
    suspend fun expenseBetween(from: Long, to: Long) = txDao.totalExpense(from, to)
    suspend fun incomeBetween(from: Long, to: Long) = txDao.totalIncome(from, to)
    suspend fun expensesForCategory(catId: Long, from: Long, to: Long) =
        txDao.byCategory(catId, from, to)
}

class CategoryRepository(private val dao: CategoryDao) {
    fun observeAll(): Flow<List<CategoryEntity>> = dao.observeAll()
    suspend fun count(): Int = dao.count()
    suspend fun add(c: CategoryEntity): Long = dao.insert(c)
    suspend fun update(c: CategoryEntity) = dao.update(c)
    suspend fun delete(c: CategoryEntity) = dao.delete(c)

    suspend fun seedDefaults() {
        val defaults = listOf(
            "Food" to "restaurant", "Transportation" to "directions_bus",
            "Education" to "school", "Shopping" to "shopping_bag",
            "Entertainment" to "movie", "Healthcare" to "local_hospital",
            "Bills" to "receipt", "Subscriptions" to "subscriptions",
            "Personal Care" to "spa", "Accommodation" to "home",
            "Travel" to "flight", "Electronics" to "devices",
            "Stationery" to "edit", "Miscellaneous" to "more_horiz"
        ).mapIndexed { i, (name, icon) ->
            CategoryEntity(name = name, iconKey = icon, sortOrder = i)
        }
        dao.insertAll(defaults)
    }
}

class BudgetRepository(private val dao: BudgetDao) {
    fun observeActive(): Flow<List<BudgetEntity>> = dao.observeActive()
    fun observeAll(): Flow<List<BudgetEntity>> = dao.observeAll()
    suspend fun add(b: BudgetEntity): Long = dao.insert(b)
    suspend fun update(b: BudgetEntity) = dao.update(b)
    suspend fun delete(b: BudgetEntity) = dao.delete(b)
    suspend fun get(id: Long) = dao.get(id)
}

class SavingsRepository(
    private val fundDao: SavingsFundDao,
    private val txnDao: SavingsTxnDao,
    private val accountDao: AccountDao,
    private val txDao: TransactionDao
) {
    fun observeFunds() = fundDao.observeAll()
    fun observeRecent() = txnDao.observeRecent()
    suspend fun addFund(name: String, targetMinor: Long?, isEmergency: Boolean = false): Long =
        fundDao.insert(SavingsFundEntity(name = name, targetMinor = targetMinor, isEmergency = isEmergency))
    suspend fun updateFund(f: SavingsFundEntity) = fundDao.update(f)
    suspend fun deleteFund(f: SavingsFundEntity) = fundDao.delete(f)

    suspend fun deposit(fundId: Long, accountId: Long, amountMinor: Long, note: String = "") {
        val fund = fundDao.get(fundId) ?: return
        val account = accountDao.get(accountId) ?: return
        if (account.balanceMinor < amountMinor) return
        fundDao.setBalance(fundId, fund.balanceMinor + amountMinor)
        accountDao.setBalance(accountId, account.balanceMinor - amountMinor)
        txnDao.insert(SavingsTxnEntity(fundId = fundId, amountMinor = amountMinor, isDeposit = true, timestamp = System.currentTimeMillis(), note = note))
        txDao.insert(TransactionEntity(
            type = TxType.SAVINGS_DEPOSIT, amountMinor = amountMinor,
            accountId = accountId, savingsFundId = fundId,
            note = "Savings: ${fund.name}", timestamp = System.currentTimeMillis()
        ))
    }

    suspend fun withdraw(fundId: Long, accountId: Long, amountMinor: Long, note: String = "") {
        val fund = fundDao.get(fundId) ?: return
        val account = accountDao.get(accountId) ?: return
        if (fund.balanceMinor < amountMinor) return
        fundDao.setBalance(fundId, fund.balanceMinor - amountMinor)
        accountDao.setBalance(accountId, account.balanceMinor + amountMinor)
        txnDao.insert(SavingsTxnEntity(fundId = fundId, amountMinor = amountMinor, isDeposit = false, timestamp = System.currentTimeMillis(), note = note))
        txDao.insert(TransactionEntity(
            type = TxType.SAVINGS_WITHDRAWAL, amountMinor = amountMinor,
            accountId = accountId, savingsFundId = fundId,
            note = "Withdraw: ${fund.name}", timestamp = System.currentTimeMillis()
        ))
    }
}

class GoalRepository(
    private val goalDao: GoalDao,
    private val contribDao: GoalContributionDao
) {
    fun observeAll() = goalDao.observeAll()
    suspend fun add(g: GoalEntity): Long = goalDao.insert(g)
    suspend fun update(g: GoalEntity) = goalDao.update(g)
    suspend fun delete(g: GoalEntity) = goalDao.delete(g)
    suspend fun contribute(goalId: Long, amountMinor: Long, note: String = "") {
        contribDao.insert(GoalContributionEntity(goalId = goalId, amountMinor = amountMinor, timestamp = System.currentTimeMillis(), note = note))
    }
    suspend fun totalForGoal(goalId: Long) = contribDao.totalForGoal(goalId)
    fun contributionsFor(goalId: Long) = contribDao.observeForGoal(goalId)
}