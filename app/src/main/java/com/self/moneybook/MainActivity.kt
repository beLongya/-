package com.self.moneybook

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.BarChart
import androidx.compose.material.icons.filled.ChevronLeft
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.List
import androidx.compose.material.icons.filled.Save
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.compose.viewModel
import com.self.moneybook.data.CategoryEntity
import com.self.moneybook.data.MoneyBookDao
import com.self.moneybook.data.MoneyBookDatabase
import com.self.moneybook.data.MonthlyPlanEntity
import com.self.moneybook.data.TYPE_EXPENSE
import com.self.moneybook.data.TYPE_INCOME
import com.self.moneybook.data.TransactionEntity
import com.self.moneybook.domain.BudgetCalculator
import com.self.moneybook.domain.MonthSummary
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import kotlinx.coroutines.ExperimentalCoroutinesApi
import java.math.BigDecimal
import java.math.RoundingMode
import java.time.LocalDate
import java.time.YearMonth

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            MoneyBookTheme {
                val app = application as MoneyBookApp
                val vm: MoneyBookViewModel = viewModel(factory = MoneyBookViewModel.factory(app.database.dao()))
                MoneyBookAppScreen(vm)
            }
        }
    }
}

@OptIn(ExperimentalCoroutinesApi::class)
class MoneyBookViewModel(private val dao: MoneyBookDao) : ViewModel() {
    private val selectedMonth = MutableStateFlow(YearMonth.now())
    private val monthRange = selectedMonth.flatMapLatest { month ->
        dao.observeTransactionsForMonth(
            month.atDay(1).toEpochDay(),
            month.atEndOfMonth().toEpochDay()
        )
    }
    private val monthlyPlan = selectedMonth.flatMapLatest { month ->
        dao.observeMonthlyPlan(month.toString())
    }
    val categories = dao.observeCategories()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())
    val allTransactions = dao.observeAllTransactions()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())
    val uiState = combine(selectedMonth, monthRange, monthlyPlan, categories) { month, transactions, plan, categories ->
        val income = transactions.filter { it.type == TYPE_INCOME }.sumOf { it.amountCents }
        val expense = transactions.filter { it.type == TYPE_EXPENSE }.sumOf { it.amountCents }
        val categoryTotals = transactions
            .filter { it.type == TYPE_EXPENSE }
            .groupBy { it.categoryName }
            .mapValues { entry -> entry.value.sumOf { it.amountCents } }
            .toList()
            .sortedByDescending { it.second }
        MoneyBookUiState(
            selectedMonth = month,
            transactions = transactions,
            plan = plan ?: MonthlyPlanEntity(month.toString()),
            categories = categories,
            summary = BudgetCalculator.summarize(
                expectedIncomeCents = plan?.expectedIncomeCents ?: 0,
                actualIncomeCents = income,
                targetSavingsCents = plan?.targetSavingsCents ?: 0,
                expenseCents = expense,
                today = LocalDate.now()
            ),
            categoryTotals = categoryTotals
        )
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), MoneyBookUiState())

    init {
        viewModelScope.launch {
            if (dao.categoryCount() == 0) {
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
        val entity = TransactionEntity(
            id = id ?: 0,
            type = type,
            amountCents = parseMoneyToCents(amount),
            categoryName = categoryName,
            dateEpochDay = date.toEpochDay(),
            note = note.trim()
        )
        if (id == null) dao.insertTransaction(entity) else dao.updateTransaction(entity)
    }

    fun deleteTransaction(transaction: TransactionEntity) = viewModelScope.launch {
        dao.deleteTransaction(transaction)
    }

    fun addCategory(type: String, name: String) = viewModelScope.launch {
        val clean = name.trim()
        if (clean.isNotEmpty()) {
            dao.insertCategory(CategoryEntity(name = clean, type = type, color = if (type == TYPE_EXPENSE) 0xFF1D5C63 else 0xFF2D6A4F))
        }
    }

    fun deleteCategory(category: CategoryEntity) = viewModelScope.launch {
        dao.deleteCategory(category)
    }

    fun previousMonth() {
        selectedMonth.value = selectedMonth.value.minusMonths(1)
    }

    fun nextMonth() {
        selectedMonth.value = selectedMonth.value.plusMonths(1)
    }

    companion object {
        fun factory(dao: MoneyBookDao): ViewModelProvider.Factory = object : ViewModelProvider.Factory {
            @Suppress("UNCHECKED_CAST")
            override fun <T : ViewModel> create(modelClass: Class<T>): T = MoneyBookViewModel(dao) as T
        }
    }
}

data class MoneyBookUiState(
    val selectedMonth: YearMonth = YearMonth.now(),
    val transactions: List<TransactionEntity> = emptyList(),
    val plan: MonthlyPlanEntity = MonthlyPlanEntity(YearMonth.now().toString()),
    val categories: List<CategoryEntity> = emptyList(),
    val summary: MonthSummary = BudgetCalculator.summarize(0, 0, 0, 0),
    val categoryTotals: List<Pair<String, Long>> = emptyList()
)

private enum class Screen(val label: String) {
    Home("首页"),
    Add("记账"),
    Stats("统计"),
    Details("明细"),
    Settings("设置")
}

@Composable
private fun MoneyBookAppScreen(vm: MoneyBookViewModel) {
    val state by vm.uiState.collectAsState()
    var screen by remember { mutableStateOf(Screen.Home) }
    var editing by remember { mutableStateOf<TransactionEntity?>(null) }

    Scaffold(
        floatingActionButton = {
            if (screen != Screen.Add) {
                FloatingActionButton(onClick = { editing = null; screen = Screen.Add }) {
                    Icon(Icons.Default.Add, contentDescription = "记账")
                }
            }
        },
        bottomBar = {
            NavigationBar {
                Screen.entries.forEach { item ->
                    NavigationBarItem(
                        selected = screen == item,
                        onClick = { screen = item },
                        icon = {
                            Icon(
                                imageVector = when (item) {
                                    Screen.Home -> Icons.Default.Home
                                    Screen.Add -> Icons.Default.Add
                                    Screen.Stats -> Icons.Default.BarChart
                                    Screen.Details -> Icons.Default.List
                                    Screen.Settings -> Icons.Default.Settings
                                },
                                contentDescription = item.label
                            )
                        },
                        label = { Text(item.label) }
                    )
                }
            }
        }
    ) { padding ->
        when (screen) {
            Screen.Home -> HomeScreen(state, padding, vm::previousMonth, vm::nextMonth)
            Screen.Add -> TransactionForm(
                state = state,
                initial = editing,
                padding = padding,
                onSave = { id, type, amount, category, date, note ->
                    vm.saveTransaction(id, type, amount, category, date, note)
                    editing = null
                    screen = Screen.Home
                }
            )
            Screen.Stats -> StatsScreen(state, padding, vm::previousMonth, vm::nextMonth)
            Screen.Details -> DetailsScreen(
                state = state,
                padding = padding,
                onPrev = vm::previousMonth,
                onNext = vm::nextMonth,
                onEdit = { editing = it; screen = Screen.Add },
                onDelete = vm::deleteTransaction
            )
            Screen.Settings -> SettingsScreen(state, padding, vm::previousMonth, vm::nextMonth, vm::savePlan, vm::addCategory, vm::deleteCategory)
        }
    }
}

@Composable
private fun HomeScreen(state: MoneyBookUiState, padding: PaddingValues, onPrev: () -> Unit, onNext: () -> Unit) {
    LazyColumn(
        modifier = Modifier.fillMaxSize().background(Color(0xFFFBFAF7)).padding(padding),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item { MonthHeader("小账本", state.selectedMonth, onPrev, onNext) }
        item {
            SummaryCard(state.summary)
        }
        item {
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp), modifier = Modifier.fillMaxWidth()) {
                MetricCard("本月收入", formatMoney(state.summary.incomeCents), Modifier.weight(1f))
                MetricCard("本月支出", formatMoney(state.summary.expenseCents), Modifier.weight(1f))
            }
        }
        item {
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp), modifier = Modifier.fillMaxWidth()) {
                MetricCard("目标储蓄", formatMoney(state.summary.targetSavingsCents), Modifier.weight(1f))
                MetricCard("剩余天数", "${state.summary.remainingDays}天", Modifier.weight(1f))
            }
        }
        item {
            Text("最近记录", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
        }
        if (state.transactions.isEmpty()) {
            item { EmptyText("还没有记账，点右下角加一笔。") }
        } else {
            items(state.transactions.take(5), key = { it.id }) { TransactionRow(it) }
        }
    }
}

