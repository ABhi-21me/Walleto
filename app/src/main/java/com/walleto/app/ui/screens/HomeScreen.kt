package com.walleto.app.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.slideInVertically
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.HeadsetMic
import androidx.compose.material.icons.filled.Laptop
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.filled.PhoneAndroid
import androidx.compose.material.icons.filled.Savings
import androidx.compose.material.ripple.rememberRipple
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.walleto.app.R
import com.walleto.app.data.local.AppDatabase
import com.walleto.app.data.repository.WalletoRepository
import com.walleto.app.ui.theme.*
import java.text.NumberFormat
import java.util.Locale

data class GoalItem(
    val id: Int = 0,
    val title: String,
    val saved: Double,
    val target: Double,
    val emoji: String = "🎯"
)

/** Format a number as Indian currency with 2 decimal places: ₹7,620.00 */
private fun formatCurrency(amount: Double): String {
    val nf = NumberFormat.getNumberInstance(Locale("en", "IN"))
    nf.minimumFractionDigits = 2
    nf.maximumFractionDigits = 2
    return "₹${nf.format(amount)}"
}

/** Format without decimals for compact display: ₹8,400 */
private fun formatCurrencyCompact(amount: Double): String {
    val nf = NumberFormat.getNumberInstance(Locale("en", "IN"))
    nf.minimumFractionDigits = 0
    nf.maximumFractionDigits = 0
    return "₹${nf.format(amount)}"
}

// ─── Colors from mockup ──────────────────────────────────────────
private val Cream = Color(0xFFFBF9F4)
private val CardBg = Color(0xFFFFFFFF)
private val LightGray = Color(0xFFF3F4F6)
private val MintChipBg = Color(0xFFECFDF3)
private val DarkGreen = Color(0xFF16A34A)
private val DeepGreen = Color(0xFF000D09)
private val DarkestGreen = Color(0xFF012C1D)
private val DarkText = Color(0xFF111827)
private val SubText = Color(0xFF6B7280)

@Composable
fun HomeScreen(
    onNavigateToPay: () -> Unit = {},
    onNavigateToAdd: () -> Unit = {},
    onNavigateToAddGoal: () -> Unit = {},
    onNavigateToAllGoals: () -> Unit = {}
) {
    val context = LocalContext.current
    val repository = remember {
        val db = AppDatabase.getDatabase(context)
        WalletoRepository(db.transactionDao(), db.userDao(), db.goalDao())
    }
    val viewModel: HomeViewModel = viewModel(factory = HomeViewModel.Factory(repository))
    val state by viewModel.uiState.collectAsState()

    var visible by remember { mutableStateOf(false) }
    LaunchedEffect(Unit) { visible = true }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(Cream)
            .statusBarsPadding(),
        contentPadding = PaddingValues(
            start = 20.dp, end = 20.dp,
            top = 16.dp, bottom = 110.dp
        ),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // 1. Greeting Header
        item {
            AnimatedVisibility(
                visible = visible,
                enter = fadeIn(tween(400)) + slideInVertically(tween(400)) { -30 }
            ) {
                GreetingHeader(name = state.userName)
            }
        }

        // 2. Monthly Overview
        item {
            AnimatedVisibility(
                visible = visible,
                enter = fadeIn(tween(500, 100)) + slideInVertically(tween(500, 100)) { 60 }
            ) {
                MonthlyOverviewCard(
                    spent = state.monthlySpent,
                    remaining = state.monthlyRemaining,
                    budget = state.monthlyBudget
                )
            }
        }

        // 3. Spending Progress
        item {
            AnimatedVisibility(
                visible = visible,
                enter = fadeIn(tween(500, 150)) + slideInVertically(tween(500, 150)) { 40 }
            ) {
                SpendingProgressBar(
                    spent = state.monthlySpent,
                    budget = state.monthlyBudget
                )
            }
        }

        // 4. Today's Spend Card
        item {
            AnimatedVisibility(
                visible = visible,
                enter = fadeIn(tween(500, 200)) + slideInVertically(tween(500, 200)) { 80 }
            ) {
                TodaySpendCard(
                    todaySpent = state.todaySpent,
                    deltaText = state.todayDeltaText,
                    isDeltaNegative = state.isDeltaNegative,
                    mostlyOnCategory = state.mostlyOnCategory
                )
            }
        }

        // 5. Quick Actions
        item {
            AnimatedVisibility(
                visible = visible,
                enter = fadeIn(tween(500, 250)) + slideInVertically(tween(500, 250)) { 90 }
            ) {
                QuickActionsRow(
                    onPayClick = onNavigateToPay,
                    onAddClick = onNavigateToAdd,
                    onAddGoalClick = onNavigateToAddGoal
                )
            }
        }

        // 6. Goals Header
        item {
            AnimatedVisibility(
                visible = visible,
                enter = fadeIn(tween(500, 300)) + slideInVertically(tween(500, 300)) { 60 }
            ) {
                Text(
                    text = "Goals",
                    fontFamily = PoppinsFontFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 20.sp,
                    color = DarkText
                )
            }
        }

        // 7. Goal Cards
        if (state.activeGoals.isEmpty()) {
            item {
                AnimatedVisibility(
                    visible = visible,
                    enter = fadeIn(tween(500, 350))
                ) {
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(containerColor = MintChipBg)
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(24.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = "No active savings goals yet.\nTap 'Add Goal' to create one!",
                                fontFamily = InterFontFamily,
                                fontSize = 14.sp,
                                color = SubText,
                                textAlign = TextAlign.Center
                            )
                        }
                    }
                }
            }
        } else {
            itemsIndexed(state.activeGoals) { index, goal ->
                AnimatedVisibility(
                    visible = visible,
                    enter = fadeIn(tween(400, 350 + index * 80)) +
                            slideInVertically(tween(400, 350 + index * 80)) { 60 }
                ) {
                    GoalCard(goal = goal)
                }
            }
        }
    }
}

