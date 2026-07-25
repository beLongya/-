package com.self.moneybook

import androidx.compose.animation.animateContentSize
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.BarChart
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.CardGiftcard
import androidx.compose.material.icons.filled.ChevronLeft
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.DirectionsBus
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.ExpandLess
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material.icons.filled.Flight
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.ListAlt
import androidx.compose.material.icons.filled.LocalHospital
import androidx.compose.material.icons.filled.MoreHoriz
import androidx.compose.material.icons.filled.Payments
import androidx.compose.material.icons.filled.PieChart
import androidx.compose.material.icons.filled.ReceiptLong
import androidx.compose.material.icons.filled.Restaurant
import androidx.compose.material.icons.filled.Save
import androidx.compose.material.icons.filled.School
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.ShoppingBag
import androidx.compose.material.icons.filled.SportsEsports
import androidx.compose.material.icons.filled.TrendingUp
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.self.moneybook.data.CategoryEntity
import com.self.moneybook.data.TYPE_EXPENSE
import com.self.moneybook.data.TYPE_INCOME
import com.self.moneybook.data.TransactionEntity
import com.self.moneybook.domain.CategorySpend
import com.self.moneybook.domain.DailySpend
import com.self.moneybook.domain.SpendingAnalytics
import java.time.DayOfWeek
import java.time.LocalDate
import java.time.YearMonth
import java.time.format.DateTimeFormatter
import kotlin.math.max

private val AppBackground = Color(0xFFF7F8FA)
private val AppSurface = Color(0xFFFFFFFF)
private val Ink = Color(0xFF17212B)
private val Muted = Color(0xFF66727A)
private val Divider = Color(0xFFE7EAED)
private val Positive = Color(0xFF08A45B)
private val Expense = Color(0xFFFF5C5C)
private val Warning = Color(0xFFFFA800)
private val Blue = Color(0xFF2D7DE0)

private enum class Screen(val label: String, val icon: ImageVector) {
    Home("首页", Icons.Default.Home),
    Details("明细", Icons.Default.ListAlt),
    Stats("统计", Icons.Default.PieChart),
    Settings("设置", Icons.Default.Settings),
    Add("记一笔", Icons.Default.Add)
}

private enum class AnalysisMode(val label: String) {
    Trend("趋势"),
    Calendar("日历")
}

@Composable
fun MoneyBookAppScreen(vm: MoneyBookViewModel) {
    val state by vm.uiState.collectAsState()
    var screen by remember { mutableStateOf(Screen.Home) }
    var editing by remember { mutableStateOf<TransactionEntity?>(null) }

    Scaffold(
        containerColor = AppBackground,
        floatingActionButtonPosition = androidx.compose.material3.FabPosition.Center,
        floatingActionButton = {
            if (screen != Screen.Add) {
                FloatingActionButton(
                    onClick = {
                        editing = null
                        screen = Screen.Add
                    },
                    shape = CircleShape,
                    containerColor = Positive,
                    contentColor = Color.White,
                    modifier = Modifier.size(62.dp)
                ) {
                    Icon(Icons.Default.Add, contentDescription = "记一笔", modifier = Modifier.size(30.dp))
                }
            }
        },
        bottomBar = {
            if (screen != Screen.Add) {
                MainBottomBar(screen = screen, onSelect = { screen = it })
            }
        }
    ) { padding ->
        when (screen) {
            Screen.Home -> HomeScreen(
                state = state,
                padding = padding,
                onPreviousMonth = vm::previousMonth,
                onNextMonth = vm::nextMonth
            )
            Screen.Details -> DetailsScreen(
                state = state,
                padding = padding,
                onPreviousMonth = vm::previousMonth,
                onNextMonth = vm::nextMonth,
                onEdit = {
                    editing = it
                    screen = Screen.Add
                },
                onDelete = vm::deleteTransaction
            )
            Screen.Stats -> StatsScreen(
                state = state,
                padding = padding,
                onPreviousMonth = vm::previousMonth,
                onNextMonth = vm::nextMonth
            )
            Screen.Settings -> SettingsScreen(
                state = state,
                padding = padding,
                onPreviousMonth = vm::previousMonth,
                onNextMonth = vm::nextMonth,
                onSavePlan = vm::savePlan,
                onAddCategory = vm::addCategory,
                onDeleteCategory = vm::deleteCategory
            )
            Screen.Add -> TransactionScreen(
                state = state,
                initial = editing,
                onBack = {
                    editing = null
                    screen = Screen.Details
                },
                onSave = { id, type, amount, category, date, note ->
                    vm.saveTransaction(id, type, amount, category, date, note)
                    editing = null
                    screen = Screen.Home
                }
            )
        }
    }
}

@Composable
private fun MainBottomBar(screen: Screen, onSelect: (Screen) -> Unit) {
    NavigationBar(
        containerColor = AppSurface,
        tonalElevation = 0.dp,
        modifier = Modifier
            .border(1.dp, Divider)
            .navigationBarsPadding()
    ) {
        val left = listOf(Screen.Home, Screen.Details)
        val right = listOf(Screen.Stats, Screen.Settings)
        left.forEach { item ->
            NavigationItem(item, screen, onSelect, Modifier.weight(1f))
        }
        Spacer(Modifier.width(76.dp))
        right.forEach { item ->
            NavigationItem(item, screen, onSelect, Modifier.weight(1f))
        }
    }
}

@Composable
private fun RowScope.NavigationItem(
    item: Screen,
    screen: Screen,
    onSelect: (Screen) -> Unit,
    modifier: Modifier
) {
    NavigationBarItem(
        selected = screen == item,
        onClick = { onSelect(item) },
        icon = { Icon(item.icon, contentDescription = item.label) },
        label = { Text(item.label, fontSize = 11.sp) },
        modifier = modifier
    )
}

