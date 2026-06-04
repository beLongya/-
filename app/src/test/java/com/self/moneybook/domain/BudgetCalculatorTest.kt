package com.self.moneybook.domain

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.LocalDate

class BudgetCalculatorTest {
    @Test
    fun calculatesSpendableLeftAndDailyAmount() {
        val summary = BudgetCalculator.summarize(
            expectedIncomeCents = 500_000,
            actualIncomeCents = 0,
            targetSavingsCents = 100_000,
            expenseCents = 120_000,
            today = LocalDate.of(2026, 6, 4)
        )

        assertEquals(280_000, summary.spendableLeftCents)
        assertEquals(27, summary.remainingDays)
        assertEquals(10_370, summary.dailySpendableCents)
    }

    @Test
    fun marksOverBudgetWhenExpensesPassLimit() {
        val summary = BudgetCalculator.summarize(
            expectedIncomeCents = 100_000,
            actualIncomeCents = 0,
            targetSavingsCents = 30_000,
            expenseCents = 80_000,
            today = LocalDate.of(2026, 6, 30)
        )

        assertTrue(summary.isOverBudget)
        assertEquals(-10_000, summary.dailySpendableCents)
    }
}