@Composable
private fun MonthHeader(title: String, month: YearMonth, onPrev: () -> Unit, onNext: () -> Unit) {
    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
        Column(Modifier.weight(1f)) {
            Text(title, style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Bold)
            Text("${month.year}年${month.monthValue}月", color = Color(0xFF657174))
        }
        IconButton(onClick = onPrev) { Icon(Icons.Default.ChevronLeft, contentDescription = "上个月") }
        IconButton(onClick = onNext) { Icon(Icons.Default.ChevronRight, contentDescription = "下个月") }
    }
}

@Composable
private fun SummaryCard(summary: MonthSummary) {
    Card(
        shape = RoundedCornerShape(8.dp),
        colors = CardDefaults.cardColors(containerColor = if (summary.isOverBudget) Color(0xFFFFEBEE) else Color(0xFFEAF6F2)),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text("每天平均可支配", color = Color(0xFF526164))
            Text(formatMoney(summary.dailySpendableCents), style = MaterialTheme.typography.headlineLarge, fontWeight = FontWeight.Bold)
            Text(
                if (summary.isOverBudget) "本月已超出可花金额 ${formatMoney(-summary.spendableLeftCents)}"
                else "本月剩余可花 ${formatMoney(summary.spendableLeftCents)}",
                color = if (summary.isOverBudget) Color(0xFFC62828) else Color(0xFF1D5C63)
            )
        }
    }
}