@Composable
private fun HomeScreen(
    state: MoneyBookUiState,
    padding: PaddingValues,
    onPreviousMonth: () -> Unit,
    onNextMonth: () -> Unit
) {
    var mode by remember { mutableStateOf(AnalysisMode.Calendar) }
    var trendDays by remember { mutableStateOf(7) }
    var selectedDate by remember(state.selectedMonth) {
        mutableStateOf(defaultSelectedDate(state.selectedMonth))
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(AppBackground)
            .padding(padding),
        contentPadding = PaddingValues(bottom = 24.dp),
        verticalArrangement = Arrangement.spacedBy(0.dp)
    ) {
        item {
            Surface(color = AppSurface) {
                Column {
                    MonthSelector(
                        month = state.selectedMonth,
                        onPrevious = onPreviousMonth,
                        onNext = onNextMonth,
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp)
                    )
                    MetricStrip(state)
                    DailySpendableHero(state, selectedDate)
                    BudgetProgress(state)
                }
            }
        }
        item {
            Spacer(Modifier.height(10.dp))
            Surface(color = AppSurface) {
                Column(Modifier.padding(horizontal = 16.dp, vertical = 14.dp)) {
                    AnalysisModeSelector(
                        selected = mode,
                        onSelect = { mode = it },
                        trendDays = trendDays,
                        onTrendDaysChange = { trendDays = it }
                    )
                    Spacer(Modifier.height(14.dp))
                    if (mode == AnalysisMode.Calendar) {
                        SpendingCalendar(
                            month = state.selectedMonth,
                            dailySpending = state.dailySpending,
                            selectedDate = selectedDate,
                            onSelectDate = { selectedDate = it }
                        )
                        Spacer(Modifier.height(12.dp))
                        SelectedDaySummary(state, selectedDate)
                    } else {
                        TrendSummary(state, trendDays)
                    }
                }
            }
        }
        item {
            Spacer(Modifier.height(10.dp))
            RecentTransactions(state.transactions.take(5), state.categories)
        }
    }
}

@Composable
private fun MonthSelector(
    month: YearMonth,
    onPrevious: () -> Unit,
    onNext: () -> Unit,
    modifier: Modifier = Modifier,
    title: String? = null
) {
    Row(
        modifier = modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(Modifier.weight(1f)) {
            if (title != null) {
                Text(title, fontSize = 22.sp, fontWeight = FontWeight.Bold, color = Ink)
            }
            Text(
                "${month.year}年${month.monthValue}月",
                fontSize = if (title == null) 22.sp else 14.sp,
                fontWeight = if (title == null) FontWeight.Bold else FontWeight.Medium,
                color = if (title == null) Ink else Muted
            )
        }
        IconButton(onClick = onPrevious) {
            Icon(Icons.Default.ChevronLeft, contentDescription = "上个月")
        }
        IconButton(onClick = onNext) {
            Icon(Icons.Default.ChevronRight, contentDescription = "下个月")
        }
    }
}

@Composable
private fun MetricStrip(state: MoneyBookUiState) {
    val metrics = listOf(
        Triple("本月收入", state.actualIncomeCents, Ink),
        Triple("本月支出", state.summary.expenseCents, Expense),
        Triple("目标储蓄", state.summary.targetSavingsCents, Ink),
        Triple("剩余可花", state.summary.spendableLeftCents, if (state.summary.isOverBudget) Expense else Positive)
    )
    Row(
        Modifier
            .fillMaxWidth()
            .padding(horizontal = 12.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        metrics.forEachIndexed { index, (label, value, color) ->
            Column(
                modifier = Modifier.weight(1f),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(label, color = Muted, fontSize = 11.sp, maxLines = 1)
                Spacer(Modifier.height(4.dp))
                Text(
                    formatCompactMoney(value),
                    color = color,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            if (index < metrics.lastIndex) {
                Box(Modifier.width(1.dp).height(38.dp).background(Divider))
            }
        }
    }
    HorizontalDivider(color = Divider)
}

@Composable
private fun DailySpendableHero(state: MoneyBookUiState, date: LocalDate) {
    val spent = state.dailySpending.firstOrNull { it.date == date }?.totalCents ?: 0
    Column(
        Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 18.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text("今日可花", color = Ink, fontSize = 18.sp, fontWeight = FontWeight.SemiBold)
        Text(
            formatMoney(state.summary.dailySpendableCents),
            color = if (state.summary.isOverBudget) Expense else Positive,
            fontSize = 42.sp,
            fontWeight = FontWeight.Bold,
            maxLines = 1
        )
        Text(
            "每日预算 ${formatMoney(state.dailyBudgetCents)}  ·  当日已用 ${formatMoney(spent)}",
            color = Muted,
            fontSize = 13.sp
        )
    }
}

@Composable
private fun BudgetProgress(state: MoneyBookUiState) {
    val progress = if (state.spendingBudgetCents <= 0L) {
        0f
    } else {
        (state.summary.expenseCents.toFloat() / state.spendingBudgetCents).coerceIn(0f, 1f)
    }
    Column(
        Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 14.dp)
    ) {
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            Text("预算进度", fontWeight = FontWeight.SemiBold, color = Ink)
            Text("${(progress * 100).toInt()}%", fontWeight = FontWeight.Bold, color = Ink)
        }
        Spacer(Modifier.height(8.dp))
        LinearProgressIndicator(
            progress = { progress },
            modifier = Modifier.fillMaxWidth().height(8.dp).clip(CircleShape),
            color = if (state.summary.isOverBudget) Expense else Expense,
            trackColor = Divider,
            strokeCap = StrokeCap.Round
        )
        Spacer(Modifier.height(7.dp))
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            Text("已支出 ${formatMoney(state.summary.expenseCents)}", color = Expense, fontSize = 12.sp)
            Text("可花目标 ${formatMoney(state.spendingBudgetCents)}", color = Muted, fontSize = 12.sp)
        }
        if (state.summary.isOverBudget) {
            Text(
                "本月已超出 ${formatMoney(-state.summary.spendableLeftCents)}",
                color = Expense,
                fontSize = 12.sp,
                modifier = Modifier.padding(top = 6.dp)
            )
        }
    }
}

