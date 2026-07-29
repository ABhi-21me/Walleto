package com.walleto.app.ui.screens

import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.automirrored.filled.TrendingDown
import androidx.compose.material.icons.automirrored.filled.TrendingUp
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material.icons.filled.FileDownload
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.PieChart
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.walleto.app.data.local.AppDatabase
import com.walleto.app.data.repository.WalletoRepository
import com.walleto.app.domain.CsvExporter

// Centralized colors
val PrimaryGreen = Color(0xFF008F32)
val BrightGreen = Color(0xFF00A43B)
val ScreenBackground = Color(0xFFFAFAF8)
val SecondaryText = Color(0xFF263457)

@Composable
fun StatisticsYearScreen(
    onAdd: () -> Unit = {}
) {
    val context = LocalContext.current
    val repository = remember {
        val db = AppDatabase.getDatabase(context)
        WalletoRepository(db.transactionDao(), db.userDao(), db.goalDao())
    }
    val viewModel: StatisticsViewModel = viewModel(factory = StatisticsViewModel.Factory(repository))
    val state by viewModel.uiState.collectAsState()

    val exportLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.CreateDocument("text/csv"),
        onResult = { uri ->
            if (uri != null) {
                val success = CsvExporter.writeCsvToUri(context, uri, state.allTransactions)
                val msg = if (success) "Report exported successfully!" else "Export failed"
                Toast.makeText(context, msg, Toast.LENGTH_SHORT).show()
            }
        }
    )

    Scaffold(
        containerColor = ScreenBackground,
        floatingActionButton = {
            FloatingActionButton(
                onClick = onAdd,
                modifier = Modifier.size(64.dp),
                shape = CircleShape,
                containerColor = BrightGreen,
                contentColor = Color.White
            ) {
                Icon(
                    Icons.Default.Add,
                    contentDescription = "Add Expense",
                    modifier = Modifier.size(34.dp)
                )
            }
        }
    ) { padding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding),
            contentPadding = PaddingValues(
                start = 16.dp,
                end = 16.dp,
                bottom = 100.dp
            )
        ) {
            // 1. Header with Export button (no back button on tab)
            item {
                StatisticsHeader(
                    onExport = {
                        exportLauncher.launch("Walleto_Report_${System.currentTimeMillis()}.csv")
                    }
                )
            }

            // 2. Period Selector (Week / Month / Year)
            item {
                Spacer(Modifier.height(14.dp))
                PeriodSelector(
                    selectedPeriod = state.selectedPeriod,
                    onPeriodSelected = { viewModel.selectPeriod(it) }
                )
            }

            // 3. Year Selector Dropdown (visible on all tabs)
            item {
                Spacer(Modifier.height(20.dp))
                YearSelector(
                    selectedYear = state.selectedYear,
                    availableYears = state.availableYears,
                    onYearSelected = { viewModel.selectYear(it) }
                )
            }

            // 3.5 Period Navigator (prev/next arrows for Week & Month tabs)
            if (state.selectedPeriod != TimePeriod.YEAR) {
                item {
                    Spacer(Modifier.height(14.dp))
                    PeriodNavigator(
                        label = state.periodTitleLabel,
                        onPrevious = { viewModel.previousPeriod() },
                        onNext = { viewModel.nextPeriod() }
                    )
                }
            }

            // 4. Category Breakdown Cards Carousel
            item {
                Spacer(Modifier.height(22.dp))
                CategorySection(categories = state.categorySummaries)
            }

            // 5. Spending Trend Chart & Summary Cards
            item {
                Spacer(Modifier.height(16.dp))
                YearSpendingTrendCard(state = state)
            }

            // 6. On Repeat Section
            item {
                Spacer(Modifier.height(26.dp))
                OnRepeatSection(recurringBills = state.recurringBills)
            }
        }
    }
}