@Composable
private fun MetricCard(title: String, value: String, modifier: Modifier = Modifier) {
    Card(shape = RoundedCornerShape(8.dp), modifier = modifier) {
        Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Text(title, color = Color(0xFF657174), style = MaterialTheme.typography.bodyMedium)
            Text(value, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.SemiBold)
        }
    }
}

@Composable
private fun TransactionForm(
    state: MoneyBookUiState,
    initial: TransactionEntity?,
    padding: PaddingValues,
    onSave: (Long?, String, String, String, String, String) -> Unit
) {
    var type by remember(initial) { mutableStateOf(initial?.type ?: TYPE_EXPENSE) }
    var amount by remember(initial) { mutableStateOf(initial?.amountCents?.let(::formatInputMoney) ?: "") }
    var category by remember(initial, state.categories) {
        mutableStateOf(initial?.categoryName ?: state.categories.firstOrNull { it.type == type }?.name.orEmpty())
    }
    var date by remember(initial) {
        mutableStateOf(initial?.dateEpochDay?.let { LocalDate.ofEpochDay(it).toString() } ?: LocalDate.now().toString())
    }
    var note by remember(initial) { mutableStateOf(initial?.note ?: "") }
    val availableCategories = state.categories.filter { it.type == type }

    LaunchedEffect(type, availableCategories) {
        if (availableCategories.none { it.name == category }) {
            category = availableCategories.firstOrNull()?.name.orEmpty()
        }
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize().background(Color(0xFFFBFAF7)).padding(padding),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item { Text(if (initial == null) "记一笔" else "编辑记录", style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Bold) }
        item {
            TabRow(selectedTabIndex = if (type == TYPE_EXPENSE) 0 else 1) {
                Tab(selected = type == TYPE_EXPENSE, onClick = { type = TYPE_EXPENSE }, text = { Text("支出") })
                Tab(selected = type == TYPE_INCOME, onClick = { type = TYPE_INCOME }, text = { Text("收入") })
            }
        }
        item {
            OutlinedTextField(
                value = amount,
                onValueChange = { amount = it },
                label = { Text("金额") },
                prefix = { Text("¥") },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )
        }
        item {
            Text("分类", fontWeight = FontWeight.SemiBold)
            Spacer(Modifier.height(8.dp))
            WrapChips(availableCategories, category) { category = it.name }
        }
        item {
            OutlinedTextField(value = date, onValueChange = { date = it }, label = { Text("日期 yyyy-MM-dd") }, singleLine = true, modifier = Modifier.fillMaxWidth())
        }
        item {
            OutlinedTextField(value = note, onValueChange = { note = it }, label = { Text("备注") }, minLines = 2, modifier = Modifier.fillMaxWidth())
        }
        item {
            Button(
                onClick = { onSave(initial?.id, type, amount, category.ifBlank { "其他" }, date, note) },
                enabled = parseMoneyToCents(amount) > 0,
                modifier = Modifier.fillMaxWidth()
            ) {
                Icon(Icons.Default.Save, contentDescription = null)
                Spacer(Modifier.width(8.dp))
                Text("保存")
            }
        }
    }
}

@Composable
private fun WrapChips(categories: List<CategoryEntity>, selected: String, onSelect: (CategoryEntity) -> Unit) {
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        categories.chunked(3).forEach { row ->
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                row.forEach { category ->
                    FilterChip(
                        selected = category.name == selected,
                        onClick = { onSelect(category) },
                        label = { Text(category.name) }
                    )
                }
            }
        }
    }
}

