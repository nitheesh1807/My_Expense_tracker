package nith.daily.myexpensetracker.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ShowChart
import androidx.compose.material.icons.automirrored.filled.TrendingUp
import androidx.compose.material.icons.filled.AccountBalanceWallet
import androidx.compose.material.icons.filled.ArrowForward
import androidx.compose.material.icons.filled.Autorenew
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.Category
import androidx.compose.material.icons.filled.Receipt
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.TabRowDefaults
import androidx.compose.material3.TabRowDefaults.tabIndicatorOffset
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import nith.daily.myexpensetracker.data.model.Expense
import nith.daily.myexpensetracker.data.model.ExpenseCategory
import nith.daily.myexpensetracker.ui.Utils.currencyCodeRegion
import nith.daily.myexpensetracker.ui.state.ExpenseUiState
import nith.daily.myexpensetracker.ui.state.FilterPeriod
import java.text.NumberFormat
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

@Composable
fun AnalyticsScreen(
    uiState: ExpenseUiState,
    modifier: Modifier = Modifier
) {
    val currencyFormat = remember { NumberFormat.getCurrencyInstance(currencyCodeRegion) }
    var selectedAnalyticsPeriod by remember { mutableStateOf(FilterPeriod.WEEKLY) }

    // Filter expenses based on selected analytics period (Weekly vs Monthly)
    val now = System.currentTimeMillis()
    val periodExpenses = remember(uiState.expenses, selectedAnalyticsPeriod) {
        uiState.expenses.filter { expense ->
            val daysDiff = (now - expense.date) / (1000L * 60 * 60 * 24)
            when (selectedAnalyticsPeriod) {
                FilterPeriod.WEEKLY -> daysDiff < 7
                FilterPeriod.MONTHLY -> daysDiff < 30
                FilterPeriod.ALL -> true
            }
        }
    }

    val totalPeriodSpend = periodExpenses.sumOf { it.amount }

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Tab / Selector for "Weekly Basis" vs "Monthly Basis"
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(
                containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)
            )
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(6.dp),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                listOf(FilterPeriod.WEEKLY, FilterPeriod.MONTHLY).forEach { period ->
                    val isSelected = selectedAnalyticsPeriod == period
                    Surface(
                        onClick = { selectedAnalyticsPeriod = period },
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(12.dp),
                        color = if (isSelected) MaterialTheme.colorScheme.primary else Color.Transparent,
                        contentColor = if (isSelected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurfaceVariant
                    ) {
                        Row(
                            modifier = Modifier.padding(vertical = 10.dp),
                            horizontalArrangement = Arrangement.Center,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Default.CalendarMonth,
                                contentDescription = period.label,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = "${period.label} Basis",
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium
                            )
                        }
                    }
                }
            }
        }

        // Section 1: Spending Trend Bar Chart (Canvas with Tooltips)
        SpendingTrendBarChartCard(
            period = selectedAnalyticsPeriod,
            expenses = periodExpenses,
            currencyFormat = currencyFormat
        )

        // Section 2: Category Spending Distribution Donut Chart & Breakdown Progress Bars
        CategoryDistributionDonutCard(
            expenses = periodExpenses,
            totalSpend = totalPeriodSpend,
            currencyFormat = currencyFormat
        )

        // Monthly Product Usage Breakdown Card (Collapsible & Scrollable Dropdown)
        MonthlyProductUsageCard(
            expenses = uiState.expenses
        )

        // Section 3: Summary Statistics Cards Grid
        SummaryStatisticsSection(
            uiState = uiState,
            period = selectedAnalyticsPeriod,
            periodExpenses = periodExpenses,
            currencyFormat = currencyFormat
        )

        Spacer(modifier = Modifier.height(16.dp))
    }
}

data class BarData(
    val label: String,
    val amount: Double,
    val dateString: String
)