@Composable
fun StatisticsHeader(
    onExport: () -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(56.dp)
    ) {
        Text(
            text = "Statistics",
            modifier = Modifier.align(Alignment.Center),
            fontSize = 24.sp,
            fontWeight = FontWeight.Bold,
            color = Color.Black
        )

        IconButton(
            onClick = onExport,
            modifier = Modifier
                .align(Alignment.CenterEnd)
                .clip(CircleShape)
                .background(Color(0xFFE2F6E6))
        ) {
            Icon(
                Icons.Default.FileDownload,
                contentDescription = "Export Report",
                tint = PrimaryGreen
            )
        }
    }
}

@Composable
fun PeriodSelector(
    selectedPeriod: TimePeriod,
    onPeriodSelected: (TimePeriod) -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(52.dp)
            .background(
                Color(0xFFF3F3F3),
                RoundedCornerShape(26.dp)
            )
            .padding(4.dp)
    ) {
        TimePeriod.values().forEach { period ->
            val active = selectedPeriod == period

            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxHeight()
                    .clip(RoundedCornerShape(22.dp))
                    .background(
                        if (active) PrimaryGreen else Color.Transparent
                    )
                    .clickable { onPeriodSelected(period) },
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = period.name.lowercase().replaceFirstChar { it.uppercase() },
                    fontSize = 15.sp,
                    fontWeight = if (active) FontWeight.Bold else FontWeight.SemiBold,
                    color = if (active) Color.White else Color.Black
                )
            }
        }
    }
}

@Composable
fun YearSelector(
    selectedYear: Int,
    availableYears: List<Int>,
    onYearSelected: (Int) -> Unit
) {
    var expanded by remember { mutableStateOf(false) }

    Box(
        modifier = Modifier.fillMaxWidth(),
        contentAlignment = Alignment.Center
    ) {
        Row(
            modifier = Modifier
                .width(180.dp)
                .height(48.dp)
                .shadow(2.dp, RoundedCornerShape(24.dp))
                .background(Color.White, RoundedCornerShape(24.dp))
                .clickable { expanded = true }
                .padding(horizontal = 18.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                Icons.Default.DateRange,
                contentDescription = null,
                tint = PrimaryGreen,
                modifier = Modifier.size(20.dp)
            )

            Spacer(Modifier.width(16.dp))

            Text(
                text = "$selectedYear",
                fontSize = 16.sp,
                fontWeight = FontWeight.SemiBold,
                color = Color.Black
            )

            Spacer(Modifier.weight(1f))

            Icon(
                Icons.Default.KeyboardArrowDown,
                contentDescription = null,
                tint = Color(0xFF172554)
            )
        }

        DropdownMenu(
            expanded = expanded,
            onDismissRequest = { expanded = false }
        ) {
            availableYears.forEach { yr ->
                DropdownMenuItem(
                    text = { Text("$yr", fontWeight = if (yr == selectedYear) FontWeight.Bold else FontWeight.Normal) },
                    onClick = {
                        onYearSelected(yr)
                        expanded = false
                    }
                )
            }
        }
    }
}

@Composable
fun PeriodNavigator(
    label: String,
    onPrevious: () -> Unit,
    onNext: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(44.dp)
            .background(Color(0xFFF3F3F3), RoundedCornerShape(22.dp))
            .padding(horizontal = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        IconButton(onClick = onPrevious, modifier = Modifier.size(36.dp)) {
            Icon(
                Icons.AutoMirrored.Filled.KeyboardArrowLeft,
                contentDescription = "Previous period",
                tint = PrimaryGreen
            )
        }

        Text(
            text = label.removePrefix("Total Spent ").removePrefix("in "),
            fontSize = 14.sp,
            fontWeight = FontWeight.SemiBold,
            color = Color.Black
        )

        IconButton(onClick = onNext, modifier = Modifier.size(36.dp)) {
            Icon(
                Icons.AutoMirrored.Filled.KeyboardArrowRight,
                contentDescription = "Next period",
                tint = PrimaryGreen
            )
        }
    }
}