@Composable
private fun StatsScreen(state: MoneyBookUiState, padding: PaddingValues, onPrev: () -> Unit, onNext: () -> Unit) {
    LazyColumn(
        modifier = Modifier.fillMaxSize().background(Color(0xFFFBFAF7)).padding(padding),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item { MonthHeader("月度统计", state.selectedMonth, onPrev, onNext) }
        item {
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp), modifier = Modifier.fillMaxWidth()) {
                MetricCard("收入", formatMoney(state.transactions.filter { it.type == TYPE_INCOME }.sumOf { it.amountCents }), Modifier.weight(1f))
                MetricCard("支出", formatMoney(state.summary.expenseCents), Modifier.weight(1f))
            }
        }
        item { Text("支出分类", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold) }
        if (state.categoryTotals.isEmpty()) {
            item { EmptyText("本月还没有支出记录。") }
        } else {
            items(state.categoryTotals, key = { it.first }) { (name, total) ->
                CategoryTotalRow(name, total, state.summary.expenseCents)
            }
        }
    }
}

@Composable
private fun CategoryTotalRow(name: String, total: Long, monthExpense: Long) {
    val percent = if (monthExpense == 0L) 0f else total.toFloat() / monthExpense
    Card(shape = RoundedCornerShape(8.dp), modifier = Modifier.fillMaxWidth()) {
        Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Text(name, fontWeight = FontWeight.SemiBold)
                Text(formatMoney(total))
            }
            Box(Modifier.fillMaxWidth().height(8.dp).background(Color(0xFFE1E6E4), RoundedCornerShape(8.dp))) {
                Box(Modifier.fillMaxWidth(percent).height(8.dp).background(Color(0xFF1D5C63), RoundedCornerShape(8.dp)))
            }
        }
    }
}

@Composable
private fun DetailsScreen(
    state: MoneyBookUiState,
    padding: PaddingValues,
    onPrev: () -> Unit,
    onNext: () -> Unit,
    onEdit: (TransactionEntity) -> Unit,
    onDelete: (TransactionEntity) -> Unit
) {
    var filter by remember { mutableStateOf("all") }
    val rows = state.transactions.filter { filter == "all" || it.type == filter }
    LazyColumn(
        modifier = Modifier.fillMaxSize().background(Color(0xFFFBFAF7)).padding(padding),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        item { MonthHeader("明细", state.selectedMonth, onPrev, onNext) }
        item {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                FilterChip(selected = filter == "all", onClick = { filter = "all" }, label = { Text("全部") })
                FilterChip(selected = filter == TYPE_EXPENSE, onClick = { filter = TYPE_EXPENSE }, label = { Text("支出") })
                FilterChip(selected = filter == TYPE_INCOME, onClick = { filter = TYPE_INCOME }, label = { Text("收入") })
            }
        }
        if (rows.isEmpty()) {
            item { EmptyText("暂无明细。") }
        } else {
            items(rows, key = { it.id }) { item ->
                TransactionRow(item, onEdit = { onEdit(item) }, onDelete = { onDelete(item) })
            }
        }
    }
}

@Composable
private fun SettingsScreen(
    state: MoneyBookUiState,
    padding: PaddingValues,
    onPrev: () -> Unit,
    onNext: () -> Unit,
    onSavePlan: (String, String) -> Unit,
    onAddCategory: (String, String) -> Unit,
    onDeleteCategory: (CategoryEntity) -> Unit
) {
    var income by remember(state.plan) { mutableStateOf(formatInputMoney(state.plan.expectedIncomeCents)) }
    var savings by remember(state.plan) { mutableStateOf(formatInputMoney(state.plan.targetSavingsCents)) }
    var newCategory by remember { mutableStateOf("") }
    var newType by remember { mutableStateOf(TYPE_EXPENSE) }

    LazyColumn(
        modifier = Modifier.fillMaxSize().background(Color(0xFFFBFAF7)).padding(padding),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item { MonthHeader("设置", state.selectedMonth, onPrev, onNext) }
        item {
            Card(shape = RoundedCornerShape(8.dp), modifier = Modifier.fillMaxWidth()) {
                Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text("本月计划", fontWeight = FontWeight.SemiBold)
                    OutlinedTextField(value = income, onValueChange = { income = it }, label = { Text("预计收入") }, prefix = { Text("¥") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal), modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(value = savings, onValueChange = { savings = it }, label = { Text("预期储蓄") }, prefix = { Text("¥") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal), modifier = Modifier.fillMaxWidth())
                    Button(onClick = { onSavePlan(income, savings) }, modifier = Modifier.fillMaxWidth()) { Text("保存计划") }
                }
            }
        }
        item {
            Card(shape = RoundedCornerShape(8.dp), modifier = Modifier.fillMaxWidth()) {
                Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text("新增分类", fontWeight = FontWeight.SemiBold)
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        FilterChip(selected = newType == TYPE_EXPENSE, onClick = { newType = TYPE_EXPENSE }, label = { Text("支出") })
                        FilterChip(selected = newType == TYPE_INCOME, onClick = { newType = TYPE_INCOME }, label = { Text("收入") })
                    }
                    OutlinedTextField(value = newCategory, onValueChange = { newCategory = it }, label = { Text("分类名称") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                    Button(onClick = { onAddCategory(newType, newCategory); newCategory = "" }, modifier = Modifier.fillMaxWidth()) { Text("添加分类") }
                }
            }
        }
        item { Text("分类管理", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold) }
        items(state.categories, key = { it.id }) { category ->
            CategoryRow(category, onDelete = { onDeleteCategory(category) })
        }
    }
}

