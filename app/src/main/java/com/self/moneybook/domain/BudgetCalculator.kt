package com.self.moneybook.domain

import java.time.LocalDate
import java.time.YearMonth
import kotlin.math.max

data class MonthSummary(
    val incomeCents: Long,
    val expenseCents: Long,
    val targetSavingsCents: Long,
    val spendableLeftCents: Long,
    val remainingDays: Int,
    val dailySpendableCents: Long,
    val isOverBudget: Boolean
)

object BudgetCalculator {
    fun summarize(
        expectedIncomeCents: Long,
        actualIncomeCents: Long,
        targetSavingsCents: Long,
        expenseCents: Long,
        today: LocalDate = LocalDate.now()
    ): MonthSummary {
        val month = YearMonth.from(today)
        val remainingDays = max(1, month.lengthOfMonth() - today.dayOfMonth + 1)
        val incomeForBudget = if (expectedIncomeCents > 0) expectedIncomeCents else actualIncomeCents
        val spendableLeft = incomeForBudget - targetSavingsCents - expenseCents
        return MonthSummary(
            incomeCents = incomeForBudget,
            expenseCents = expenseCents,
            targetSavingsCents = targetSavingsCents,
            spendableLeftCents = spendableLeft,
            remainingDays = remainingDays,
            dailySpendableCents = spendableLeft / remainingDays,
            isOverBudget = spendableLeft < 0
        )
    }
}