@Composable
fun CategorySection(categories: List<CategorySummary>) {
    Column {
        if (categories.isEmpty()) {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White)
            ) {
                Text(
                    text = "No category spending for this period.",
                    fontSize = 13.sp,
                    color = SecondaryText,
                    modifier = Modifier.padding(16.dp)
                )
            }
        } else {
            val scrollState = rememberScrollState()
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(scrollState),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                categories.forEach { cat ->
                    YearCategoryCard(category = cat, modifier = Modifier.width(125.dp))
                }
            }

            Spacer(Modifier.height(16.dp))

            // Carousel Page Indicator
            val itemsPerPage = 3
            val pageCount = (categories.size + itemsPerPage - 1) / itemsPerPage
            val currentPage = if (scrollState.maxValue > 0) {
                (scrollState.value.toFloat() / scrollState.maxValue * (pageCount - 1)).toInt().coerceIn(0, pageCount - 1)
            } else 0

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.Center
            ) {
                repeat(pageCount.coerceAtMost(6)) { index ->
                    Box(
                        modifier = Modifier
                            .padding(horizontal = 4.dp)
                            .size(8.dp)
                            .clip(CircleShape)
                            .background(if (index == currentPage) PrimaryGreen else Color(0xFFDEDEDE))
                    )
                }
            }
        }
    }
}

