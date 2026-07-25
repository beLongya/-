package com.self.moneybook

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.self.moneybook.data.CategoryEntity
import com.self.moneybook.data.MoneyBookDao
import com.self.moneybook.data.MoneyBookDatabase
import com.self.moneybook.data.MonthlyPlanEntity
import com.self.moneybook.data.TYPE_EXPENSE
import com.self.moneybook.data.TYPE_INCOME
import com.self.moneybook.data.TransactionEntity
import com.self.moneybook.domain.BudgetCalculator
import com.self.moneybook.domain.CategorySpend
import com.self.moneybook.domain.DailySpend
import com.self.moneybook.domain.MonthSummary
import com.self.moneybook.domain.SpendingAnalytics
import java.time.LocalDate
import java.time.YearMonth
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

@OptIn(ExperimentalCoroutinesApi::class)
class MoneyBookViewModel(private val dao: MoneyBookDao) : ViewModel() {
    private val selectedMonth = MutableStateFlow(YearMonth.now())

    private val monthTransactions = selectedMonth.flatMapLatest { month ->
        dao.observeTransactionsForMonth(
            month.atDay(1).toEpochDay(),
            month.atEndOfMonth().toEpochDay()
        )
    }

    private val monthlyPlan = selectedMonth.flatMapLatest { month ->
        dao.observeMonthlyPlan(month.toString())
    }

    private val categories = dao.observeCategories()

    val uiState = combine(
        selectedMonth,
        monthTransactions,
        monthlyPlan,
        categories
    ) { month, transactions, plan, categoryRows ->
        val actualIncome = transactions
            .filter { it.type == TYPE_INCOME }
            .sumOf { it.amountCents }
        val expense = transactions
            .filter { it.type == TYPE_EXPENSE }
            .sumOf { it.amountCents }
        val referenceDate = if (month == YearMonth.now()) {
            LocalDate.now()
        } else {
            month.atDay(1)
        }
        val summary = BudgetCalculator.summarize(
            expectedIncomeCents = plan?.expectedIncomeCents ?: 0,
            actualIncomeCents = actualIncome,
            targetSavingsCents = plan?.targetSavingsCents ?: 0,
            expenseCents = expense,
            today = referenceDate
        )
        val daily = SpendingAnalytics.dailyExpenses(month, transactions)
        val elapsedDays = if (month == YearMonth.now()) {
            LocalDate.now().dayOfMonth
        } else {
            month.lengthOfMonth()
        }
        val highest = daily.maxByOrNull { it.totalCents }

        MoneyBookUiState(
            selectedMonth = month,
            transactions = transactions,
            plan = plan ?: MonthlyPlanEntity(month.toString()),
            categories = categoryRows,
            summary = summary,
            actualIncomeCents = actualIncome,
            spendingBudgetCents = (summary.incomeCents - summary.targetSavingsCents).coerceAtLeast(0),
            dailyBudgetCents = (
                (summary.incomeCents - summary.targetSavingsCents).coerceAtLeast(0) /
                    month.lengthOfMonth()
                ),
            dailySpending = daily,
            averageDailyExpenseCents = if (elapsedDays > 0) expense / elapsedDays else 0,
            highestSpendDay = highest,
            categorySpending = SpendingAnalytics.categoryBreakdown(transactions, categoryRows)
        )
    }.stateIn(
        viewModelScope,
        SharingStarted.WhileSubscribed(5_000),
        MoneyBookUiState()
    )

    init {
        viewModelScope.launch {
            if (dao.categoryCount() == 0 || dao.childCategoryCount() == 0) {
                dao.insertCategories(MoneyBookDatabase.defaultCategories())
            }
        }
    }

    fun savePlan(income: String, savings: String) = viewModelScope.launch {
        val month = uiState.value.selectedMonth.toString()
        dao.upsertMonthlyPlan(
            MonthlyPlanEntity(
                monthKey = month,
                expectedIncomeCents = parseMoneyToCents(income),
                targetSavingsCents = parseMoneyToCents(savings)
            )
        )
    }

    fun saveTransaction(
        id: Long?,
        type: String,
        amount: String,
        categoryName: String,
        dateText: String,
        note: String
    ) = viewModelScope.launch {
        val date = runCatching { LocalDate.parse(dateText) }.getOrDefault(LocalDate.now())
        val existing = id?.let { rowId ->
            uiState.value.transactions.firstOrNull { it.id == rowId }
        }
        val entity = TransactionEntity(
            id = id ?: 0,
            type = type,
            amountCents = parseMoneyToCents(amount),
            categoryName = categoryName,
            dateEpochDay = date.toEpochDay(),
            note = note.trim(),
            createdAtMillis = existing?.createdAtMillis ?: System.currentTimeMillis()
        )
        if (id == null) {
            dao.insertTransaction(entity)
        } else {
            dao.updateTransaction(entity)
        }
    }

    fun deleteTransaction(transaction: TransactionEntity) = viewModelScope.launch {
        dao.deleteTransaction(transaction)
    }

    fun addCategory(type: String, name: String, parentName: String?) = viewModelScope.launch {
        val cleanName = name.trim()
        if (cleanName.isEmpty()) return@launch
        val parent = parentName?.takeIf { it.isNotBlank() }
        val parentColor = uiState.value.categories
            .firstOrNull { it.type == type && it.name == parent }
            ?.color
        dao.insertCategory(
            CategoryEntity(
                name = cleanName,
                type = type,
                color = parentColor ?: if (type == TYPE_EXPENSE) 0xFFFF625B else 0xFF08A45B,
                parentName = parent
            )
        )
    }

    fun deleteCategory(category: CategoryEntity) = viewModelScope.launch {
        dao.deleteCategoryFamily(category.id, category.type, category.name)
    }

    fun previousMonth() {
        selectedMonth.value = selectedMonth.value.minusMonths(1)
    }

    fun nextMonth() {
        selectedMonth.value = selectedMonth.value.plusMonths(1)
    }

    companion object {
        fun factory(dao: MoneyBookDao): ViewModelProvider.Factory =
            object : ViewModelProvider.Factory {
                @Suppress("UNCHECKED_CAST")
                override fun <T : ViewModel> create(modelClass: Class<T>): T {
                    return MoneyBookViewModel(dao) as T
                }
            }
    }
}

data class MoneyBookUiState(
    val selectedMonth: YearMonth = YearMonth.now(),
    val transactions: List<TransactionEntity> = emptyList(),
    val plan: MonthlyPlanEntity = MonthlyPlanEntity(YearMonth.now().toString()),
    val categories: List<CategoryEntity> = emptyList(),
    val summary: MonthSummary = BudgetCalculator.summarize(0, 0, 0, 0),
    val actualIncomeCents: Long = 0,
    val spendingBudgetCents: Long = 0,
    val dailyBudgetCents: Long = 0,
    val dailySpending: List<DailySpend> = emptyList(),
    val averageDailyExpenseCents: Long = 0,
    val highestSpendDay: DailySpend? = null,
    val categorySpending: List<CategorySpend> = emptyList()
)