@Composable
private fun AnalysisModeSelector(
    selected: AnalysisMode,
    onSelect: (AnalysisMode) -> Unit,
    trendDays: Int,
    onTrendDaysChange: (Int) -> Unit
) {
    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
        SegmentedPair(
            left = AnalysisMode.Trend.label,
            right = AnalysisMode.Calendar.label,
            leftSelected = selected == AnalysisMode.Trend,
            onLeft = { onSelect(AnalysisMode.Trend) },
            onRight = { onSelect(AnalysisMode.Calendar) },
            modifier = Modifier.weight(1f)
        )
        Spacer(Modifier.width(10.dp))
        SegmentedPair(
            left = "7日",
            right = "30日",
            leftSelected = trendDays == 7,
            onLeft = {
                onTrendDaysChange(7)
                onSelect(AnalysisMode.Trend)
            },
            onRight = {
                onTrendDaysChange(30)
                onSelect(AnalysisMode.Trend)
            },
            modifier = Modifier.width(118.dp),
            subtle = true
        )
    }
}

@Composable
private fun SegmentedPair(
    left: String,
    right: String,
    leftSelected: Boolean,
    onLeft: () -> Unit,
    onRight: () -> Unit,
    modifier: Modifier = Modifier,
    subtle: Boolean = false
) {
    val selectedColor = if (subtle) Blue else Positive
    Row(
        modifier
            .height(42.dp)
            .clip(RoundedCornerShape(7.dp))
            .background(Color(0xFFF0F2F4))
            .padding(3.dp)
    ) {
        Segment(
            label = left,
            selected = leftSelected,
            selectedColor = selectedColor,
            onClick = onLeft,
            modifier = Modifier.weight(1f)
        )
        Segment(
            label = right,
            selected = !leftSelected,
            selectedColor = selectedColor,
            onClick = onRight,
            modifier = Modifier.weight(1f)
        )
    }
}

@Composable
private fun Segment(
    label: String,
    selected: Boolean,
    selectedColor: Color,
    onClick: () -> Unit,
    modifier: Modifier
) {
    Box(
        modifier
            .fillMaxSize()
            .clip(RoundedCornerShape(5.dp))
            .background(if (selected) selectedColor else Color.Transparent)
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        Text(
            label,
            color = if (selected) Color.White else Muted,
            fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Medium,
            fontSize = 13.sp
        )
    }
}

@Composable
private fun SpendingCalendar(
    month: YearMonth,
    dailySpending: List<DailySpend>,
    selectedDate: LocalDate,
    onSelectDate: (LocalDate) -> Unit
) {
    val totals = dailySpending.associate { it.date to it.totalCents }
    val maxSpend = max(1L, dailySpending.maxOfOrNull { it.totalCents } ?: 1L)
    val offset = month.atDay(1).dayOfWeek.value - 1
    val cells = List(42) { index ->
        val day = index - offset + 1
        if (day in 1..month.lengthOfMonth()) month.atDay(day) else null
    }

    Row(Modifier.fillMaxWidth()) {
        listOf("一", "二", "三", "四", "五", "六", "日").forEachIndexed { index, label ->
            Text(
                label,
                color = if (index >= 5) Expense else Muted,
                fontSize = 12.sp,
                modifier = Modifier.weight(1f),
                textAlign = androidx.compose.ui.text.style.TextAlign.Center
            )
        }
    }
    Spacer(Modifier.height(8.dp))
    cells.chunked(7).forEach { week ->
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(3.dp)) {
            week.forEach { date ->
                CalendarCell(
                    date = date,
                    amount = date?.let { totals[it] ?: 0 } ?: 0,
                    maxSpend = maxSpend,
                    selected = date == selectedDate,
                    onClick = { if (date != null) onSelectDate(date) },
                    modifier = Modifier.weight(1f)
                )
            }
        }
        Spacer(Modifier.height(3.dp))
    }
    Row(
        Modifier.fillMaxWidth().padding(top = 4.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text("颜色越深，支出越高", color = Muted, fontSize = 11.sp, modifier = Modifier.weight(1f))
        Text("低", color = Muted, fontSize = 11.sp)
        Spacer(Modifier.width(5.dp))
        repeat(5) { step ->
            Box(
                Modifier
                    .size(13.dp)
                    .background(Expense.copy(alpha = 0.08f + step * 0.13f))
            )
            Spacer(Modifier.width(3.dp))
        }
        Text("高", color = Muted, fontSize = 11.sp)
    }
}