@Composable
private fun TransactionRow(
    item: TransactionEntity,
    onEdit: (() -> Unit)? = null,
    onDelete: (() -> Unit)? = null
) {
    Card(shape = RoundedCornerShape(8.dp), modifier = Modifier.fillMaxWidth()) {
        Row(Modifier.padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(item.categoryName, fontWeight = FontWeight.SemiBold)
                Text("${LocalDate.ofEpochDay(item.dateEpochDay)} ${item.note}", color = Color(0xFF657174), style = MaterialTheme.typography.bodySmall)
            }
            Text(
                text = (if (item.type == TYPE_EXPENSE) "-" else "+") + formatMoney(item.amountCents),
                color = if (item.type == TYPE_EXPENSE) Color(0xFFC62828) else Color(0xFF1D5C63),
                fontWeight = FontWeight.Bold
            )
            if (onEdit != null) IconButton(onClick = onEdit) { Icon(Icons.Default.Edit, contentDescription = "编辑") }
            if (onDelete != null) IconButton(onClick = onDelete) { Icon(Icons.Default.Delete, contentDescription = "删除") }
        }
    }
}

@Composable
private fun CategoryRow(category: CategoryEntity, onDelete: () -> Unit) {
    Card(shape = RoundedCornerShape(8.dp), modifier = Modifier.fillMaxWidth()) {
        Row(Modifier.padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
            Box(Modifier.size(12.dp).background(Color(category.color.toInt()), CircleShape))
            Spacer(Modifier.width(10.dp))
            Text(category.name, modifier = Modifier.weight(1f), fontWeight = FontWeight.SemiBold)
            Text(if (category.type == TYPE_EXPENSE) "支出" else "收入", color = Color(0xFF657174))
            IconButton(onClick = onDelete) { Icon(Icons.Default.Delete, contentDescription = "删除分类") }
        }
    }
}

@Composable
private fun EmptyText(text: String) {
    Surface(shape = RoundedCornerShape(8.dp), color = Color(0xFFF0F2EF), modifier = Modifier.fillMaxWidth()) {
        Text(text, modifier = Modifier.padding(18.dp), color = Color(0xFF657174))
    }
}

@Composable
private fun MoneyBookTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = androidx.compose.material3.lightColorScheme(
            primary = Color(0xFF1D5C63),
            secondary = Color(0xFFE76F51),
            tertiary = Color(0xFFE9C46A),
            background = Color(0xFFFBFAF7),
            surface = Color.White
        ),
        content = content
    )
}

fun parseMoneyToCents(text: String): Long {
    val normalized = text.trim().replace(",", "")
    if (normalized.isBlank()) return 0
    return runCatching {
        BigDecimal(normalized)
            .multiply(BigDecimal(100))
            .setScale(0, RoundingMode.HALF_UP)
            .toLong()
    }.getOrDefault(0)
}

fun formatMoney(cents: Long): String {
    val sign = if (cents < 0) "-" else ""
    val abs = kotlin.math.abs(cents)
    return "$sign¥${abs / 100}.${(abs % 100).toString().padStart(2, '0')}"
}

fun formatInputMoney(cents: Long): String {
    if (cents == 0L) return ""
    val abs = kotlin.math.abs(cents)
    return "${abs / 100}.${(abs % 100).toString().padStart(2, '0')}"
}
