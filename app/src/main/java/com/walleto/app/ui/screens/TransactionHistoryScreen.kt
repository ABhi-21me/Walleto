package com.walleto.app.ui.screens

import androidx.compose.animation.*
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.AccountBalanceWallet
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.CalendarToday
import androidx.compose.material.icons.filled.DirectionsBus
import androidx.compose.material.icons.filled.Fastfood
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.Movie
import androidx.compose.material.icons.filled.PhoneAndroid
import androidx.compose.material.icons.filled.ShoppingBag
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.walleto.app.data.local.AppDatabase
import com.walleto.app.data.local.entity.TransactionEntity
import com.walleto.app.data.repository.WalletoRepository
import com.walleto.app.ui.theme.*
import java.text.NumberFormat
import java.util.*

// ─── Colors matching exact mockup spec ──────────────────────────────────────────
private val ScreenBg = Color(0xFFF7F5F0)
private val HeaderGradientStart = Color(0xFF000D09)
private val HeaderGradientEnd = Color(0xFF012C1D)
private val CardWhite = Color(0xFFFFFFFF)
private val ChipGreenBg = Color(0xFFBBF7D0)
private val DarkText = Color(0xFF111827)
private val SubText = Color(0xFF6B7280)
private val IncomeGreen = Color(0xFF16A34A)
private val BrandYellow = Color(0xFFEAB308)

/** Formats currency like ₹28,237 without decimals */
private fun formatIntCurrency(amount: Double): String {
    val nf = NumberFormat.getNumberInstance(Locale("en", "IN"))
    nf.maximumFractionDigits = 0
    return "₹${nf.format(amount)}"
}

@Composable
fun TransactionHistoryScreen(
    onNavigateBack: (() -> Unit)? = null
) {
    val context = LocalContext.current
    val repository = remember {
        val db = AppDatabase.getDatabase(context)
        WalletoRepository(db.transactionDao(), db.userDao(), db.goalDao())
    }
    val viewModel: TransactionHistoryViewModel = viewModel(factory = TransactionHistoryViewModel.Factory(repository))
    val state by viewModel.uiState.collectAsState()

    var visible by remember { mutableStateOf(false) }
    LaunchedEffect(Unit) { visible = true }

    Scaffold(
        containerColor = ScreenBg
    ) { innerPadding ->
        Box(
            modifier = Modifier.fillMaxSize()
        ) {
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(bottom = innerPadding.calculateBottomPadding() + 110.dp)
            ) {
                // 1. Header Section (Green Gradient Box behind status bar)
                item {
                    HeaderSection(
                        monthLabel = state.monthLabel,
                        spentAmount = state.summarySpent,
                        selectedFilter = state.selectedFilterChip,
                        onFilterSelected = { viewModel.selectFilterChip(it) },
                        onBackClick = onNavigateBack
                    )
                }

                // 2. Summary Card (Floating White Card for Spent & Saved)
                item {
                    SummaryCard(
                        spent = state.summarySpent,
                        saved = state.summarySaved
                    )
                }

                item {
                    Spacer(modifier = Modifier.height(28.dp))
                }

                // 3. Transaction Groups
                if (state.groupedTransactions.isEmpty()) {
                    item {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(40.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Text("💳", fontSize = 44.sp)
                                Spacer(modifier = Modifier.height(12.dp))
                                Text(
                                    text = "No transactions found",
                                    fontFamily = PoppinsFontFamily,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 18.sp,
                                    color = DarkText
                                )
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    text = "Your spending & income records will appear here",
                                    fontFamily = InterFontFamily,
                                    fontSize = 13.sp,
                                    color = SubText
                                )
                            }
                        }
                    }
                } else {
                    state.groupedTransactions.forEach { group ->
                        item(key = "group_${group.headerTitle}") {
                            TransactionGroupSection(group = group, visible = visible)
                        }
                    }
                }
            }
        }
    }
}

// ─── 1. Header Section ───────────────────────────────────────────────────────

