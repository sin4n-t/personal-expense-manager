package com.expensemanager.data.db.dao

import androidx.room.*
import com.expensemanager.data.db.entity.*
import kotlinx.coroutines.flow.Flow

@Dao interface AccountDao {
    @Query("SELECT * FROM accounts WHERE archived = 0 ORDER BY id") fun observeAll(): Flow<List<AccountEntity>>
    @Query("SELECT * FROM accounts WHERE id = :id") suspend fun get(id: Long): AccountEntity?
    @Insert suspend fun insert(a: AccountEntity): Long
    @Update suspend fun update(a: AccountEntity)
    @Delete suspend fun delete(a: AccountEntity)
    @Query("UPDATE accounts SET balanceMinor = :balance WHERE id = :id")
    suspend fun setBalance(id: Long, balance: Long)
    @Query("UPDATE accounts SET archived = :archived WHERE id = :id")
    suspend fun setArchived(id: Long, archived: Boolean)
    @Query("SELECT COALESCE(SUM(balanceMinor),0) FROM accounts WHERE archived = 0")
    suspend fun totalBalance(): Long
}

@Dao interface TransactionDao {
    @Query("SELECT * FROM transactions ORDER BY timestamp DESC") fun observeAll(): Flow<List<TransactionEntity>>
    @Query("SELECT * FROM transactions WHERE timestamp BETWEEN :from AND :to ORDER BY timestamp DESC")
    fun observeRange(from: Long, to: Long): Flow<List<TransactionEntity>>
    @Query("SELECT * FROM transactions WHERE id = :id") suspend fun get(id: Long): TransactionEntity?
    @Insert suspend fun insert(t: TransactionEntity): Long
    @Update suspend fun update(t: TransactionEntity)
    @Delete suspend fun delete(t: TransactionEntity)
    @Query("SELECT * FROM transactions WHERE categoryId = :catId AND timestamp BETWEEN :from AND :to")
    suspend fun byCategory(catId: Long, from: Long, to: Long): List<TransactionEntity>
    @Query("SELECT COALESCE(SUM(amountMinor),0) FROM transactions WHERE type = 'EXPENSE' AND timestamp BETWEEN :from AND :to")
    suspend fun totalExpense(from: Long, to: Long): Long
    @Query("SELECT COALESCE(SUM(amountMinor),0) FROM transactions WHERE type = 'INCOME' AND timestamp BETWEEN :from AND :to")
    suspend fun totalIncome(from: Long, to: Long): Long
    @Query("SELECT * FROM transactions WHERE type = 'EXPENSE' AND accountId = :accId AND timestamp BETWEEN :from AND :to")
    suspend fun expensesForAccount(accId: Long, from: Long, to: Long): List<TransactionEntity>
}

@Dao interface CategoryDao {
    @Query("SELECT * FROM categories ORDER BY sortOrder, name") fun observeAll(): Flow<List<CategoryEntity>>
    @Query("SELECT COUNT(*) FROM categories") suspend fun count(): Int
    @Query("SELECT * FROM categories WHERE id = :id") suspend fun get(id: Long): CategoryEntity?
    @Insert suspend fun insert(c: CategoryEntity): Long
    @Update suspend fun update(c: CategoryEntity)
    @Delete suspend fun delete(c: CategoryEntity)
    @Insert suspend fun insertAll(c: List<CategoryEntity>)
}

@Dao interface BudgetDao {
    @Query("SELECT * FROM budgets WHERE active = 1 ORDER BY startMillis DESC") fun observeActive(): Flow<List<BudgetEntity>>
    @Query("SELECT * FROM budgets ORDER BY startMillis DESC") fun observeAll(): Flow<List<BudgetEntity>>
    @Insert suspend fun insert(b: BudgetEntity): Long
    @Update suspend fun update(b: BudgetEntity)
    @Delete suspend fun delete(b: BudgetEntity)
    @Query("SELECT * FROM budgets WHERE id = :id") suspend fun get(id: Long): BudgetEntity?
}

@Dao interface SavingsFundDao {
    @Query("SELECT * FROM savings_funds ORDER BY id") fun observeAll(): Flow<List<SavingsFundEntity>>
    @Query("SELECT * FROM savings_funds WHERE id = :id") suspend fun get(id: Long): SavingsFundEntity?
    @Insert suspend fun insert(f: SavingsFundEntity): Long
    @Update suspend fun update(f: SavingsFundEntity)
    @Delete suspend fun delete(f: SavingsFundEntity)
    @Query("UPDATE savings_funds SET balanceMinor = :bal WHERE id = :id")
    suspend fun setBalance(id: Long, bal: Long)
    @Query("SELECT COALESCE(SUM(balanceMinor),0) FROM savings_funds")
    suspend fun total(): Long
}

