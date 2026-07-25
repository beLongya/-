package com.self.moneybook.domain

import com.self.moneybook.data.CategoryEntity
import com.self.moneybook.data.TYPE_EXPENSE
import com.self.moneybook.data.TransactionEntity
import java.time.LocalDate
import java.time.YearMonth
import org.junit.Assert.assertEquals
import org.junit.Test

class SpendingAnalyticsTest {
    @Test
    fun dailyExpenses_sumsTransactionsAndFillsEmptyDays() {
        val month = YearMonth.of(2026, 7)
        val rows = listOf(
            expense(1_250, "午餐", LocalDate.of(2026, 7, 3)),
            expense(750, "饮品零食", LocalDate.of(2026, 7, 3)),
            expense(500, "公交地铁", LocalDate.of(2026, 7, 5))
        )

        val daily = SpendingAnalytics.dailyExpenses(month, rows)

        assertEquals(31, daily.size)
        assertEquals(2_000, daily[2].totalCents)
        assertEquals(0, daily[3].totalCents)
        assertEquals(500, daily[4].totalCents)
    }

    @Test
    fun categoryBreakdown_groupsChildrenUnderParent() {
        val categories = listOf(
            CategoryEntity(name = "餐饮", type = TYPE_EXPENSE, color = 1),
            CategoryEntity(name = "午餐", type = TYPE_EXPENSE, color = 1, parentName = "餐饮"),
            CategoryEntity(name = "饮品零食", type = TYPE_EXPENSE, color = 1, parentName = "餐饮")
        )
        val rows = listOf(
            expense(1_800, "午餐", LocalDate.of(2026, 7, 1)),
            expense(900, "饮品零食", LocalDate.of(2026, 7, 2))
        )

        val result = SpendingAnalytics.categoryBreakdown(rows, categories)

        assertEquals(1, result.size)
        assertEquals("餐饮", result.single().name)
        assertEquals(2_700, result.single().totalCents)
        assertEquals(listOf("午餐", "饮品零食"), result.single().children.map { it.name })
    }

    private fun expense(amount: Long, category: String, date: LocalDate) =
        TransactionEntity(
            type = TYPE_EXPENSE,
            amountCents = amount,
            categoryName = category,
            dateEpochDay = date.toEpochDay()
        )
}