@Composable
private fun CalendarCell(
    date: LocalDate?,
    amount: Long,
    maxSpend: Long,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier
) {
    val intensity = if (amount <= 0) 0f else amount.toFloat() / maxSpend
    val weekend = date?.dayOfWeek == DayOfWeek.SATURDAY || date?.dayOfWeek == DayOfWeek.SUNDAY
    val background = when {
        date == null -> Color.Transparent
        selected -> Warning
        amount > 0 -> Expense.copy(alpha = 0.06f + intensity * 0.27f)
        else -> Color(0xFFFAFAFB)
    }
    Column(
        modifier
            .height(54.dp)
            .clip(RoundedCornerShape(5.dp))
            .background(background)
            .clickable(enabled = date != null, onClick = onClick)
            .padding(vertical = 5.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.SpaceBetween
    ) {
        Text(
            date?.dayOfMonth?.toString().orEmpty(),
            color = when {
                date == null -> Color.Transparent
                selected -> Ink
                weekend -> Expense
                else -> Ink
            },
            fontSize = 13.sp,
            fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium
        )
        Text(
            if (date == null || amount == 0L) "" else compactCalendarAmount(amount),
            color = if (selected) Ink else Muted,
            fontSize = 9.sp,
            maxLines = 1
        )
    }
}

@Composable
private fun SelectedDaySummary(state: MoneyBookUiState, selectedDate: LocalDate) {
    val rows = state.transactions.filter { it.dateEpochDay == selectedDate.toEpochDay() }
    val expense = rows.filter { it.type == TYPE_EXPENSE }.sumOf { it.amountCents }
    Column(
        Modifier
            .fillMaxWidth()
            .border(1.dp, Divider, RoundedCornerShape(8.dp))
            .padding(horizontal = 12.dp, vertical = 10.dp)
    ) {
        Row(
            Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(Modifier.size(8.dp).background(Warning, CircleShape))
            Spacer(Modifier.width(8.dp))
            Text(
                "${selectedDate.monthValue}月${selectedDate.dayOfMonth}日",
                fontWeight = FontWeight.Bold,
                color = Ink
            )
            Spacer(Modifier.width(6.dp))
            Text(weekdayText(selectedDate), color = Muted, fontSize = 12.sp)
            Spacer(Modifier.weight(1f))
            Text("支出 ${formatMoney(expense)}", color = Expense, fontWeight = FontWeight.SemiBold)
        }
        if (rows.isEmpty()) {
            Text(
                "这一天还没有记录",
                color = Muted,
                fontSize = 13.sp,
                modifier = Modifier.padding(vertical = 12.dp)
            )
        } else {
            rows.take(4).forEach { row ->
                CompactTransactionRow(row, state.categories)
            }
        }
    }
}

@Composable
private fun TrendSummary(state: MoneyBookUiState, days: Int) {
    val endDate = defaultSelectedDate(state.selectedMonth)
    val trend = monthTrend(state, days)
    val average = if (trend.isEmpty()) 0 else trend.sumOf { it.totalCents } / trend.size
    val highest = trend.maxByOrNull { it.totalCents }
    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
        SmallMetric("日均支出", formatMoney(average), Modifier.weight(1f))
        SmallMetric(
            "最高一天",
            highest?.let { "${it.date.dayOfMonth}日 ${formatMoney(it.totalCents)}" } ?: "—",
            Modifier.weight(1f)
        )
    }
    Spacer(Modifier.height(14.dp))
    DailyBarChart(trend)
}

@Composable
private fun SmallMetric(label: String, value: String, modifier: Modifier = Modifier) {
    Column(
        modifier
            .background(Color(0xFFF4F6F7), RoundedCornerShape(7.dp))
            .padding(12.dp)
    ) {
        Text(label, color = Muted, fontSize = 12.sp)
        Spacer(Modifier.height(4.dp))
        Text(value, color = Ink, fontWeight = FontWeight.Bold, fontSize = 16.sp, maxLines = 1)
    }
}

@Composable
private fun DailyBarChart(data: List<DailySpend>) {
    val maxValue = max(1L, data.maxOfOrNull { it.totalCents } ?: 1L)
    Canvas(
        modifier = Modifier
            .fillMaxWidth()
            .height(176.dp)
            .background(Color(0xFFFAFBFC), RoundedCornerShape(8.dp))
            .padding(horizontal = 10.dp, vertical = 14.dp)
    ) {
        if (data.isEmpty()) return@Canvas
        val gap = if (data.size <= 7) 10.dp.toPx() else 3.dp.toPx()
        val width = ((size.width - gap * (data.size - 1)) / data.size).coerceAtLeast(3.dp.toPx())
        data.forEachIndexed { index, item ->
            val ratio = item.totalCents.toFloat() / maxValue
            val barHeight = if (item.totalCents == 0L) 3.dp.toPx() else size.height * ratio
            val x = index * (width + gap)
            drawRoundRect(
                color = if (item.date == LocalDate.now()) Blue else Positive,
                topLeft = Offset(x, size.height - barHeight),
                size = Size(width, barHeight),
                cornerRadius = androidx.compose.ui.geometry.CornerRadius(4.dp.toPx())
            )
        }
    }
    if (data.size <= 7) {
        Row(Modifier.fillMaxWidth().padding(top = 6.dp)) {
            data.forEach { item ->
                Text(
                    "${item.date.monthValue}/${item.date.dayOfMonth}",
                    color = if (item.date == LocalDate.now()) Blue else Muted,
                    fontSize = 10.sp,
                    modifier = Modifier.weight(1f),
                    textAlign = androidx.compose.ui.text.style.TextAlign.Center
                )
            }
        }
    }
}

@Composable
private fun RecentTransactions(
    transactions: List<TransactionEntity>,
    categories: List<CategoryEntity>
) {
    Surface(color = AppSurface) {
        Column(Modifier.padding(horizontal = 16.dp, vertical = 14.dp)) {
            Text("最近交易", fontSize = 17.sp, fontWeight = FontWeight.Bold, color = Ink)
            Spacer(Modifier.height(8.dp))
            if (transactions.isEmpty()) {
                EmptyState("还没有账单，点下方的 + 记一笔")
            } else {
                transactions.forEach { row ->
                    TransactionLine(row, categories)
                }
            }
        }
    }
}

