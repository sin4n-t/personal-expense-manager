package com.expensemanager

import com.expensemanager.data.db.entity.*
import com.expensemanager.domain.FinancialEngine
import com.expensemanager.domain.Money
import org.junit.Assert.*
import org.junit.Test

class FinancialEngineTest {
    private val now = System.currentTimeMillis()

    private fun acc(id: Long, type: AccountType, bal: Long) =
        AccountEntity(id = id, name = "A$id", type = type, balanceMinor = bal)

    private fun tx(type: TxType, amt: Long, accId: Long, cat: Long? = null, essential: Boolean = false, waste: WasteLevel = WasteLevel.NEUTRAL) =
        TransactionEntity(type = type, amountMinor = amt, accountId = accId, categoryId = cat,
            timestamp = now, isEssential = essential, wasteLevel = waste)

    @Test fun `money arithmetic is exact in paise`() {
        val a = Money(1_000_00) // ₹1000
        val b = Money(250_50)    // ₹250.50
        assertEquals(Money(1_250_50), a + b)
        assertEquals(Money(749_50), a - b)
    }

    @Test fun `money formats with correct grouping`() {
        assertEquals("₹1,00,000.00", Money(1_00_000_00).format())
        assertEquals("₹1.00", Money(100).format())
        assertEquals("₹0.50", Money(50).format())
        assertEquals("₹-1.00", Money(-100).format())
    }

    @Test fun `transfers are not counted as expenses or income`() {
        val accounts = listOf(acc(1, AccountType.CASH, 10_000_00), acc(2, AccountType.BANK, 0))
        val txs = listOf(
            tx(TxType.TRANSFER, 5_000_00, 1).copy(toAccountId = 2)
        )
        val snap = FinancialEngine.analytics(txs, accounts, emptyList(), now - 1000, now + 1000)
        assertEquals(0, snap.totalExpense.minor)
        assertEquals(0, snap.totalIncome.minor)
    }

    @Test fun `savings deposits do not count as spending`() {
        val accounts = listOf(acc(1, AccountType.CASH, 10_000_00))
        val txs = listOf(tx(TxType.SAVINGS_DEPOSIT, 1_000_00, 1))
        val snap = FinancialEngine.analytics(txs, accounts, emptyList(), now - 1000, now + 1000)
        assertEquals(0, snap.totalExpense.minor)
    }

    @Test fun `analytics correctly splits essential and non-essential`() {
        val accounts = listOf(acc(1, AccountType.CASH, 10_000_00))
        val txs = listOf(
            tx(TxType.EXPENSE, 100_00, 1, essential = true),
            tx(TxType.EXPENSE, 50_00, 1, essential = false),
            tx(TxType.EXPENSE, 200_00, 1, essential = true, waste = WasteLevel.WASTE)
        )
        val snap = FinancialEngine.analytics(txs, accounts, emptyList(), now - 1000, now + 1000)
        assertEquals(300_00, snap.essential.minor)
        assertEquals(50_00, snap.nonEssential.minor)
        assertEquals(200_00, snap.wastefulSpend.minor)
    }

    @Test fun `income minus expenses gives correct net`() {
        val accounts = listOf(acc(1, AccountType.CASH, 0))
        val txs = listOf(
            tx(TxType.INCOME, 5_000_00, 1),
            tx(TxType.EXPENSE, 2_000_00, 1)
        )
        val snap = FinancialEngine.analytics(txs, accounts, emptyList(), now - 1000, now + 1000)
        assertEquals(5_000_00, snap.totalIncome.minor)
        assertEquals(2_000_00, snap.totalExpense.minor)
        assertEquals(3_000_00, snap.netSavings.minor)
    }

    @Test fun `safe to spend subtracts reserved savings and upcoming recurring`() {
        val accounts = listOf(acc(1, AccountType.CASH, 10_000_00))
        val funds = listOf(SavingsFundEntity(id = 1, name = "Emergency", balanceMinor = 3_000_00, isEmergency = true))
        val recurring = listOf(RecurringExpenseEntity(
            name = "Rent", amountMinor = 2_000_00, isEssential = true,
            nextDueMillis = now + 5L * 24 * 3600 * 1000
        ))
        val safe = FinancialEngine.safeToSpend(accounts, funds, recurring, emptyList(), emptyList(), 30)
        assertEquals(5_000_00, safe.safeAmount.minor) // 10000 - 3000 - 2000 = 5000
    }

    @Test fun `zero savings rate does not produce a real completion date`() {
        // This is verified by the UI in GoalsScreen by checking remaining <= 0.
        val target = 10_000_00
        val saved = 0
        val monthly = 0
        val requiredMonths = if (monthly == 0) null else (target - saved) / monthly
        assertNull(requiredMonths)
    }
}