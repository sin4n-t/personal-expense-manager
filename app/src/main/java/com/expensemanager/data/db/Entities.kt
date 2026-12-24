package com.expensemanager.data.db.entity

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

enum class AccountType { CASH, BANK, WALLET }
enum class TxType { EXPENSE, INCOME, TRANSFER, SAVINGS_DEPOSIT, SAVINGS_WITHDRAWAL, ADJUSTMENT }
enum class WasteLevel { WORTH_IT, NEUTRAL, NOT_WORTH_IT, WASTE, IMPULSE }
enum class Priority { CRITICAL, HIGH, MEDIUM, LOW }
enum class BudgetPeriod { DAILY, WEEKLY, MONTHLY, CUSTOM }
enum class RecurrenceType { DAILY, WEEKLY, MONTHLY, YEARLY, CUSTOM }
enum class GoalStatus { ACTIVE, ACHIEVED, PAUSED }

@Entity(tableName = "accounts")
data class AccountEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val name: String,
    val type: AccountType,
    val balanceMinor: Long = 0L,
    val colorHex: Int = 0xFF171717.toInt(),
    val archived: Boolean = false
)

@Entity(tableName = "categories", indices = [Index("parentId")])
data class CategoryEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val name: String,
    val type: TxType = TxType.EXPENSE,
    val parentId: Long? = null,
    val iconKey: String = "category",
    val colorHex: Int = 0xFF666666.toInt(),
    val isFavorite: Boolean = false,
    val sortOrder: Int = 0
)

@Entity(tableName = "transactions",
    indices = [Index("accountId"), Index("categoryId"), Index("timestamp")])
data class TransactionEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val type: TxType,
    val amountMinor: Long,
    val accountId: Long? = null,
    val toAccountId: Long? = null,
    val savingsFundId: Long? = null,
    val categoryId: Long? = null,
    val note: String = "",
    val timestamp: Long,
    val isEssential: Boolean = false,
    val wasteLevel: WasteLevel = WasteLevel.NEUTRAL,
    val tags: String = "",
    val transferGroupId: String? = null
)

@Entity(tableName = "budgets")
data class BudgetEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val name: String,
    val categoryId: Long? = null,
    val period: BudgetPeriod,
    val amountMinor: Long,
    val startMillis: Long,
    val carryForward: Boolean = false,
    val threshold50: Boolean = true,
    val threshold75: Boolean = true,
    val threshold90: Boolean = true,
    val threshold100: Boolean = true,
    val active: Boolean = true
)

@Entity(tableName = "savings_funds")
data class SavingsFundEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val name: String,
    val balanceMinor: Long = 0L,
    val targetMinor: Long? = null,
    val colorHex: Int = 0xFF171717.toInt(),
    val isEmergency: Boolean = false
)

@Entity(tableName = "savings_txns", indices = [Index("fundId")])
data class SavingsTxnEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val fundId: Long,
    val amountMinor: Long,
    val isDeposit: Boolean,
    val timestamp: Long,
    val note: String = ""
)

@Entity(tableName = "goals")
data class GoalEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val name: String,
    val targetMinor: Long,
    val targetDate: Long? = null,
    val priority: Priority = Priority.MEDIUM,
    val description: String = "",
    val status: GoalStatus = GoalStatus.ACTIVE,
    val sortOrder: Int = 0,
    val savingsFundId: Long? = null
)

@Entity(tableName = "goal_contributions", indices = [Index("goalId")])
data class GoalContributionEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val goalId: Long,
    val amountMinor: Long,
    val timestamp: Long,
    val note: String = ""
)

@Entity(tableName = "recurring_expenses")
data class RecurringExpenseEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val name: String,
    val amountMinor: Long,
    val categoryId: Long? = null,
    val frequency: RecurrenceType = RecurrenceType.MONTHLY,
    val intervalDays: Int = 0,
    val nextDueMillis: Long,
    val accountId: Long? = null,
    val isEssential: Boolean = true,
    val isActive: Boolean = true,
    val reminderEnabled: Boolean = true
)

@Entity(tableName = "todo_tasks")
data class TodoTaskEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val title: String,
    val notes: String = "",
    val dueMillis: Long? = null,
    val priority: Priority = Priority.MEDIUM,
    val completed: Boolean = false,
    val recurring: Boolean = false,
    val recurrence: RecurrenceType? = null
)

@Entity(tableName = "to_buy_items")
data class ToBuyItemEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val name: String,
    val estimatedPriceMinor: Long,
    val categoryId: Long? = null,
    val priority: Priority = Priority.MEDIUM,
    val desiredDate: Long? = null,
    val essential: Boolean = false,
    val notes: String = "",
    val goalId: Long? = null,
    val purchased: Boolean = false
)

@Entity(tableName = "travel_plans")
data class TravelPlanEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val origin: String,
    val destination: String,
    val travelMillis: Long,
    val method: String,
    val roundTrip: Boolean = false,
    val estimatedFareMinor: Long,
    val returnFareMinor: Long = 0L,
    val foodMinor: Long = 0L,
    val additionalMinor: Long = 0L,
    val travelers: Int = 1,
    val actualCostMinor: Long? = null,
    val notes: String = "",
    val completed: Boolean = false
)

@Entity(tableName = "income_sources")
data class IncomeSourceEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val name: String,
    val expectedAmountMinor: Long,
    val expectedDate: Long? = null,
    val accountId: Long? = null,
    val recurring: Boolean = false,
    val recurrence: RecurrenceType = RecurrenceType.MONTHLY,
    val received: Boolean = false
)

@Entity(tableName = "adjustments", indices = [Index("accountId")])
data class AdjustmentEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val accountId: Long,
    val deltaMinor: Long,
    val reason: String,
    val timestamp: Long
)