// ─── 1. Greeting Header ─────────────────────────────────────────

@Composable
private fun GreetingHeader(name: String) {
    val displayName = if (name.isNotBlank()) name else "Friend"
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = 8.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = "Hello $displayName 👋",
            fontFamily = PoppinsFontFamily,
            fontWeight = FontWeight.Bold,
            fontSize = 24.sp,
            color = DarkText
        )

        // Profile avatar — use mascot image
        Box(
            modifier = Modifier
                .size(48.dp)
                .clip(CircleShape)
                .background(LightGray),
            contentAlignment = Alignment.Center
        ) {
            Image(
                painter = painterResource(id = R.drawable.ic_mascot),
                contentDescription = "Profile",
                modifier = Modifier.size(40.dp),
                contentScale = ContentScale.Crop
            )
        }
    }
}

// ─── 2. Monthly Overview ────────────────────────────────────────

@Composable
private fun MonthlyOverviewCard(spent: Double, remaining: Double, budget: Double) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .shadow(4.dp, RoundedCornerShape(16.dp)),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = CardBg)
    ) {
        Column(modifier = Modifier.padding(20.dp)) {
            // Label
            Text(
                text = "Monthly Overview",
                fontFamily = InterFontFamily,
                fontWeight = FontWeight.Medium,
                fontSize = 13.sp,
                color = SubText
            )

            Spacer(modifier = Modifier.height(8.dp))

            // Big amount
            Text(
                text = formatCurrency(spent),
                fontFamily = PoppinsFontFamily,
                fontWeight = FontWeight.ExtraBold,
                fontSize = 36.sp,
                color = DarkText
            )

            Spacer(modifier = Modifier.height(20.dp))

            // Spent / Remaining row
            Row(modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Spent",
                        fontFamily = InterFontFamily,
                        fontSize = 12.sp,
                        color = SubText
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = formatCurrency(spent),
                        fontFamily = InterFontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 16.sp,
                        color = DarkText
                    )
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Remaining",
                        fontFamily = InterFontFamily,
                        fontSize = 12.sp,
                        color = SubText
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = formatCurrency(remaining),
                        fontFamily = InterFontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 16.sp,
                        color = DarkText
                    )
                }
            }
        }
    }
}

// ─── 3. Spending Progress Bar ───────────────────────────────────