@Composable
fun SpendingTrendBarChartCard(
    period: FilterPeriod,
    expenses: List<Expense>,
    currencyFormat: NumberFormat
) {
    var selectedBarIndex by remember { mutableIntStateOf(-1) }

    // Generate bar chart data points
    val barDataList = remember(period, expenses) {
        val calendar = Calendar.getInstance()
        val now = System.currentTimeMillis()
        val dayFormat = SimpleDateFormat("EEE", currencyCodeRegion)
        val fullDateFormat = SimpleDateFormat("MMM dd", currencyCodeRegion)

        if (period == FilterPeriod.WEEKLY) {
            // Past 7 Days
            (6 downTo 0).map { dayOffset ->
                val cal = Calendar.getInstance().apply {
                    timeInMillis = now - (dayOffset * 24 * 60 * 60 * 1000L)
                }
                val startOfDay = cal.apply {
                    set(Calendar.HOUR_OF_DAY, 0)
                    set(Calendar.MINUTE, 0)
                    set(Calendar.SECOND, 0)
                    set(Calendar.MILLISECOND, 0)
                }.timeInMillis

                val endOfDay = startOfDay + (24 * 60 * 60 * 1000L) - 1

                val dayTotal = expenses.filter { it.date in startOfDay..endOfDay }.sumOf { it.amount }
                BarData(
                    label = dayFormat.format(Date(startOfDay)),
                    amount = dayTotal,
                    dateString = fullDateFormat.format(Date(startOfDay))
                )
            }
        } else {
            // Monthly: 4 Weeks breakdown
            (3 downTo 0).map { weekOffset ->
                val weekStartMs = now - ((weekOffset + 1) * 7 * 24 * 60 * 60 * 1000L)
                val weekEndMs = now - (weekOffset * 7 * 24 * 60 * 60 * 1000L)

                val weekTotal = expenses.filter { it.date in weekStartMs..weekEndMs }.sumOf { it.amount }
                val startLabel = fullDateFormat.format(Date(weekStartMs))
                val endLabel = fullDateFormat.format(Date(weekEndMs))

                BarData(
                    label = "W${4 - weekOffset}",
                    amount = weekTotal,
                    dateString = "$startLabel - $endLabel"
                )
            }
        }
    }

    val maxAmount = remember(barDataList) {
        val max = barDataList.maxOfOrNull { it.amount } ?: 1.0
        if (max == 0.0) 100.0 else max
    }

    val selectedBar = if (selectedBarIndex in barDataList.indices) barDataList[selectedBarIndex] else null

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f)
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
        Column(
            modifier = Modifier.padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.TrendingUp,
                        contentDescription = "Spending Trend",
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(22.dp)
                    )
                    Text(
                        text = if (period == FilterPeriod.WEEKLY) "Daily Spending Trend" else "Weekly Spending Trend",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                }

                Text(
                    text = "Tap bar for details",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            // Floating Tooltip readout for selected bar
            if (selectedBar != null) {
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = MaterialTheme.colorScheme.primaryContainer,
                    contentColor = MaterialTheme.colorScheme.onPrimaryContainer,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 12.dp, vertical = 6.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "${selectedBar.dateString} (${selectedBar.label})",
                            style = MaterialTheme.typography.bodySmall,
                            fontWeight = FontWeight.Medium
                        )
                        Text(
                            text = currencyFormat.format(selectedBar.amount),
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            } else {
                Spacer(modifier = Modifier.height(26.dp))
            }

            // Canvas Bar Chart
            val barColor = MaterialTheme.colorScheme.primary
            val selectedBarColor = MaterialTheme.colorScheme.tertiary
            val gridColor = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f)
            val onSurfaceVariant = MaterialTheme.colorScheme.onSurfaceVariant

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(180.dp)
            ) {
                Canvas(
                    modifier = Modifier
                        .fillMaxSize()
                        .pointerInput(barDataList) {
                            detectTapGestures { tapOffset ->
                                val widthPerBar = size.width / barDataList.size
                                val clickedIndex = (tapOffset.x / widthPerBar).toInt()
                                if (clickedIndex in barDataList.indices) {
                                    selectedBarIndex = if (selectedBarIndex == clickedIndex) -1 else clickedIndex
                                }
                            }
                        }
                ) {
                    val canvasWidth = size.width
                    val canvasHeight = size.height - 30.dp.toPx() // space for bottom labels
                    val barCount = barDataList.size
                    val totalBarSpace = canvasWidth / barCount
                    val barWidth = (totalBarSpace * 0.55f).coerceAtMost(36.dp.toPx())

                    // Draw 3 horizontal grid line guides
                    val gridSteps = 3
                    for (i in 0..gridSteps) {
                        val y = canvasHeight * (i.toFloat() / gridSteps)
                        drawLine(
                            color = gridColor,
                            start = Offset(0f, y),
                            end = Offset(canvasWidth, y),
                            strokeWidth = 1.dp.toPx()
                        )
                    }

                    // Draw Bars
                    barDataList.forEachIndexed { index, bar ->
                        val barCenterX = (index * totalBarSpace) + (totalBarSpace / 2f)
                        val barLeft = barCenterX - (barWidth / 2f)

                        val heightRatio = (bar.amount / maxAmount).toFloat().coerceIn(0.05f, 1.0f)
                        val barHeight = canvasHeight * heightRatio
                        val barTop = canvasHeight - barHeight

                        val isSelected = index == selectedBarIndex

                        // Bar background track
                        drawRoundRect(
                            color = gridColor.copy(alpha = 0.25f),
                            topLeft = Offset(barLeft, 0f),
                            size = Size(barWidth, canvasHeight),
                            cornerRadius = CornerRadius(8.dp.toPx(), 8.dp.toPx())
                        )

                        // Filled Bar
                        drawRoundRect(
                            color = if (isSelected) selectedBarColor else barColor,
                            topLeft = Offset(barLeft, barTop),
                            size = Size(barWidth, barHeight),
                            cornerRadius = CornerRadius(8.dp.toPx(), 8.dp.toPx())
                        )
                    }
                }

                // X-Axis Labels Row below Canvas
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .align(Alignment.BottomCenter)
                        .height(24.dp),
                    horizontalArrangement = Arrangement.SpaceAround,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    barDataList.forEachIndexed { index, bar ->
                        val isSelected = index == selectedBarIndex
                        Text(
                            text = bar.label,
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
                            color = if (isSelected) MaterialTheme.colorScheme.tertiary else onSurfaceVariant,
                            textAlign = TextAlign.Center,
                            modifier = Modifier.clickable {
                                selectedBarIndex = if (selectedBarIndex == index) -1 else index
                            }
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun CategoryDistributionDonutCard(
    expenses: List<Expense>,
    totalSpend: Double,
    currencyFormat: NumberFormat
) {
    val categoryTotals = remember(expenses) {
        ExpenseCategory.entries.map { category ->
            val catSum = expenses.filter { it.category == category }.sumOf { it.amount }
            category to catSum
        }.filter { it.second > 0 }.sortedByDescending { it.second }
    }

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f)
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
        Column(
            modifier = Modifier.padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.Category,
                    contentDescription = "Category Distribution",
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(22.dp)
                )
                Text(
                    text = "Category Breakdown",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
            }

            if (categoryTotals.isEmpty() || totalSpend <= 0) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(24.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "No expenses recorded in this period",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            } else {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    // Donut Chart Canvas
                    Box(
                        modifier = Modifier
                            .size(140.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Canvas(modifier = Modifier.fillMaxSize()) {
                            val strokeWidth = 18.dp.toPx()
                            val diameter = size.minDimension - strokeWidth
                            val topLeft = Offset((size.width - diameter) / 2, (size.height - diameter) / 2)
                            val arcSize = Size(diameter, diameter)

                            var startAngle = -90f

                            categoryTotals.forEach { (category, catAmount) ->
                                val sweepAngle = (catAmount / totalSpend).toFloat() * 360f
                                drawArc(
                                    color = category.color,
                                    startAngle = startAngle,
                                    sweepAngle = sweepAngle - 2f, // gap between segments
                                    useCenter = false,
                                    topLeft = topLeft,
                                    size = arcSize,
                                    style = Stroke(width = strokeWidth, cap = StrokeCap.Round)
                                )
                                startAngle += sweepAngle
                            }
                        }

                        // Donut Center Total Text
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text(
                                text = "Total",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Text(
                                text = currencyFormat.format(totalSpend),
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurface,
                                maxLines = 1
                            )
                        }
                    }

                    // Progress Bars / Legend List for Categories
                    Column(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        categoryTotals.take(5).forEach { (category, catAmount) ->
                            val percent = (catAmount / totalSpend * 100).toInt()
                            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        Box(
                                            modifier = Modifier
                                                .size(10.dp)
                                                .clip(CircleShape)
                                                .background(category.color)
                                        )
                                        Text(
                                            text = category.displayName,
                                            style = MaterialTheme.typography.bodySmall,
                                            fontWeight = FontWeight.SemiBold
                                        )
                                    }
                                    Text(
                                        text = "${currencyFormat.format(catAmount)} ($percent%)",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }

                                LinearProgressIndicator(
                                    progress = { (catAmount / totalSpend).toFloat() },
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(6.dp)
                                        .clip(CircleShape),
                                    color = category.color,
                                    trackColor = category.color.copy(alpha = 0.2f)
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun SummaryStatisticsSection(
    uiState: ExpenseUiState,
    period: FilterPeriod,
    periodExpenses: List<Expense>,
    currencyFormat: NumberFormat
) {
    val totalPeriodSpend = periodExpenses.sumOf { it.amount }

    // 1. Average Daily Expense
    val daysCount = if (period == FilterPeriod.WEEKLY) 7 else 30
    val avgDaily = totalPeriodSpend / daysCount

    // 2. Highest Spending Category
    val highestCatPair = remember(periodExpenses) {
        if (periodExpenses.isEmpty()) null
        else {
            periodExpenses.groupBy { it.category }
                .mapValues { entry -> entry.value.sumOf { it.amount } }
                .maxByOrNull { it.value }
                ?.let { Pair(it.key, it.value) }
        }
    }

    // 3. Total Grocery GST Paid
    val groceryGstPaid = remember(periodExpenses) {
        periodExpenses.filter { it.isGrocery || it.category == ExpenseCategory.GROCERIES }
            .sumOf { exp ->
                if (exp.groceryItems.isNotEmpty()) {
                    exp.groceryItems.sumOf { it.gstAmount }
                } else {
                    exp.amount * (5.0 / 105.0)
                }
            }
    }

    // 4. Pending Auto-Pay / Due Balances Summary
    val pendingAutoPayCount = uiState.autoPays.count { !it.isPaid }
    val pendingAutoPayTotal = uiState.totalPendingAutoPayAmount
    val totalPendingDues = uiState.totalPendingDues

    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Text(
            text = "Financial Key Metrics",
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold
        )

        // 2x2 Grid of Stat Cards
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Stat 1: Average Daily Expense
            StatCard(
                title = "Avg Daily Spend",
                subtitle = "Per day over $daysCount days",
                value = currencyFormat.format(avgDaily),
                icon = Icons.AutoMirrored.Filled.ShowChart,
                iconColor = MaterialTheme.colorScheme.primary,
                backgroundColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.4f),
                modifier = Modifier.weight(1f)
            )

            // Stat 2: Highest Spending Category
            StatCard(
                title = "Top Category",
                subtitle = highestCatPair?.first?.displayName ?: "N/A",
                value = if (highestCatPair != null) currencyFormat.format(highestCatPair.second) else "$0.00",
                icon = highestCatPair?.first?.icon ?: Icons.Default.Category,
                iconColor = highestCatPair?.first?.color ?: MaterialTheme.colorScheme.secondary,
                backgroundColor = (highestCatPair?.first?.color ?: MaterialTheme.colorScheme.secondary).copy(alpha = 0.15f),
                modifier = Modifier.weight(1f)
            )
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Stat 3: Total Grocery GST Paid
            StatCard(
                title = "Grocery GST Paid",
                subtitle = "Itemized GST tax sum",
                value = currencyFormat.format(groceryGstPaid),
                icon = Icons.Default.Receipt,
                iconColor = ExpenseCategory.GROCERIES.color,
                backgroundColor = ExpenseCategory.GROCERIES.color.copy(alpha = 0.15f),
                modifier = Modifier.weight(1f)
            )

            // Stat 4: Pending Auto-Pay & Dues Summary
            StatCard(
                title = "Pending Dues",
                subtitle = "$pendingAutoPayCount bills due",
                value = currencyFormat.format(totalPendingDues),
                icon = Icons.Default.Autorenew,
                iconColor = MaterialTheme.colorScheme.error,
                backgroundColor = MaterialTheme.colorScheme.errorContainer.copy(alpha = 0.4f),
                modifier = Modifier.weight(1f)
            )
        }
    }
}

@Composable
fun StatCard(
    title: String,
    subtitle: String,
    value: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    iconColor: Color,
    backgroundColor: Color,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier,
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = backgroundColor)
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(36.dp)
                        .clip(CircleShape)
                        .background(iconColor.copy(alpha = 0.2f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = icon,
                        contentDescription = title,
                        tint = iconColor,
                        modifier = Modifier.size(20.dp)
                    )
                }

                Text(
                    text = title,
                    style = MaterialTheme.typography.labelSmall,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            Column {
                Text(
                    text = value,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.ExtraBold,
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 1
                )
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.8f),
                    maxLines = 1
                )
            }
        }
    }
}