@Composable
private fun HeaderSection(
    monthLabel: String,
    spentAmount: Double,
    selectedFilter: String,
    onFilterSelected: (String) -> Unit,
    onBackClick: (() -> Unit)?
) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .background(
                Brush.verticalGradient(
                    listOf(HeaderGradientStart, HeaderGradientEnd)
                )
            )
            .padding(bottom = 40.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .statusBarsPadding()
                .padding(start = 20.dp, end = 20.dp, top = 2.dp)
        ) {
            // Top Bar
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                if (onBackClick != null) {
                    IconButton(
                        onClick = onBackClick,
                        modifier = Modifier.size(36.dp)
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Back",
                            tint = Color.White,
                            modifier = Modifier.size(22.dp)
                        )
                    }
                } else {
                    Box(modifier = Modifier.size(36.dp))
                }

                Spacer(modifier = Modifier.weight(1f))

                Text(
                    text = "History Transaction",
                    fontFamily = PoppinsFontFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 18.sp,
                    color = Color.White,
                    textAlign = TextAlign.Center
                )

                Spacer(modifier = Modifier.weight(1f))

                // Invisible box same width as back button for center alignment
                Box(modifier = Modifier.size(36.dp))
            }

            Spacer(modifier = Modifier.height(18.dp))

            // Overview Row (Amount Left + Month Dropdown & Filter Chips Right)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top
            ) {
                // Left Column: Month label + Big Amount + Subtitle
                Column {
                    Text(
                        text = monthLabel,
                        fontFamily = InterFontFamily,
                        fontSize = 13.sp,
                        color = Color.White.copy(alpha = 0.8f)
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = formatIntCurrency(spentAmount),
                        fontFamily = PoppinsFontFamily,
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 36.sp,
                        color = Color.White
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "Spent this month",
                        fontFamily = InterFontFamily,
                        fontSize = 13.sp,
                        color = Color.White.copy(alpha = 0.8f)
                    )
                }

                // Right Column: Month Dropdown + Filter Chips
                Column(horizontalAlignment = Alignment.End) {
                    // Month Dropdown Card
                    Surface(
                        shape = RoundedCornerShape(20.dp),
                        color = Color.Transparent,
                        border = androidx.compose.foundation.BorderStroke(1.dp, Color.White.copy(alpha = 0.3f)),
                        modifier = Modifier
                            .height(44.dp)
                            .clickable { /* Month picker */ }
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.CalendarToday,
                                contentDescription = "Month",
                                tint = Color.White,
                                modifier = Modifier.size(16.dp)
                            )
                            Text(
                                text = monthLabel,
                                fontFamily = InterFontFamily,
                                fontWeight = FontWeight.SemiBold,
                                fontSize = 13.sp,
                                color = Color.White
                            )
                            Icon(
                                imageVector = Icons.Default.KeyboardArrowDown,
                                contentDescription = "Dropdown",
                                tint = Color.White,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    // Range Filter Chips (3M, 6M, 9M)
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        listOf("3M", "6M", "9M").forEach { chip ->
                            val isSelected = chip == selectedFilter
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = if (isSelected) ChipGreenBg else Color.Transparent,
                                border = if (isSelected) null else androidx.compose.foundation.BorderStroke(1.dp, Color.White.copy(alpha = 0.4f)),
                                modifier = Modifier
                                    .clickable { onFilterSelected(chip) }
                            ) {
                                Text(
                                    text = chip,
                                    fontFamily = InterFontFamily,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 12.sp,
                                    color = if (isSelected) DarkText else Color.White,
                                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp)
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

// ─── 2. Summary Card ─────────────────────────────────────────────────────────

@Composable
private fun SummaryCard(spent: Double, saved: Double) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp)
            .offset(y = (-24).dp)
            .shadow(8.dp, RoundedCornerShape(24.dp))
    ) {
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(24.dp),
            colors = CardDefaults.cardColors(containerColor = CardWhite)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(20.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Spent Item
                Row(
                    modifier = Modifier.weight(1f),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(48.dp)
                            .clip(CircleShape)
                            .background(Color(0xFFFEF3C7)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.AccountBalanceWallet,
                            contentDescription = "Spent",
                            tint = Color(0xFFD97706),
                            modifier = Modifier.size(22.dp)
                        )
                    }

                    Spacer(modifier = Modifier.width(12.dp))

                    Column {
                        Text(
                            text = "Spent",
                            fontFamily = InterFontFamily,
                            fontSize = 12.sp,
                            color = SubText
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = formatIntCurrency(spent),
                            fontFamily = PoppinsFontFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 18.sp,
                            color = DarkText
                        )
                    }
                }

                // Divider
                Box(
                    modifier = Modifier
                        .width(1.dp)
                        .height(36.dp)
                        .background(Color(0xFFE5E7EB))
                )

                // Saved Item
                Row(
                    modifier = Modifier
                        .weight(1f)
                        .padding(start = 16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(48.dp)
                            .clip(CircleShape)
                            .background(Color(0xFFDCFCE7)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.Bookmark,
                            contentDescription = "Saved",
                            tint = IncomeGreen,
                            modifier = Modifier.size(22.dp)
                        )
                    }

                    Spacer(modifier = Modifier.width(12.dp))

                    Column {
                        Text(
                            text = "Saved",
                            fontFamily = InterFontFamily,
                            fontSize = 12.sp,
                            color = SubText
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = formatIntCurrency(saved),
                            fontFamily = PoppinsFontFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 18.sp,
                            color = DarkText
                        )
                    }
                }
            }
        }
    }
}