@Composable
private fun SpendingProgressBar(spent: Double, budget: Double) {
    val spentPct = if (budget > 0) ((spent / budget) * 100).coerceIn(0.0, 100.0).toInt() else 0
    val remPct = (100 - spentPct).coerceAtLeast(0)
    val animProgress by animateFloatAsState(
        targetValue = if (budget > 0) (spent / budget).toFloat().coerceIn(0f, 1f) else 0f,
        animationSpec = tween(1000),
        label = "progressAnim"
    )

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp),
        contentAlignment = Alignment.Center
    ) {
        // Track: right part (dark/black for "remaining")
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(40.dp)
                .clip(CircleShape)
                .background(ContrastBlack.copy(alpha = 0.85f))
        )

        // Fill: left part (green for "spent")
        Box(
            modifier = Modifier
                .fillMaxWidth(fraction = animProgress.coerceAtLeast(0.08f))
                .height(40.dp)
                .clip(CircleShape)
                .background(DeepGreen)
                .align(Alignment.CenterStart)
        )

        // Percentage badge overlays
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 4.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Spent % badge (inside green segment)
            Box(
                modifier = Modifier
                    .size(34.dp)
                    .clip(CircleShape)
                    .background(Color.White),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "${spentPct}%",
                    fontFamily = InterFontFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 11.sp,
                    color = DeepGreen
                )
            }

            // Remaining % badge (inside dark segment)
            Box(
                modifier = Modifier
                    .size(34.dp)
                    .clip(CircleShape)
                    .background(Color.White),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "${remPct.toString().padStart(2, '0')}%",
                    fontFamily = InterFontFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 11.sp,
                    color = ContrastBlack
                )
            }
        }
    }
}

// ─── 4. Today's Spend Card ──────────────────────────────────────

@Composable
private fun TodaySpendCard(
    todaySpent: Double,
    deltaText: String,
    isDeltaNegative: Boolean,
    mostlyOnCategory: String
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .shadow(6.dp, RoundedCornerShape(16.dp)),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = Color.Transparent)
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(
                    Brush.verticalGradient(
                        listOf(DeepGreen, DarkestGreen)
                    )
                )
                .padding(20.dp)
        ) {
            Column {
                // "Today's Spend" label
                Text(
                    text = "Today's Spend",
                    fontFamily = InterFontFamily,
                    fontWeight = FontWeight.Medium,
                    fontSize = 13.sp,
                    color = Color.White.copy(alpha = 0.75f)
                )

                Spacer(modifier = Modifier.height(8.dp))

                // Large spend amount
                Text(
                    text = "₹ ${String.format("%.2f", todaySpent)}",
                    fontFamily = PoppinsFontFamily,
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 36.sp,
                    color = Color.White
                )

                Spacer(modifier = Modifier.height(12.dp))

                // Bottom row: delta badge + mostly on category
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    // Delta badge
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Surface(
                            shape = RoundedCornerShape(20.dp),
                            color = if (isDeltaNegative) Color(0x33FF6B6B) else Color(0x3322C55E)
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = if (!isDeltaNegative) "▼" else "▲",
                                    fontSize = 10.sp,
                                    color = Color.White
                                )
                                Spacer(modifier = Modifier.width(4.dp))
                                // Extract just the percentage number from deltaText
                                val pctOnly = deltaText.replace(Regex("[^0-9]"), "").take(3)
                                Text(
                                    text = "${pctOnly}%",
                                    fontFamily = InterFontFamily,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 12.sp,
                                    color = Color.White
                                )
                            }
                        }

                        Spacer(modifier = Modifier.width(8.dp))

                        Text(
                            text = "than yesterday",
                            fontFamily = InterFontFamily,
                            fontSize = 12.sp,
                            color = Color.White.copy(alpha = 0.7f)
                        )
                    }

                    // "Mostly on" category
                    if (mostlyOnCategory.isNotBlank()) {
                        Column(horizontalAlignment = Alignment.End) {
                            Text(
                                text = "Mostly on",
                                fontFamily = InterFontFamily,
                                fontSize = 11.sp,
                                color = Color.White.copy(alpha = 0.6f)
                            )
                            Text(
                                text = mostlyOnCategory,
                                fontFamily = InterFontFamily,
                                fontWeight = FontWeight.Bold,
                                fontSize = 14.sp,
                                color = Color.White
                            )
                        }
                    }
                }
            }
        }
    }
}