@Composable
private fun CompactTransactionRow(
    transaction: TransactionEntity,
    categories: List<CategoryEntity>
) {
    Row(
        Modifier.fillMaxWidth().padding(top = 10.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        CategoryIcon(transaction.categoryName, categories, Modifier.size(30.dp))
        Spacer(Modifier.width(9.dp))
        Text(transaction.categoryName, color = Ink, fontWeight = FontWeight.Medium)
        Spacer(Modifier.weight(1f))
        Text(
            signedMoney(transaction),
            color = if (transaction.type == TYPE_EXPENSE) Ink else Positive,
            fontWeight = FontWeight.SemiBold
        )
    }
}

@Composable
private fun TransactionLine(
    transaction: TransactionEntity,
    categories: List<CategoryEntity>,
    onEdit: (() -> Unit)? = null,
    onDelete: (() -> Unit)? = null
) {
    Row(
        Modifier.fillMaxWidth().padding(vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        CategoryIcon(transaction.categoryName, categories, Modifier.size(38.dp))
        Spacer(Modifier.width(11.dp))
        Column(Modifier.weight(1f)) {
            Text(transaction.categoryName, color = Ink, fontWeight = FontWeight.SemiBold)
            Text(
                "${LocalDate.ofEpochDay(transaction.dateEpochDay).format(DateTimeFormatter.ofPattern("M月d日"))}" +
                    transaction.note.takeIf { it.isNotBlank() }?.let { "  $it" }.orEmpty(),
                color = Muted,
                fontSize = 12.sp,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
        Text(
            signedMoney(transaction),
            color = if (transaction.type == TYPE_EXPENSE) Ink else Positive,
            fontWeight = FontWeight.Bold
        )
        if (onEdit != null) {
            IconButton(onClick = onEdit, modifier = Modifier.size(36.dp)) {
                Icon(Icons.Default.Edit, contentDescription = "编辑", tint = Muted, modifier = Modifier.size(18.dp))
            }
        }
        if (onDelete != null) {
            IconButton(onClick = onDelete, modifier = Modifier.size(36.dp)) {
                Icon(Icons.Default.Delete, contentDescription = "删除", tint = Expense, modifier = Modifier.size(18.dp))
            }
        }
    }
    HorizontalDivider(color = Divider)
}

@Composable
private fun CategoryIcon(
    categoryName: String,
    categories: List<CategoryEntity>,
    modifier: Modifier = Modifier
) {
    val category = categories.firstOrNull { it.name == categoryName }
    val parent = category?.parentName ?: categoryName
    val color = Color(category?.color?.toInt() ?: 0xFF66727A.toInt())
    Box(
        modifier.background(color.copy(alpha = 0.13f), CircleShape),
        contentAlignment = Alignment.Center
    ) {
        Icon(
            imageVector = categoryImage(parent),
            contentDescription = parent,
            tint = color,
            modifier = Modifier.size(20.dp)
        )
    }
}

@Composable
private fun StatsScreen(
    state: MoneyBookUiState,
    padding: PaddingValues,
    onPreviousMonth: () -> Unit,
    onNextMonth: () -> Unit
) {
    var trendDays by remember { mutableStateOf(7) }
    val endDate = defaultSelectedDate(state.selectedMonth)
    val trend = monthTrend(state, trendDays)

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(AppBackground)
            .padding(padding),
        contentPadding = PaddingValues(bottom = 24.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        item {
            Surface(color = AppSurface) {
                MonthSelector(
                    month = state.selectedMonth,
                    onPrevious = onPreviousMonth,
                    onNext = onNextMonth,
                    title = "消费统计",
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp)
                )
            }
        }
        item {
            Surface(color = AppSurface) {
                Column(Modifier.padding(16.dp)) {
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        SmallMetric("本月支出", formatMoney(state.summary.expenseCents), Modifier.weight(1f))
                        SmallMetric("日均支出", formatMoney(state.averageDailyExpenseCents), Modifier.weight(1f))
                    }
                    Spacer(Modifier.height(10.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        SmallMetric("本月收入", formatMoney(state.actualIncomeCents), Modifier.weight(1f))
                        SmallMetric(
                            "最高消费日",
                            state.highestSpendDay?.takeIf { it.totalCents > 0 }?.let {
                                "${it.date.dayOfMonth}日 ${formatMoney(it.totalCents)}"
                            } ?: "暂无",
                            Modifier.weight(1f)
                        )
                    }
                }
            }
        }
        item {
            Surface(color = AppSurface) {
                Column(Modifier.padding(16.dp)) {
                    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.BarChart, contentDescription = null, tint = Positive)
                        Spacer(Modifier.width(8.dp))
                        Text("每日消费", fontSize = 17.sp, fontWeight = FontWeight.Bold, color = Ink)
                        Spacer(Modifier.weight(1f))
                        SegmentedPair(
                            left = "7日",
                            right = "30日",
                            leftSelected = trendDays == 7,
                            onLeft = { trendDays = 7 },
                            onRight = { trendDays = 30 },
                            modifier = Modifier.width(118.dp),
                            subtle = true
                        )
                    }
                    Spacer(Modifier.height(14.dp))
                    DailyBarChart(trend)
                }
            }
        }
        item {
            Text(
                "分类支出",
                fontSize = 17.sp,
                fontWeight = FontWeight.Bold,
                color = Ink,
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 4.dp)
            )
        }
        if (state.categorySpending.isEmpty()) {
            item { EmptyState("本月还没有支出记录", Modifier.padding(horizontal = 16.dp)) }
        } else {
            items(state.categorySpending, key = { it.name }) { category ->
                CategorySpendRow(category, state.summary.expenseCents)
            }
        }
    }
}

@Composable
private fun CategorySpendRow(category: CategorySpend, monthExpense: Long) {
    var expanded by remember { mutableStateOf(false) }
    val percent = if (monthExpense == 0L) 0f else category.totalCents.toFloat() / monthExpense
    Surface(color = AppSurface) {
        Column(
            Modifier
                .fillMaxWidth()
                .animateContentSize()
                .clickable { expanded = !expanded }
                .padding(horizontal = 16.dp, vertical = 13.dp)
        ) {
            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                CategoryIcon(category.name, emptyList(), Modifier.size(38.dp))
                Spacer(Modifier.width(11.dp))
                Column(Modifier.weight(1f)) {
                    Text(category.name, fontWeight = FontWeight.SemiBold, color = Ink)
                    Text("${(percent * 100).toInt()}% · ${formatMoney(category.totalCents)}", color = Muted, fontSize = 12.sp)
                }
                Icon(
                    if (expanded) Icons.Default.ExpandLess else Icons.Default.ExpandMore,
                    contentDescription = if (expanded) "收起" else "展开",
                    tint = Muted
                )
            }
            Spacer(Modifier.height(8.dp))
            LinearProgressIndicator(
                progress = { percent.coerceIn(0f, 1f) },
                modifier = Modifier.fillMaxWidth().height(6.dp).clip(CircleShape),
                color = Positive,
                trackColor = Divider
            )
            if (expanded) {
                Spacer(Modifier.height(8.dp))
                category.children.forEach { child ->
                    Row(
                        Modifier.fillMaxWidth().padding(start = 49.dp, top = 7.dp),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(child.name, color = Muted, fontSize = 13.sp)
                        Text(formatMoney(child.totalCents), color = Ink, fontSize = 13.sp)
                    }
                }
            }
        }
    }
}