@Composable
fun YearCategoryCard(
    category: CategorySummary,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier.height(150.dp),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(3.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 10.dp, vertical = 14.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Box(
                modifier = Modifier
                    .size(52.dp)
                    .background(Color(0xFFE2F6E6), CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Text(category.iconEmoji, fontSize = 24.sp)
            }

            Spacer(Modifier.height(8.dp))

            Text(
                category.category,
                fontSize = 13.sp,
                fontWeight = FontWeight.SemiBold,
                color = Color.Black,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )

            Spacer(Modifier.height(4.dp))

            Text(
                "₹${category.totalAmount.toInt()}",
                fontSize = 15.sp,
                fontWeight = FontWeight.Bold,
                color = PrimaryGreen,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
fun YearSpendingTrendCard(state: StatisticsUiState) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(3.dp)
    ) {
        Column(modifier = Modifier.padding(18.dp)) {
            Text(
                "Spending Trend",
                fontSize = 19.sp,
                fontWeight = FontWeight.Bold,
                color = Color.Black
            )

            Spacer(Modifier.height(12.dp))

            Text(
                state.periodTitleLabel,
                fontSize = 13.sp,
                color = SecondaryText
            )

            Spacer(Modifier.height(2.dp))

            Text(
                "₹${state.totalSpent.toInt()}",
                fontSize = 22.sp,
                fontWeight = FontWeight.Bold,
                color = PrimaryGreen
            )

            Spacer(Modifier.height(16.dp))

            // Scrollable Line Chart for spacious data point rendering
            val chartScrollState = rememberScrollState()
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(220.dp)
            ) {
                YearLineChart(
                    data = state.chartPoints,
                    scrollState = chartScrollState,
                    modifier = Modifier.fillMaxSize()
                )
            }

            Spacer(Modifier.height(18.dp))

            // 3 Summary Cards (Highest, Lowest, Average)
            StatSummaryCardsRow(
                highest = state.highestMetric,
                lowest = state.lowestMetric,
                average = state.averageMetric
            )
        }
    }
}

@Composable
fun YearLineChart(
    data: List<ChartPointData>,
    scrollState: androidx.compose.foundation.ScrollState,
    modifier: Modifier = Modifier
) {
    val textMeasurer = rememberTextMeasurer()
    val pointSpacingPx = 54.dp

    Row(
        modifier = modifier.horizontalScroll(scrollState)
    ) {
        val totalWidth = (pointSpacingPx * data.size.coerceAtLeast(6)).coerceAtLeast(320.dp)

        Canvas(
            modifier = Modifier
                .width(totalWidth)
                .fillMaxHeight()
        ) {
            if (data.isEmpty()) return@Canvas

            val chartTop = 32.dp.toPx()
            val chartBottom = size.height - 30.dp.toPx()
            val chartHeight = chartBottom - chartTop

            val leftMargin = 28.dp.toPx()
            val rightMargin = 28.dp.toPx()
            val availableWidth = size.width - leftMargin - rightMargin

            val maxVal = (data.maxOfOrNull { it.value } ?: 1.0).coerceAtLeast(100.0).toFloat()
            val minVal = 0f

            val spacing = if (data.size > 1) availableWidth / (data.size - 1) else availableWidth

            val points = data.mapIndexed { idx, item ->
                val x = leftMargin + spacing * idx
                val norm = ((item.value.toFloat() - minVal) / (maxVal - minVal)).coerceIn(0.05f, 1.0f)
                val y = chartBottom - norm * chartHeight
                Offset(x, y)
            }

            // Bottom baseline
            drawLine(
                color = Color(0xFFE2E2E2),
                start = Offset(leftMargin, chartBottom),
                end = Offset(size.width - rightMargin, chartBottom),
                strokeWidth = 1.dp.toPx()
            )

            // Vertical guides
            points.forEach { pt ->
                drawLine(
                    color = Color(0xFFE5EFE6),
                    start = Offset(pt.x, pt.y),
                    end = Offset(pt.x, chartBottom),
                    strokeWidth = 1.dp.toPx(),
                    pathEffect = PathEffect.dashPathEffect(floatArrayOf(5f, 5f))
                )
            }

            // Smooth area gradient
            val areaPath = Path().apply {
                moveTo(points.first().x, chartBottom)
                lineTo(points.first().x, points.first().y)
                for (i in 0 until points.size - 1) {
                    val p1 = points[i]
                    val p2 = points[i + 1]
                    val cx1 = p1.x + (p2.x - p1.x) / 2f
                    val cx2 = cx1
                    cubicTo(cx1, p1.y, cx2, p2.y, p2.x, p2.y)
                }
                lineTo(points.last().x, chartBottom)
                close()
            }

            drawPath(
                path = areaPath,
                brush = Brush.verticalGradient(
                    colors = listOf(Color(0x3300A23A), Color.Transparent)
                )
            )

            // Smooth curved line
            val linePath = Path().apply {
                moveTo(points.first().x, points.first().y)
                for (i in 0 until points.size - 1) {
                    val p1 = points[i]
                    val p2 = points[i + 1]
                    val cx1 = p1.x + (p2.x - p1.x) / 2f
                    val cx2 = cx1
                    cubicTo(cx1, p1.y, cx2, p2.y, p2.x, p2.y)
                }
            }

            drawPath(
                path = linePath,
                color = Color(0xFF07963B),
                style = Stroke(
                    width = 2.5.dp.toPx(),
                    cap = StrokeCap.Round,
                    join = StrokeJoin.Round
                )
            )

            // Point circles and text labels
            points.forEachIndexed { idx, pt ->
                val item = data[idx]

                // Value Label above point
                val valLayout = textMeasurer.measure(
                    text = item.displayLabel,
                    style = TextStyle(
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFF07963B)
                    )
                )
                drawText(
                    textLayoutResult = valLayout,
                    topLeft = Offset(pt.x - valLayout.size.width / 2f, pt.y - 18.dp.toPx())
                )

                // Circles
                drawCircle(color = Color.White, radius = 6.dp.toPx(), center = pt)
                drawCircle(color = Color(0xFF07963B), radius = 4.dp.toPx(), center = pt)

                // Label below baseline
                val lblLayout = textMeasurer.measure(
                    text = item.label,
                    style = TextStyle(
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Medium,
                        color = SecondaryText
                    )
                )
                drawText(
                    textLayoutResult = lblLayout,
                    topLeft = Offset(pt.x - lblLayout.size.width / 2f, chartBottom + 6.dp.toPx())
                )
            }
        }
    }
}

