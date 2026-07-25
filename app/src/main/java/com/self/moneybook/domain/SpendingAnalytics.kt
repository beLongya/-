package com.self.moneybook.domain

import com.self.moneybook.data.CategoryEntity
import com.self.moneybook.data.TYPE_EXPENSE
import com.self.moneybook.data.TransactionEntity
import java.time.LocalDate
import java.time.YearMonth

data class DailySpend(
    val date: LocalDate,
    val totalCents: Long
)

data class ChildSpend(
    val name: String,
    val totalCents: Long
)

data class CategorySpend(
    val name: String,
    val totalCents: Long,
    val children: List<ChildSpend>
)

object SpendingAnalytics {
    fun dailyExpenses(
        month: YearMonth,
        transactions: List<TransactionEntity>
    ): List<DailySpend> {
        val totals = transactions
            .asSequence()
            .filter { it.type == TYPE_EXPENSE }
            .groupBy { it.dateEpochDay }
            .mapValues { (_, rows) -> rows.sumOf { it.amountCents } }

        return (1..month.lengthOfMonth()).map { day ->
            val date = month.atDay(day)
            DailySpend(date, totals[date.toEpochDay()] ?: 0)
        }
    }

    fun trend(
        daily: List<DailySpend>,
        endDate: LocalDate,
        days: Int
    ): List<DailySpend> {
        val byDate = daily.associateBy { it.date }
        return (days - 1 downTo 0).map { offset ->
            val date = endDate.minusDays(offset.toLong())
            byDate[date] ?: DailySpend(date, 0)
        }
    }

    fun categoryBreakdown(
        transactions: List<TransactionEntity>,
        categories: List<CategoryEntity>
    ): List<CategorySpend> {
        val categoryByName = categories.associateBy { it.type to it.name }
        return transactions
            .filter { it.type == TYPE_EXPENSE }
            .groupBy { row ->
                categoryByName[row.type to row.categoryName]?.parentName ?: row.categoryName
            }
            .map { (parent, rows) ->
                val children = rows
                    .groupBy { it.categoryName }
                    .map { (name, childRows) ->
                        ChildSpend(name, childRows.sumOf { it.amountCents })
                    }
                    .sortedByDescending { it.totalCents }
                CategorySpend(parent, rows.sumOf { it.amountCents }, children)
            }
            .sortedByDescending { it.totalCents }
    }
}