@Dao interface SavingsTxnDao {
    @Query("SELECT * FROM savings_txns WHERE fundId = :fundId ORDER BY timestamp DESC")
    fun observeForFund(fundId: Long): Flow<List<SavingsTxnEntity>>
    @Query("SELECT * FROM savings_txns ORDER BY timestamp DESC LIMIT 200")
    fun observeRecent(): Flow<List<SavingsTxnEntity>>
    @Insert suspend fun insert(t: SavingsTxnEntity): Long
}

@Dao interface GoalDao {
    @Query("SELECT * FROM goals ORDER BY sortOrder, CASE priority WHEN 'CRITICAL' THEN 0 WHEN 'HIGH' THEN 1 WHEN 'MEDIUM' THEN 2 ELSE 3 END")
    fun observeAll(): Flow<List<GoalEntity>>
    @Query("SELECT * FROM goals WHERE id = :id") suspend fun get(id: Long): GoalEntity?
    @Insert suspend fun insert(g: GoalEntity): Long
    @Update suspend fun update(g: GoalEntity)
    @Delete suspend fun delete(g: GoalEntity)
    @Query("UPDATE goals SET sortOrder = :order WHERE id = :id")
    suspend fun setOrder(id: Long, order: Int)
}

@Dao interface GoalContributionDao {
    @Query("SELECT * FROM goal_contributions WHERE goalId = :goalId ORDER BY timestamp DESC")
    fun observeForGoal(goalId: Long): Flow<List<GoalContributionEntity>>
    @Query("SELECT COALESCE(SUM(amountMinor),0) FROM goal_contributions WHERE goalId = :goalId")
    suspend fun totalForGoal(goalId: Long): Long
    @Insert suspend fun insert(c: GoalContributionEntity): Long
}

@Dao interface RecurringExpenseDao {
    @Query("SELECT * FROM recurring_expenses ORDER BY nextDueMillis") fun observeAll(): Flow<List<RecurringExpenseEntity>>
    @Query("SELECT * FROM recurring_expenses WHERE id = :id") suspend fun get(id: Long): RecurringExpenseEntity?
    @Insert suspend fun insert(r: RecurringExpenseEntity): Long
    @Update suspend fun update(r: RecurringExpenseEntity)
    @Delete suspend fun delete(r: RecurringExpenseEntity)
    @Query("SELECT * FROM recurring_expenses WHERE isActive = 1 AND nextDueMillis <= :now")
    suspend fun due(now: Long): List<RecurringExpenseEntity>
}

@Dao interface TodoTaskDao {
    @Query("SELECT * FROM todo_tasks ORDER BY completed ASC, priority ASC, dueMillis ASC")
    fun observeAll(): Flow<List<TodoTaskEntity>>
    @Insert suspend fun insert(t: TodoTaskEntity): Long
    @Update suspend fun update(t: TodoTaskEntity)
    @Delete suspend fun delete(t: TodoTaskEntity)
}

@Dao interface ToBuyItemDao {
    @Query("SELECT * FROM to_buy_items WHERE id = :id") suspend fun get(id: Long): ToBuyItemEntity?
    @Query("SELECT * FROM to_buy_items ORDER BY purchased ASC, priority ASC, desiredDate ASC")
    fun observeAll(): Flow<List<ToBuyItemEntity>>
    @Insert suspend fun insert(i: ToBuyItemEntity): Long
    @Update suspend fun update(i: ToBuyItemEntity)
    @Delete suspend fun delete(i: ToBuyItemEntity)
}

@Dao interface TravelPlanDao {
    @Query("SELECT * FROM travel_plans ORDER BY travelMillis DESC") fun observeAll(): Flow<List<TravelPlanEntity>>
    @Insert suspend fun insert(t: TravelPlanEntity): Long
    @Update suspend fun update(t: TravelPlanEntity)
    @Delete suspend fun delete(t: TravelPlanEntity)
}

@Dao interface IncomeSourceDao {
    @Query("SELECT * FROM income_sources ORDER BY expectedDate") fun observeAll(): Flow<List<IncomeSourceEntity>>
    @Insert suspend fun insert(i: IncomeSourceEntity): Long
    @Update suspend fun update(i: IncomeSourceEntity)
    @Delete suspend fun delete(i: IncomeSourceEntity)
}

@Dao interface AdjustmentDao {
    @Query("SELECT * FROM adjustments WHERE accountId = :accountId ORDER BY timestamp DESC")
    fun observeForAccount(accountId: Long): Flow<List<AdjustmentEntity>>
    @Insert suspend fun insert(a: AdjustmentEntity): Long
}