@Composable
fun StatSummaryCardsRow(
    highest: StatMetricData,
    lowest: StatMetricData,
    average: StatMetricData
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .border(1.dp, Color(0xFFEEEEEE), RoundedCornerShape(18.dp))
            .padding(8.dp),
        horizontalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        SingleStatCard(
            icon = Icons.AutoMirrored.Filled.TrendingUp,
            label = highest.label,
            mainVal = highest.mainValue,
            subVal = highest.secondaryValue,
            bg = Color(0xFFE5F5E7),
            tint = PrimaryGreen,
            modifier = Modifier.weight(1f)
        )

        SingleStatCard(
            icon = Icons.AutoMirrored.Filled.TrendingDown,
            label = lowest.label,
            mainVal = lowest.mainValue,
            subVal = lowest.secondaryValue,
            bg = Color(0xFFFFE5E5),
            tint = Color.Red,
            modifier = Modifier.weight(1f)
        )

        SingleStatCard(
            icon = Icons.Default.PieChart,
            label = average.label,
            mainVal = average.mainValue,
            subVal = average.secondaryValue,
            bg = Color(0xFFE2F0FF),
            tint = Color(0xFF1677E8),
            modifier = Modifier.weight(1f)
        )
    }
}

@Composable
fun SingleStatCard(
    icon: ImageVector,
    label: String,
    mainVal: String,
    subVal: String,
    bg: Color,
    tint: Color,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .background(Color(0xFFFAFAF9), RoundedCornerShape(14.dp))
            .padding(horizontal = 6.dp, vertical = 8.dp),
        horizontalAlignment = Alignment.Start
    ) {
        Box(
            modifier = Modifier
                .size(32.dp)
                .background(bg, CircleShape),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = tint,
                modifier = Modifier.size(16.dp)
            )
        }

        Spacer(Modifier.height(6.dp))

        Text(
            text = label,
            fontSize = 10.sp,
            fontWeight = FontWeight.Medium,
            color = SecondaryText,
            maxLines = 2,
            lineHeight = 12.sp,
            overflow = TextOverflow.Ellipsis
        )

        Spacer(Modifier.height(2.dp))

        Text(
            text = mainVal,
            fontSize = 13.sp,
            fontWeight = FontWeight.Bold,
            color = tint,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )

        Text(
            text = subVal,
            fontSize = 10.sp,
            fontWeight = FontWeight.Normal,
            color = SecondaryText,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@Composable
fun OnRepeatSection(recurringBills: List<RecurringBill>) {
    Column {
        Text(
            "On Repeat",
            fontSize = 19.sp,
            fontWeight = FontWeight.Bold,
            color = Color.Black,
            modifier = Modifier.padding(horizontal = 4.dp)
        )

        Spacer(Modifier.height(12.dp))

        if (recurringBills.isEmpty()) {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White)
            ) {
                Text(
                    text = "No recurring bills detected yet. Repeating monthly expenses will appear here.",
                    fontSize = 13.sp,
                    color = SecondaryText,
                    modifier = Modifier.padding(16.dp)
                )
            }
        } else {
            recurringBills.forEachIndexed { index, item ->
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(72.dp),
                    shape = RoundedCornerShape(18.dp),
                    colors = CardDefaults.cardColors(containerColor = Color.White),
                    elevation = CardDefaults.cardElevation(2.dp)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(horizontal = 14.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(44.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .background(Color(0xFFE2F6E6)),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(text = item.iconEmoji, fontSize = 20.sp)
                        }

                        Spacer(Modifier.width(12.dp))

                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                item.name,
                                fontWeight = FontWeight.Bold,
                                fontSize = 15.sp,
                                color = Color.Black
                            )
                            Text(
                                item.nextDueDate,
                                color = SecondaryText,
                                fontSize = 12.sp
                            )
                        }

                        Text(
                            "₹${item.amount.toInt()}",
                            fontWeight = FontWeight.Bold,
                            fontSize = 15.sp,
                            color = Color.Black
                        )

                        Spacer(Modifier.width(10.dp))

                        Surface(
                            color = Color(0xFFE2F6E6),
                            shape = RoundedCornerShape(50)
                        ) {
                            Text(
                                item.frequency,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                                color = PrimaryGreen,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.SemiBold
                            )
                        }

                        Spacer(Modifier.width(6.dp))

                        Icon(
                            Icons.AutoMirrored.Filled.KeyboardArrowRight,
                            contentDescription = null,
                            tint = SecondaryText,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }

                if (index != recurringBills.lastIndex) {
                    Spacer(Modifier.height(8.dp))
                }
            }
        }
    }
}