@Composable
private fun DetailsScreen(
    state: MoneyBookUiState,
    padding: PaddingValues,
    onPreviousMonth: () -> Unit,
    onNextMonth: () -> Unit,
    onEdit: (TransactionEntity) -> Unit,
    onDelete: (TransactionEntity) -> Unit
) {
    var filter by remember { mutableStateOf("all") }
    val rows = state.transactions.filter { filter == "all" || it.type == filter }
    val groups = rows.groupBy { it.dateEpochDay }.toSortedMap(compareByDescending { it })

    LazyColumn(
        modifier = Modifier.fillMaxSize().background(AppBackground).padding(padding),
        contentPadding = PaddingValues(bottom = 24.dp)
    ) {
        item {
            Surface(color = AppSurface) {
                Column(Modifier.padding(horizontal = 16.dp, vertical = 12.dp)) {
                    MonthSelector(
                        month = state.selectedMonth,
                        onPrevious = onPreviousMonth,
                        onNext = onNextMonth,
                        title = "账单明细"
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        FilterChip(filter == "all", { filter = "all" }, label = { Text("全部") })
                        FilterChip(filter == TYPE_EXPENSE, { filter = TYPE_EXPENSE }, label = { Text("支出") })
                        FilterChip(filter == TYPE_INCOME, { filter = TYPE_INCOME }, label = { Text("收入") })
                    }
                }
            }
        }
        if (groups.isEmpty()) {
            item { EmptyState("暂无明细", Modifier.padding(16.dp)) }
        } else {
            groups.forEach { (epochDay, dayRows) ->
                val date = LocalDate.ofEpochDay(epochDay)
                item(key = "header-$epochDay") {
                    Row(
                        Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 10.dp),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            "${date.monthValue}月${date.dayOfMonth}日 ${weekdayText(date)}",
                            color = Muted,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Medium
                        )
                        Text(
                            "支出 ${formatMoney(dayRows.filter { it.type == TYPE_EXPENSE }.sumOf { it.amountCents })}",
                            color = Muted,
                            fontSize = 12.sp
                        )
                    }
                }
                item(key = "rows-$epochDay") {
                    Surface(color = AppSurface) {
                        Column(Modifier.padding(horizontal = 16.dp)) {
                            dayRows.forEach { row ->
                                TransactionLine(
                                    transaction = row,
                                    categories = state.categories,
                                    onEdit = { onEdit(row) },
                                    onDelete = { onDelete(row) }
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun TransactionScreen(
    state: MoneyBookUiState,
    initial: TransactionEntity?,
    onBack: () -> Unit,
    onSave: (Long?, String, String, String, String, String) -> Unit
) {
    var type by remember(initial) { mutableStateOf(initial?.type ?: TYPE_EXPENSE) }
    var amount by remember(initial) {
        mutableStateOf(initial?.amountCents?.let(::formatInputMoney) ?: "")
    }
    val initialCategory = initial?.categoryName
    var selectedParent by remember(initial, state.categories) {
        mutableStateOf(parentFor(initialCategory, state.categories, type))
    }
    var selectedCategory by remember(initial) { mutableStateOf(initialCategory.orEmpty()) }
    var date by remember(initial) {
        mutableStateOf(
            initial?.dateEpochDay?.let { LocalDate.ofEpochDay(it).toString() }
                ?: LocalDate.now().toString()
        )
    }
    var note by remember(initial) { mutableStateOf(initial?.note ?: "") }

    val roots = state.categories.filter { it.type == type && it.parentName == null }
    val children = state.categories.filter {
        it.type == type && it.parentName == selectedParent
    }
    val selectableCategories = roots.filter { it.name == selectedParent } + children

    LaunchedEffect(type, roots) {
        if (roots.none { it.name == selectedParent }) {
            selectedParent = roots.firstOrNull()?.name.orEmpty()
            selectedCategory = ""
        }
    }
    LaunchedEffect(selectedParent, selectableCategories) {
        if (selectedCategory.isBlank() || selectableCategories.none { it.name == selectedCategory }) {
            selectedCategory = children.firstOrNull()?.name ?: selectedParent
        }
    }

    Scaffold(
        containerColor = AppBackground,
        topBar = {
            Surface(color = AppSurface) {
                Row(
                    Modifier.fillMaxWidth().padding(horizontal = 6.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(onClick = onBack) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "返回")
                    }
                    Text(
                        if (initial == null) "记一笔" else "编辑记录",
                        color = Ink,
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier.fillMaxSize().padding(innerPadding),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            item {
                SegmentedPair(
                    left = "支出",
                    right = "收入",
                    leftSelected = type == TYPE_EXPENSE,
                    onLeft = {
                        type = TYPE_EXPENSE
                        selectedCategory = ""
                    },
                    onRight = {
                        type = TYPE_INCOME
                        selectedCategory = ""
                    },
                    modifier = Modifier.fillMaxWidth()
                )
            }
            item {
                Surface(
                    color = AppSurface,
                    shape = RoundedCornerShape(8.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    OutlinedTextField(
                        value = amount,
                        onValueChange = { amount = it },
                        prefix = { Text("¥", fontSize = 24.sp, fontWeight = FontWeight.Bold) },
                        placeholder = { Text("0.00", fontSize = 28.sp, color = Muted) },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        textStyle = MaterialTheme.typography.headlineMedium.copy(
                            fontWeight = FontWeight.Bold,
                            color = if (type == TYPE_EXPENSE) Expense else Positive
                        ),
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }
            item {
                SectionTitle("一级分类")
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(roots, key = { it.id }) { category ->
                        FilterChip(
                            selected = selectedParent == category.name,
                            onClick = {
                                selectedParent = category.name
                                selectedCategory = ""
                            },
                            leadingIcon = {
                                Icon(
                                    categoryImage(category.name),
                                    contentDescription = null,
                                    modifier = Modifier.size(18.dp)
                                )
                            },
                            label = { Text(category.name) }
                        )
                    }
                }
            }
            item {
                SectionTitle("二级分类")
                CategoryChipGrid(
                    categories = selectableCategories,
                    selected = selectedCategory,
                    onSelect = { selectedCategory = it.name }
                )
            }
            item {
                SectionTitle("日期")
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    FilterChip(
                        selected = date == LocalDate.now().toString(),
                        onClick = { date = LocalDate.now().toString() },
                        label = { Text("今天") }
                    )
                    FilterChip(
                        selected = date == LocalDate.now().minusDays(1).toString(),
                        onClick = { date = LocalDate.now().minusDays(1).toString() },
                        label = { Text("昨天") }
                    )
                }
                OutlinedTextField(
                    value = date,
                    onValueChange = { date = it },
                    label = { Text("日期 yyyy-MM-dd") },
                    leadingIcon = { Icon(Icons.Default.CalendarMonth, contentDescription = null) },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
            }
            item {
                OutlinedTextField(
                    value = note,
                    onValueChange = { note = it },
                    label = { Text("备注（可选）") },
                    minLines = 2,
                    modifier = Modifier.fillMaxWidth()
                )
            }
            item {
                Button(
                    onClick = {
                        onSave(
                            initial?.id,
                            type,
                            amount,
                            selectedCategory.ifBlank { selectedParent },
                            date,
                            note
                        )
                    },
                    enabled = parseMoneyToCents(amount) > 0 && selectedParent.isNotBlank(),
                    colors = ButtonDefaults.buttonColors(containerColor = Positive),
                    shape = RoundedCornerShape(8.dp),
                    modifier = Modifier.fillMaxWidth().height(52.dp)
                ) {
                    Icon(Icons.Default.Save, contentDescription = null)
                    Spacer(Modifier.width(8.dp))
                    Text("保存账单", fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}

@Composable
private fun CategoryChipGrid(
    categories: List<CategoryEntity>,
    selected: String,
    onSelect: (CategoryEntity) -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(7.dp)) {
        categories.chunked(3).forEach { rowCategories ->
            Row(
                Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(7.dp)
            ) {
                rowCategories.forEach { category ->
                    FilterChip(
                        selected = selected == category.name,
                        onClick = { onSelect(category) },
                        label = {
                            Text(
                                category.name,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                fontSize = 12.sp
                            )
                        },
                        modifier = Modifier.weight(1f)
                    )
                }
                repeat(3 - rowCategories.size) { Spacer(Modifier.weight(1f)) }
            }
        }
    }
}

@Composable
private fun SettingsScreen(
    state: MoneyBookUiState,
    padding: PaddingValues,
    onPreviousMonth: () -> Unit,
    onNextMonth: () -> Unit,
    onSavePlan: (String, String) -> Unit,
    onAddCategory: (String, String, String?) -> Unit,
    onDeleteCategory: (CategoryEntity) -> Unit
) {
    var income by remember(state.plan) {
        mutableStateOf(formatInputMoney(state.plan.expectedIncomeCents))
    }
    var savings by remember(state.plan) {
        mutableStateOf(formatInputMoney(state.plan.targetSavingsCents))
    }
    var newType by remember { mutableStateOf(TYPE_EXPENSE) }
    var isChild by remember { mutableStateOf(true) }
    var parentName by remember { mutableStateOf("") }
    var newCategory by remember { mutableStateOf("") }
    val roots = state.categories.filter { it.type == newType && it.parentName == null }

    LaunchedEffect(newType, roots) {
        if (roots.none { it.name == parentName }) {
            parentName = roots.firstOrNull()?.name.orEmpty()
        }
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize().background(AppBackground).padding(padding),
        contentPadding = PaddingValues(bottom = 24.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        item {
            Surface(color = AppSurface) {
                MonthSelector(
                    month = state.selectedMonth,
                    onPrevious = onPreviousMonth,
                    onNext = onNextMonth,
                    title = "设置",
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp)
                )
            }
        }
        item {
            SettingsCard("本月计划") {
                OutlinedTextField(
                    value = income,
                    onValueChange = { income = it },
                    label = { Text("预计收入") },
                    prefix = { Text("¥") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = savings,
                    onValueChange = { savings = it },
                    label = { Text("目标储蓄") },
                    prefix = { Text("¥") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    modifier = Modifier.fillMaxWidth()
                )
                Button(
                    onClick = { onSavePlan(income, savings) },
                    shape = RoundedCornerShape(8.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("保存本月计划")
                }
            }
        }
        item {
            SettingsCard("新增分类") {
                SegmentedPair(
                    left = "支出",
                    right = "收入",
                    leftSelected = newType == TYPE_EXPENSE,
                    onLeft = { newType = TYPE_EXPENSE },
                    onRight = { newType = TYPE_INCOME },
                    modifier = Modifier.fillMaxWidth()
                )
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    FilterChip(
                        selected = !isChild,
                        onClick = { isChild = false },
                        label = { Text("一级分类") }
                    )
                    FilterChip(
                        selected = isChild,
                        onClick = { isChild = true },
                        label = { Text("二级分类") }
                    )
                }
                if (isChild) {
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(roots, key = { it.id }) { parent ->
                            FilterChip(
                                selected = parentName == parent.name,
                                onClick = { parentName = parent.name },
                                label = { Text(parent.name) }
                            )
                        }
                    }
                }
                OutlinedTextField(
                    value = newCategory,
                    onValueChange = { newCategory = it },
                    label = { Text("分类名称") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                Button(
                    onClick = {
                        onAddCategory(newType, newCategory, if (isChild) parentName else null)
                        newCategory = ""
                    },
                    enabled = newCategory.isNotBlank() && (!isChild || parentName.isNotBlank()),
                    shape = RoundedCornerShape(8.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("添加分类")
                }
            }
        }
        item {
            Text(
                "分类管理",
                fontSize = 17.sp,
                fontWeight = FontWeight.Bold,
                color = Ink,
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 4.dp)
            )
        }
        val rootCategories = state.categories.filter { it.parentName == null }
        items(rootCategories, key = { it.id }) { root ->
            val children = state.categories.filter {
                it.type == root.type && it.parentName == root.name
            }
            CategoryManageGroup(root, children, onDeleteCategory)
        }
    }
}

@Composable
private fun SettingsCard(title: String, content: @Composable ColumnScope.() -> Unit) {
    Card(
        colors = CardDefaults.cardColors(containerColor = AppSurface),
        shape = RoundedCornerShape(8.dp),
        elevation = CardDefaults.cardElevation(0.dp),
        modifier = Modifier.fillMaxWidth().padding(horizontal = 10.dp)
    ) {
        Column(
            Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Text(title, fontSize = 17.sp, fontWeight = FontWeight.Bold, color = Ink)
            content()
        }
    }
}

@Composable
private fun CategoryManageGroup(
    root: CategoryEntity,
    children: List<CategoryEntity>,
    onDelete: (CategoryEntity) -> Unit
) {
    var expanded by remember { mutableStateOf(false) }
    Surface(color = AppSurface) {
        Column(Modifier.animateContentSize()) {
            Row(
                Modifier
                    .fillMaxWidth()
                    .clickable { expanded = !expanded }
                    .padding(horizontal = 16.dp, vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                CategoryIcon(root.name, listOf(root), Modifier.size(38.dp))
                Spacer(Modifier.width(10.dp))
                Column(Modifier.weight(1f)) {
                    Text(root.name, color = Ink, fontWeight = FontWeight.SemiBold)
                    Text(
                        "${if (root.type == TYPE_EXPENSE) "支出" else "收入"} · ${children.size}个二级分类",
                        color = Muted,
                        fontSize = 12.sp
                    )
                }
                IconButton(onClick = { onDelete(root) }) {
                    Icon(Icons.Default.Delete, contentDescription = "删除分类", tint = Expense)
                }
                Icon(
                    if (expanded) Icons.Default.ExpandLess else Icons.Default.ExpandMore,
                    contentDescription = null,
                    tint = Muted
                )
            }
            if (expanded) {
                children.forEach { child ->
                    Row(
                        Modifier.fillMaxWidth().padding(start = 64.dp, end = 16.dp, bottom = 8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(child.name, color = Muted, modifier = Modifier.weight(1f))
                        IconButton(onClick = { onDelete(child) }, modifier = Modifier.size(34.dp)) {
                            Icon(
                                Icons.Default.Delete,
                                contentDescription = "删除${child.name}",
                                tint = Muted,
                                modifier = Modifier.size(17.dp)
                            )
                        }
                    }
                }
            }
            HorizontalDivider(color = Divider)
        }
    }
}

@Composable
private fun SectionTitle(text: String) {
    Text(
        text,
        color = Ink,
        fontSize = 15.sp,
        fontWeight = FontWeight.SemiBold,
        modifier = Modifier.padding(bottom = 8.dp)
    )
}

@Composable
private fun EmptyState(text: String, modifier: Modifier = Modifier) {
    Surface(
        color = Color(0xFFF0F2F4),
        shape = RoundedCornerShape(8.dp),
        modifier = modifier.fillMaxWidth()
    ) {
        Text(text, color = Muted, modifier = Modifier.padding(16.dp))
    }
}

@Composable
fun MoneyBookTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = androidx.compose.material3.lightColorScheme(
            primary = Positive,
            onPrimary = Color.White,
            secondary = Expense,
            tertiary = Warning,
            background = AppBackground,
            surface = AppSurface,
            onSurface = Ink,
            outline = Divider
        ),
        typography = androidx.compose.material3.Typography(),
        content = content
    )
}

private fun monthTrend(state: MoneyBookUiState, days: Int): List<DailySpend> {
    val endDate = defaultSelectedDate(state.selectedMonth)
    return state.dailySpending.filter { !it.date.isAfter(endDate) }.takeLast(days)
}

private fun defaultSelectedDate(month: YearMonth): LocalDate =
    if (month == YearMonth.now()) LocalDate.now() else month.atEndOfMonth()

private fun parentFor(
    categoryName: String?,
    categories: List<CategoryEntity>,
    type: String
): String {
    val category = categories.firstOrNull { it.type == type && it.name == categoryName }
    return category?.parentName
        ?: category?.name
        ?: categories.firstOrNull { it.type == type && it.parentName == null }?.name
        .orEmpty()
}

private fun signedMoney(transaction: TransactionEntity): String =
    (if (transaction.type == TYPE_EXPENSE) "-" else "+") + formatMoney(transaction.amountCents)

private fun compactCalendarAmount(cents: Long): String =
    if (cents >= 100_000) {
        "${cents / 100_000}k"
    } else {
        val yuan = cents / 100
        "¥$yuan"
    }

private fun weekdayText(date: LocalDate): String = when (date.dayOfWeek) {
    DayOfWeek.MONDAY -> "周一"
    DayOfWeek.TUESDAY -> "周二"
    DayOfWeek.WEDNESDAY -> "周三"
    DayOfWeek.THURSDAY -> "周四"
    DayOfWeek.FRIDAY -> "周五"
    DayOfWeek.SATURDAY -> "周六"
    DayOfWeek.SUNDAY -> "周日"
}

private fun categoryImage(parent: String): ImageVector = when (parent) {
    "餐饮" -> Icons.Default.Restaurant
    "交通" -> Icons.Default.DirectionsBus
    "购物" -> Icons.Default.ShoppingBag
    "住房" -> Icons.Default.Home
    "娱乐" -> Icons.Default.SportsEsports
    "学习" -> Icons.Default.School
    "医疗" -> Icons.Default.LocalHospital
    "人情" -> Icons.Default.CardGiftcard
    "旅行" -> Icons.Default.Flight
    "工资", "生活费", "兼职", "奖金", "理财", "其他收入" -> Icons.Default.Payments
    else -> Icons.Default.MoreHoriz
}
