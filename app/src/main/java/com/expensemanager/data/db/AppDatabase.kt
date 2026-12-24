package com.expensemanager.data.db

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import com.expensemanager.data.db.dao.*
import com.expensemanager.data.db.entity.*

@Database(
    entities = [
        AccountEntity::class, CategoryEntity::class, TransactionEntity::class,
        BudgetEntity::class, SavingsFundEntity::class, SavingsTxnEntity::class,
        GoalEntity::class, GoalContributionEntity::class, RecurringExpenseEntity::class,
        TodoTaskEntity::class, ToBuyItemEntity::class, TravelPlanEntity::class,
        IncomeSourceEntity::class, AdjustmentEntity::class
    ],
    version = 1, exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun accountDao(): AccountDao
    abstract fun transactionDao(): TransactionDao
    abstract fun categoryDao(): CategoryDao
    abstract fun budgetDao(): BudgetDao
    abstract fun savingsFundDao(): SavingsFundDao
    abstract fun savingsTxnDao(): SavingsTxnDao
    abstract fun goalDao(): GoalDao
    abstract fun goalContributionDao(): GoalContributionDao
    abstract fun recurringExpenseDao(): RecurringExpenseDao
    abstract fun todoTaskDao(): TodoTaskDao
    abstract fun toBuyItemDao(): ToBuyItemDao
    abstract fun travelPlanDao(): TravelPlanDao
    abstract fun incomeSourceDao(): IncomeSourceDao
    abstract fun adjustmentDao(): AdjustmentDao

    companion object {
        fun create(ctx: Context): AppDatabase =
            Room.databaseBuilder(ctx, AppDatabase::class.java, "expense_manager.db")
                .fallbackToDestructiveMigrationOnDowngrade()
                .build()
    }
}