// ─── 3. Transaction Group Section ───────────────────────────────────────────

@Composable
private fun TransactionGroupSection(
    group: TransactionGroup,
    visible: Boolean
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // Group Header Title (e.g. "Today, Mar 20")
        Text(
            text = group.headerTitle,
            fontFamily = PoppinsFontFamily,
            fontWeight = FontWeight.Bold,
            fontSize = 14.sp,
            color = DarkText,
            modifier = Modifier.padding(top = 12.dp, bottom = 4.dp)
        )

        group.transactions.forEachIndexed { index, tx ->
            AnimatedVisibility(
                visible = visible,
                enter = fadeIn(tween(300, delayMillis = index * 60)) + slideInVertically(tween(300, delayMillis = index * 60)) { 20 }
            ) {
                TransactionItemCard(tx = tx)
            }
        }
    }
}

// ─── 4. Transaction Item Card ───────────────────────────────────────────────

private data class CategoryIconStyle(val icon: ImageVector, val bgColor: Color, val tintColor: Color)

private fun resolveCategoryStyle(category: String, merchant: String): CategoryIconStyle {
    val cat = category.lowercase()
    val mer = merchant.lowercase()

    return when {
        cat.contains("food") || mer.contains("zomato") || mer.contains("swiggy") ->
            CategoryIconStyle(Icons.Default.Fastfood, Color(0xFFFEE2E2), Color(0xFFDC2626))
        cat.contains("shopping") || mer.contains("amazon") ->
            CategoryIconStyle(Icons.Default.ShoppingBag, Color(0xFFFEF08A), Color(0xFFCA8A04))
        cat.contains("subscr") || mer.contains("netflix") ->
            CategoryIconStyle(Icons.Default.Movie, Color(0xFF111827), Color(0xFFEF4444))
        cat.contains("travel") || mer.contains("uber") || mer.contains("ola") ->
            CategoryIconStyle(Icons.Default.DirectionsBus, Color(0xFFF3F4F6), Color(0xFF111827))
        cat.contains("bill") || mer.contains("recharge") ->
            CategoryIconStyle(Icons.Default.PhoneAndroid, Color(0xFFDBEAFE), Color(0xFF2563EB))
        else ->
            CategoryIconStyle(Icons.Default.AccountBalanceWallet, Color(0xFFDCFCE7), IncomeGreen)
    }
}

@Composable
private fun TransactionItemCard(tx: TransactionEntity) {
    val isIncome = tx.type == "ADDED"
    val amountColor = if (isIncome) IncomeGreen else DarkText
    val amountPrefix = if (isIncome) "+ " else "- "
    val iconStyle = resolveCategoryStyle(tx.category, tx.merchantName)

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .shadow(1.dp, RoundedCornerShape(20.dp)),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = CardWhite)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Merchant Icon (Surface 56dp, Rounded 14dp)
            Surface(
                modifier = Modifier.size(56.dp),
                shape = RoundedCornerShape(14.dp),
                color = iconStyle.bgColor
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = iconStyle.icon,
                        contentDescription = tx.merchantName,
                        tint = iconStyle.tintColor,
                        modifier = Modifier.size(26.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.width(18.dp))

            // Merchant Info Column
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = tx.merchantName,
                    fontFamily = PoppinsFontFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 16.sp,
                    color = DarkText,
                    maxLines = 1
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = tx.category,
                    fontFamily = InterFontFamily,
                    fontSize = 13.sp,
                    color = SubText
                )
            }

            // Amount
            Text(
                text = "$amountPrefix${formatIntCurrency(tx.amount)}",
                fontFamily = PoppinsFontFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 16.sp,
                color = amountColor
            )
        }
    }
}
