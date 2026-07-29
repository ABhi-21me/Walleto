package com.walleto.app.ui.screens

import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.*
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.FileDownload
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.walleto.app.data.local.AppDatabase
import com.walleto.app.data.repository.WalletoRepository
import com.walleto.app.domain.CsvExporter
import com.walleto.app.ui.theme.*

@Composable
fun StatisticsScreen(
    onNavigateToAdd: () -> Unit = {}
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

    var visible by remember { mutableStateOf(false) }
    LaunchedEffect(Unit) { visible = true }

    Scaffold(
        containerColor = Color.Transparent,
        floatingActionButton = {
            FloatingActionButton(
                onClick = onNavigateToAdd,
                containerColor = PrimaryForestGreen,
                contentColor = SurfaceWhite,
                shape = CircleShape
            ) {
                Icon(Icons.Default.Add, contentDescription = "Add Expense")
            }
        }
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .padding(horizontal = 20.dp),
            contentPadding = PaddingValues(top = 8.dp, bottom = 110.dp),
            verticalArrangement = Arrangement.spacedBy(20.dp)
        ) {
            // Header Row: "Statistics" + Export icon
            item {
                AnimatedVisibility(
                    visible = visible,
                    enter = fadeIn(tween(400)) + slideInVertically(tween(400)) { -30 }
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Statistics",
                            fontFamily = PoppinsFontFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 24.sp,
                            color = TextPrimary
                        )

                        IconButton(
                            onClick = { exportLauncher.launch("Walleto_Report_${System.currentTimeMillis()}.csv") },
                            modifier = Modifier
                                .clip(CircleShape)
                                .background(SurfaceTintGreen)
                        ) {
                            Icon(
                                imageVector = Icons.Default.FileDownload,
                                contentDescription = "Export Report",
                                tint = PrimaryForestGreen
                            )
                        }
                    }
                }
            }

            // Segmented Control: Week / Month / Year
            item {
                AnimatedVisibility(
                    visible = visible,
                    enter = fadeIn(tween(500, delayMillis = 100)) + slideInVertically(tween(500, delayMillis = 100)) { 40 }
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(20.dp))
                            .background(SurfaceWhite)
                            .padding(4.dp),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        listOf(
                            TimePeriod.WEEK to "Week",
                            TimePeriod.MONTH to "Month",
                            TimePeriod.YEAR to "Year"
                        ).forEach { (period, label) ->
                            val isSelected = state.selectedPeriod == period
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .clip(RoundedCornerShape(16.dp))
                                    .background(if (isSelected) PrimaryForestGreen else Color.Transparent)
                                    .clickable { viewModel.selectPeriod(period) }
                                    .padding(vertical = 10.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = label,
                                    fontFamily = InterFontFamily,
                                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                                    fontSize = 14.sp,
                                    color = if (isSelected) SurfaceWhite else TextSecondary
                                )
                            }
                        }
                    }
                }
            }

            // Horizontal Category Summary Carousel
            item {
                AnimatedVisibility(
                    visible = visible,
                    enter = fadeIn(tween(500, delayMillis = 200)) + slideInVertically(tween(500, delayMillis = 200)) { 60 }
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text(
                            text = "Category Breakdown",
                            fontFamily = PoppinsFontFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 16.sp,
                            color = TextPrimary
                        )

                        if (state.categorySummaries.isEmpty()) {
                            Card(
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(20.dp),
                                colors = CardDefaults.cardColors(containerColor = SurfaceWhite)
                            ) {
                                Text(
                                    text = "No category data recorded for this period.",
                                    fontFamily = InterFontFamily,
                                    fontSize = 13.sp,
                                    color = TextSecondary,
                                    modifier = Modifier.padding(20.dp)
                                )
                            }
                        } else {
                            val scrollState = rememberScrollState()
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .horizontalScroll(scrollState),
                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                state.categorySummaries.forEach { cat ->
                                    Card(
                                        modifier = Modifier.width(140.dp),
                                        shape = RoundedCornerShape(20.dp),
                                        colors = CardDefaults.cardColors(containerColor = SurfaceWhite)
                                    ) {
                                        Column(
                                            modifier = Modifier.padding(16.dp),
                                            horizontalAlignment = Alignment.Start
                                        ) {
                                            Box(
                                                modifier = Modifier
                                                    .size(44.dp)
                                                    .clip(CircleShape)
                                                    .background(SurfaceTintGreen),
                                                contentAlignment = Alignment.Center
                                            ) {
                                                Text(text = cat.iconEmoji, fontSize = 22.sp)
                                            }
                                            Spacer(modifier = Modifier.height(12.dp))
                                            Text(
                                                text = cat.category,
                                                fontFamily = InterFontFamily,
                                                fontWeight = FontWeight.Medium,
                                                fontSize = 13.sp,
                                                color = TextSecondary,
                                                maxLines = 1
                                            )
                                            Spacer(modifier = Modifier.height(4.dp))
                                            Text(
                                                text = "₹${cat.totalAmount.toInt()}",
                                                fontFamily = PoppinsFontFamily,
                                                fontWeight = FontWeight.Bold,
                                                fontSize = 18.sp,
                                                color = PrimaryForestGreen
                                            )
                                        }
                                    }
                                }
                            }

                            // Dot Indicator Carousel indicator
                            val itemsPerPage = 2
                            val pageCount = (state.categorySummaries.size + itemsPerPage - 1) / itemsPerPage
                            val currentPage = if (scrollState.maxValue > 0) {
                                (scrollState.value.toFloat() / scrollState.maxValue * (pageCount - 1)).toInt().coerceIn(0, pageCount - 1)
                            } else 0

                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(top = 4.dp),
                                horizontalArrangement = Arrangement.Center
                            ) {
                                repeat(pageCount.coerceAtMost(6)) { index ->
                                    Box(
                                        modifier = Modifier
                                            .padding(horizontal = 3.dp)
                                            .size(6.dp)
                                            .clip(CircleShape)
                                            .background(if (index == currentPage) PrimaryForestGreen else TextSecondary.copy(alpha = 0.3f))
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // "Spending Trend" Card: Vertical Bar Chart
            item {
                AnimatedVisibility(
                    visible = visible,
                    enter = fadeIn(tween(500, delayMillis = 300)) + slideInVertically(tween(500, delayMillis = 300)) { 80 }
                ) {
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(24.dp),
                        colors = CardDefaults.cardColors(containerColor = SurfaceWhite)
                    ) {
                        Column(modifier = Modifier.padding(20.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "Spending Trend",
                                    fontFamily = PoppinsFontFamily,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 16.sp,
                                    color = TextPrimary
                                )
                                Text(
                                    text = "Total: ₹${state.totalSpent.toInt()}",
                                    fontFamily = InterFontFamily,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 13.sp,
                                    color = PrimaryForestGreen
                                )
                            }

                            Spacer(modifier = Modifier.height(20.dp))

                            val maxAmount = remember(state.chartPoints) {
                                (state.chartPoints.maxOfOrNull { it.value } ?: 1.0).coerceAtLeast(100.0)
                            }
                            val chartScrollState = rememberScrollState()

                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(190.dp)
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxSize()
                                        .horizontalScroll(chartScrollState),
                                    horizontalArrangement = Arrangement.spacedBy(16.dp),
                                    verticalAlignment = Alignment.Bottom
                                ) {
                                    state.chartPoints.forEach { bar ->
                                        val targetFraction = (bar.value / maxAmount).toFloat().coerceIn(0.0f, 1.0f)
                                        val animFraction by animateFloatAsState(
                                            targetValue = targetFraction,
                                            animationSpec = tween(durationMillis = 600),
                                            label = "BarHeightAnim"
                                        )

                                        Column(
                                            horizontalAlignment = Alignment.CenterHorizontally,
                                            modifier = Modifier.width(42.dp)
                                        ) {
                                            // Value label directly above each bar
                                            Text(
                                                text = "₹${bar.value.toInt()}",
                                                fontFamily = InterFontFamily,
                                                fontSize = 10.sp,
                                                fontWeight = FontWeight.Bold,
                                                color = if (bar.value > 0) PrimaryForestGreen else TextSecondary.copy(alpha = 0.6f),
                                                maxLines = 1
                                            )
                                            Spacer(modifier = Modifier.height(4.dp))

                                            // Bar Canvas with Gradient Fill
                                            Canvas(
                                                modifier = Modifier
                                                    .width(20.dp)
                                                    .height(130.dp)
                                            ) {
                                                val barHeight = (size.height * animFraction).coerceAtLeast(4.dp.toPx())
                                                val topY = size.height - barHeight

                                                drawRoundRect(
                                                    brush = Brush.verticalGradient(
                                                        colors = listOf(
                                                            PrimaryForestGreen,
                                                            PrimaryForestGreen.copy(alpha = 0.15f)
                                                        ),
                                                        startY = topY,
                                                        endY = size.height
                                                    ),
                                                    topLeft = Offset(0f, topY),
                                                    size = Size(size.width, barHeight),
                                                    cornerRadius = CornerRadius(6.dp.toPx(), 6.dp.toPx())
                                                )
                                            }

                                            Spacer(modifier = Modifier.height(6.dp))

                                            // Period label below bar
                                            Text(
                                                text = bar.label,
                                                fontFamily = InterFontFamily,
                                                fontSize = 11.sp,
                                                fontWeight = FontWeight.Medium,
                                                color = TextSecondary,
                                                maxLines = 1
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // "On Repeat" Section: Recurring Bills & Subscriptions
            item {
                AnimatedVisibility(
                    visible = visible,
                    enter = fadeIn(tween(500, delayMillis = 400)) + slideInVertically(tween(500, delayMillis = 400)) { 100 }
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        Text(
                            text = "On Repeat",
                            fontFamily = PoppinsFontFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 16.sp,
                            color = TextPrimary
                        )

                        if (state.recurringBills.isEmpty()) {
                            Card(
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(20.dp),
                                colors = CardDefaults.cardColors(containerColor = SurfaceWhite)
                            ) {
                                Text(
                                    text = "No recurring bills detected yet. Transactions that repeat monthly will automatically appear here.",
                                    fontFamily = InterFontFamily,
                                    fontSize = 13.sp,
                                    color = TextSecondary,
                                    modifier = Modifier.padding(20.dp)
                                )
                            }
                        } else {
                            state.recurringBills.forEach { bill ->
                                Card(
                                    modifier = Modifier.fillMaxWidth(),
                                    shape = RoundedCornerShape(20.dp),
                                    colors = CardDefaults.cardColors(containerColor = SurfaceWhite)
                                ) {
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(16.dp),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                                        ) {
                                            Box(
                                                modifier = Modifier
                                                    .size(44.dp)
                                                    .clip(CircleShape)
                                                    .background(SurfaceTintGreen),
                                                contentAlignment = Alignment.Center
                                            ) {
                                                Text(bill.iconEmoji, fontSize = 20.sp)
                                            }

                                            Column {
                                                Text(
                                                    text = bill.name,
                                                    fontFamily = PoppinsFontFamily,
                                                    fontWeight = FontWeight.Bold,
                                                    fontSize = 14.sp,
                                                    color = TextPrimary
                                                )
                                                Text(
                                                    text = bill.nextDueDate,
                                                    fontFamily = InterFontFamily,
                                                    fontSize = 12.sp,
                                                    color = TextSecondary
                                                )
                                            }
                                        }

                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                                        ) {
                                            Column(horizontalAlignment = Alignment.End) {
                                                Text(
                                                    text = "₹${bill.amount.toInt()}",
                                                    fontFamily = PoppinsFontFamily,
                                                    fontWeight = FontWeight.Bold,
                                                    fontSize = 14.sp,
                                                    color = TextPrimary
                                                )
                                                Surface(
                                                    shape = CircleShape,
                                                    color = SurfaceTintGreen
                                                ) {
                                                    Text(
                                                        text = bill.frequency,
                                                        fontFamily = InterFontFamily,
                                                        fontSize = 10.sp,
                                                        fontWeight = FontWeight.Bold,
                                                        color = PrimaryForestGreen,
                                                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                                    )
                                                }
                                            }

                                            Icon(
                                                imageVector = Icons.Default.ChevronRight,
                                                contentDescription = "Details",
                                                tint = TextSecondary
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