// ─── 5. Quick Actions Row ───────────────────────────────────────

@Composable
private fun QuickActionsRow(
    onPayClick: () -> Unit,
    onAddClick: () -> Unit,
    onAddGoalClick: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .shadow(2.dp, RoundedCornerShape(16.dp)),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = CardBg)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 16.dp),
            horizontalArrangement = Arrangement.SpaceEvenly,
            verticalAlignment = Alignment.CenterVertically
        ) {
            QuickActionItem(
                label = "Pay",
                iconContent = {
                    Text(
                        text = "₹",
                        fontFamily = PoppinsFontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 20.sp,
                        color = DarkText
                    )
                },
                onClick = onPayClick
            )

            QuickActionItem(
                label = "Add",
                iconContent = {
                    Text(
                        text = "+",
                        fontFamily = PoppinsFontFamily,
                        fontWeight = FontWeight.Medium,
                        fontSize = 24.sp,
                        color = DarkText
                    )
                },
                onClick = onAddClick
            )

            QuickActionItem(
                label = "Add Goal",
                iconContent = {
                    Icon(
                        imageVector = Icons.Default.Savings,
                        contentDescription = "Add Goal",
                        tint = DarkText,
                        modifier = Modifier.size(22.dp)
                    )
                },
                onClick = onAddGoalClick
            )
        }
    }
}

@Composable
private fun QuickActionItem(
    label: String,
    iconContent: @Composable () -> Unit,
    onClick: () -> Unit
) {
    Column(
        modifier = Modifier
            .clickable(onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 4.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        iconContent()
        Text(
            text = label,
            fontFamily = InterFontFamily,
            fontWeight = FontWeight.Medium,
            fontSize = 12.sp,
            color = DarkText
        )
    }
}

// ─── 6. Goal Card ───────────────────────────────────────────────

/** Map goal emoji to a Material icon and background color for the icon circle */
private data class GoalIconStyle(val icon: ImageVector, val bgColor: Color)

private fun resolveGoalIcon(emoji: String, title: String): GoalIconStyle {
    val lowerTitle = title.lowercase()
    return when {
        lowerTitle.contains("headphone") || lowerTitle.contains("earphone") || emoji == "🎧" ->
            GoalIconStyle(Icons.Default.HeadsetMic, Color(0xFF0F766E))
        lowerTitle.contains("phone") || lowerTitle.contains("mobile") || emoji == "📱" ->
            GoalIconStyle(Icons.Default.PhoneAndroid, Color(0xFF16A34A))
        lowerTitle.contains("laptop") || lowerTitle.contains("computer") || emoji == "💻" ->
            GoalIconStyle(Icons.Default.Laptop, Color(0xFF22C55E))
        else ->
            GoalIconStyle(Icons.Default.Savings, Color(0xFF16A34A))
    }
}

@Composable
fun GoalCard(goal: GoalItem) {
    val iconStyle = resolveGoalIcon(goal.emoji, goal.title)

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .shadow(2.dp, RoundedCornerShape(16.dp)),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MintChipBg)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Icon circle
            Box(
                modifier = Modifier
                    .size(44.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(iconStyle.bgColor),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = iconStyle.icon,
                    contentDescription = goal.title,
                    tint = Color.White,
                    modifier = Modifier.size(22.dp)
                )
            }

            Spacer(modifier = Modifier.width(14.dp))

            // Title + Amount
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = goal.title,
                    fontFamily = PoppinsFontFamily,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 15.sp,
                    color = DarkText
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = "${formatCurrencyCompact(goal.saved)} / ${formatCurrencyCompact(goal.target)}",
                    fontFamily = InterFontFamily,
                    fontWeight = FontWeight.Medium,
                    fontSize = 13.sp,
                    color = SubText
                )
            }

            // Three-dot menu
            Icon(
                imageVector = Icons.Default.MoreVert,
                contentDescription = "Options",
                tint = SubText,
                modifier = Modifier
                    .size(22.dp)
                    .clickable { /* TODO: Goal options menu */ }
            )
        }
    }
}
