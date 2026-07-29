package com.walleto.app.ui.screens

import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.foundation.BorderStroke
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.walleto.app.data.local.AppDatabase
import com.walleto.app.data.repository.WalletoRepository
import com.walleto.app.ui.theme.*
import kotlin.math.cos
import kotlin.math.sin

// ─── Colors matching exact 4K HDR AI Design Guide ──────────────────────────
private val WallyScreenBg = Color(0xFFFAF8F4) // Cream (#FAF8F4)
private val NeonGreen = Color(0xFF00F5B1)     // #00F5B1 (Neon Green/Cyan)
private val NeonCyan = Color(0xFF00D4FF)      // #00D4FF (Vibrant Cyan)
private val NeonLime = Color(0xFFC7FF00)      // #C7FF00 (Lime Yellow)
private val EyeMintGlow = Color(0xFFA8FFD6)   // #A8FFD6 (Inner Eye Glow)
private val DarkText = Color(0xFF0F172A)      // Slate 900
private val SubtitleText = Color(0xFF475569)  // Slate 600
private val CardBorderColor = Color(0xFFE2E8F0) // Subtle card outline

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun WallyChatScreen() {
    val context = LocalContext.current
    val repository = remember {
        val db = AppDatabase.getDatabase(context)
        WalletoRepository(db.transactionDao(), db.userDao(), db.goalDao())
    }
    val viewModel: WallyChatViewModel = viewModel(factory = WallyChatViewModel.Factory(repository))
    val state by viewModel.uiState.collectAsState()
    val listState = rememberLazyListState()

    var inputText by remember { mutableStateOf("") }
    var showHistoryDialog by remember { mutableStateOf(false) }
    var showVoiceDialog by remember { mutableStateOf(false) }

    // Load API Key from EncryptedSharedPreferences
    LaunchedEffect(Unit) {
        try {
            val masterKey = androidx.security.crypto.MasterKey.Builder(context)
                .setKeyScheme(androidx.security.crypto.MasterKey.KeyScheme.AES256_GCM)
                .build()
            val prefs = androidx.security.crypto.EncryptedSharedPreferences.create(
                context, "walleto_secure_prefs", masterKey,
                androidx.security.crypto.EncryptedSharedPreferences.PrefKeyEncryptionScheme.AES256_SIV,
                androidx.security.crypto.EncryptedSharedPreferences.PrefValueEncryptionScheme.AES256_GCM
            )
            val key = prefs.getString("groq_api_key", "") ?: ""
            viewModel.setApiKey(key)
        } catch (e: Exception) {
            viewModel.setApiKey("")
        }
    }

    // Auto scroll when new messages arrive
    LaunchedEffect(state.messages.size) {
        if (state.messages.isNotEmpty()) {
            listState.animateScrollToItem(state.messages.size - 1)
        }
    }

    val isChatActive = state.isChatStarted || state.messages.isNotEmpty()

    Scaffold(
        containerColor = WallyScreenBg,
        topBar = {
            WallyTopBar(onHistoryClick = { showHistoryDialog = true })
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            if (!isChatActive) {
                // ─── Landing AI Overview Mode ───────────────────────────
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(horizontal = 20.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Spacer(modifier = Modifier.height(8.dp))

                    // 1. Greeting Section
                    GreetingSection(userName = state.userName)

                    Spacer(modifier = Modifier.height(28.dp))

                    // 2. Glowing AI Avatar Orb Section
                    AIAvatarSection()

                    Spacer(modifier = Modifier.height(36.dp))

                    // 3. Primary Action Cards (Chat with Guru / Talk with Guru)
                    PrimaryActionCards(
                        onChatClick = {
                            viewModel.sendMessage("Hey Guru! Help me analyze my spending.")
                        },
                        onVoiceClick = {
                            showVoiceDialog = true
                        }
                    )

                    Spacer(modifier = Modifier.height(24.dp))

                    // 4. Quick Prompt Cards (Row of 4 vertical cards)
                    QuickPromptGrid(
                        onPromptClick = { prompt ->
                            viewModel.sendMessage(prompt)
                        }
                    )

                    Spacer(modifier = Modifier.weight(1f))
                }
            } else {
                // ─── Active Chat Conversation Mode ──────────────────────
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Guru AI",
                            fontFamily = PoppinsFontFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 20.sp,
                            color = DarkText
                        )
                        Text(
                            text = "Smart Financial Companion",
                            fontFamily = InterFontFamily,
                            fontSize = 12.sp,
                            color = SubtitleText
                        )
                    }

                    // Compact Glowing Orb Avatar for top bar in active chat
                    WallyGlowingOrbAvatar(sizeDp = 48.dp)
                }

                Spacer(modifier = Modifier.height(8.dp))

                // Messages list
                LazyColumn(
                    state = listState,
                    modifier = Modifier
                        .weight(1f)
                        .padding(horizontal = 20.dp),
                    contentPadding = PaddingValues(vertical = 12.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    items(state.messages) { message ->
                        ChatBubbleItem(message = message)
                    }

                    if (state.isLoading) {
                        item {
                            Row(
                                modifier = Modifier.padding(vertical = 8.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                CircularProgressIndicator(
                                    modifier = Modifier.size(18.dp),
                                    color = PrimaryForestGreen,
                                    strokeWidth = 2.dp
                                )
                                Spacer(modifier = Modifier.width(10.dp))
                                Text(
                                    text = "Guru is calculating financial wisdom...",
                                    fontFamily = InterFontFamily,
                                    fontSize = 13.sp,
                                    color = SubtitleText
                                )
                            }
                        }
                    }
                }

                // Message Input Pill at Bottom
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    color = Color.White,
                    shadowElevation = 8.dp
                ) {
                    Row(
                        modifier = Modifier
                            .padding(horizontal = 16.dp, vertical = 12.dp)
                            .padding(bottom = 90.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        OutlinedTextField(
                            value = inputText,
                            onValueChange = { inputText = it },
                            placeholder = {
                                Text(
                                    text = "Ask Guru anything...",
                                    fontFamily = InterFontFamily,
                                    fontSize = 14.sp,
                                    color = SubtitleText
                                )
                            },
                            modifier = Modifier.weight(1f),
                            shape = CircleShape,
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = PrimaryForestGreen,
                                unfocusedBorderColor = CardBorderColor,
                                focusedContainerColor = WallyScreenBg,
                                unfocusedContainerColor = WallyScreenBg
                            ),
                            singleLine = true
                        )

                        Spacer(modifier = Modifier.width(8.dp))

                        if (inputText.isNotBlank()) {
                            IconButton(
                                onClick = {
                                    val text = inputText
                                    inputText = ""
                                    viewModel.sendMessage(text)
                                },
                                modifier = Modifier
                                    .clip(CircleShape)
                                    .background(PrimaryForestGreen)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Send,
                                    contentDescription = "Send",
                                    tint = Color.White
                                )
                            }
                        } else {
                            IconButton(onClick = { showVoiceDialog = true }) {
                                Icon(
                                    imageVector = Icons.Default.Mic,
                                    contentDescription = "Voice Input",
                                    tint = PrimaryForestGreen
                                )
                            }
                        }
                    }
                }
            }
        }
    }

    // Past Conversation History Dialog
    if (showHistoryDialog) {
        AlertDialog(
            onDismissRequest = { showHistoryDialog = false },
            title = {
                Text(
                    text = "Conversation History",
                    fontFamily = PoppinsFontFamily,
                    fontWeight = FontWeight.Bold
                )
            },
            text = {
                Text(
                    text = "Your financial chat history with Guru is saved locally. Active session contains ${state.messages.size} messages.",
                    fontFamily = InterFontFamily,
                    fontSize = 14.sp
                )
            },
            confirmButton = {
                TextButton(onClick = { showHistoryDialog = false }) {
                    Text("Close", fontFamily = InterFontFamily, fontWeight = FontWeight.Bold, color = PrimaryForestGreen)
                }
            }
        )
    }

    // Voice Chat Dialog Mode
    if (showVoiceDialog) {
        AlertDialog(
            onDismissRequest = { showVoiceDialog = false },
            title = {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.Mic, contentDescription = null, tint = PrimaryForestGreen)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "Talk with Guru",
                        fontFamily = PoppinsFontFamily,
                        fontWeight = FontWeight.Bold
                    )
                }
            },
            text = {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier.fillMaxWidth().padding(vertical = 16.dp)
                ) {
                    WallyGlowingOrbAvatar(sizeDp = 80.dp)
                    Spacer(modifier = Modifier.height(16.dp))
                    Text(
                        text = "Listening... Speak now!",
                        fontFamily = InterFontFamily,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 15.sp,
                        color = PrimaryForestGreen
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "Ask about your budget, savings or recent expenses",
                        fontFamily = InterFontFamily,
                        fontSize = 12.sp,
                        color = SubtitleText,
                        textAlign = TextAlign.Center
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        showVoiceDialog = false
                        viewModel.sendMessage("Guru, give me a quick voice summary of my monthly budget.")
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = PrimaryForestGreen)
                ) {
                    Text("Done Speaking", fontFamily = InterFontFamily, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { showVoiceDialog = false }) {
                    Text("Cancel", fontFamily = InterFontFamily, color = SubtitleText)
                }
            }
        )
    }
}

// ─── 1. Top Bar & History Button ──────────────────────────────────────────

@Composable
private fun WallyTopBar(onHistoryClick: () -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .statusBarsPadding()
            .padding(start = 20.dp, end = 20.dp, top = 8.dp, bottom = 4.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Spacer(modifier = Modifier.weight(1f))
        HistoryButton(onClick = onHistoryClick)
    }
}

@Composable
private fun HistoryButton(onClick: () -> Unit) {
    IconButton(
        onClick = onClick,
        modifier = Modifier
            .size(48.dp)
            .clip(CircleShape)
            .background(Color.White)
            .border(1.dp, CardBorderColor, CircleShape)
    ) {
        Icon(
            imageVector = Icons.Default.History,
            contentDescription = "History",
            tint = DarkText,
            modifier = Modifier.size(24.dp)
        )
    }
}

// ─── 2. Greeting Section ────────────────────────────────────────────────────

@Composable
private fun GreetingSection(userName: String) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier.fillMaxWidth()
    ) {
        Text(
            text = "Hey, ${userName.ifBlank { "Abhi" }} 👋",
            fontFamily = PoppinsFontFamily,
            fontWeight = FontWeight.ExtraBold,
            fontSize = 28.sp,
            color = DarkText,
            textAlign = TextAlign.Center
        )

        Spacer(modifier = Modifier.height(6.dp))

        Text(
            text = "What's on your mind today?",
            fontFamily = InterFontFamily,
            fontWeight = FontWeight.Medium,
            fontSize = 15.sp,
            color = SubtitleText,
            textAlign = TextAlign.Center
        )
    }
}

// ─── 3. Glowing AI Avatar Section ──────────────────────────────────────────

@Composable
private fun AIAvatarSection() {
    val infiniteTransition = rememberInfiniteTransition(label = "OrbPulseAnimation")

    // Breathing pulse scale (1.0f -> 1.05f)
    val pulseScale by infiniteTransition.animateFloat(
        initialValue = 1.0f,
        targetValue = 1.05f,
        animationSpec = infiniteRepeatable(
            animation = tween(2000, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "PulseScale"
    )

    // Glowing alpha oscillation (0.4f -> 0.8f)
    val glowAlpha by infiniteTransition.animateFloat(
        initialValue = 0.4f,
        targetValue = 0.8f,
        animationSpec = infiniteRepeatable(
            animation = tween(1800, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "GlowAlpha"
    )

    // Particle floating angle rotation (0f -> 360f)
    val particleRotation by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(
            animation = tween(12000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "ParticleRotation"
    )

    Box(
        modifier = Modifier
            .size(210.dp),
        contentAlignment = Alignment.Center
    ) {
        // Layer 1: Ground Light Shadow & Reflection
        GroundShadow(modifier = Modifier.align(Alignment.BottomCenter))

        // Layer 2: Soft Outer Glow
        GlowLayer(alpha = glowAlpha)

        // Layer 3: Floating Particles
        ParticleLayer(rotationAngle = particleRotation)

        // Layer 4 & 5: AI Orb Body with Glass Rim & Inverted Arc Eyes ^ ^
        Box(
            modifier = Modifier
                .size(150.dp * pulseScale)
                .clip(CircleShape)
                .background(
                    Brush.linearGradient(
                        colors = listOf(NeonGreen, NeonCyan, NeonLime),
                        start = Offset(0f, 0f),
                        end = Offset(400f, 400f)
                    )
                )
                .border(
                    width = 2.dp,
                    brush = Brush.verticalGradient(
                        colors = listOf(Color.White.copy(alpha = 0.9f), NeonCyan.copy(alpha = 0.4f))
                    ),
                    shape = CircleShape
                ),
            contentAlignment = Alignment.Center
        ) {
            // Inner Specular Glass Rim Highlight
            Canvas(modifier = Modifier.fillMaxSize()) {
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(Color.White.copy(alpha = 0.35f), Color.Transparent),
                        center = Offset(size.width * 0.3f, size.height * 0.25f),
                        radius = size.width * 0.45f
                    )
                )
            }

            // Expressive eyes ^ ^
            OrbEyes()
        }
    }
}

@Composable
private fun GlowLayer(alpha: Float) {
    Canvas(
        modifier = Modifier
            .size(190.dp)
    ) {
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(
                    NeonGreen.copy(alpha = 0.5f * alpha),
                    NeonLime.copy(alpha = 0.25f * alpha),
                    Color.Transparent
                )
            )
        )
    }
}

@Composable
private fun ParticleLayer(rotationAngle: Float) {
    Canvas(modifier = Modifier.size(195.dp)) {
        val center = Offset(size.width / 2f, size.height / 2f)
        val particleRadius = size.width * 0.44f
        val particleCount = 12

        for (i in 0 until particleCount) {
            val angleRad = Math.toRadians((i * (360.0 / particleCount) + rotationAngle).toDouble())
            val x = center.x + (particleRadius * cos(angleRad)).toFloat()
            val y = center.y + (particleRadius * sin(angleRad)).toFloat()
            val pSize = if (i % 2 == 0) 3.dp.toPx() else 4.5.dp.toPx()
            val particleColor = if (i % 3 == 0) NeonLime else NeonGreen

            drawCircle(
                color = particleColor.copy(alpha = 0.7f),
                radius = pSize,
                center = Offset(x, y)
            )
        }
    }
}

@Composable
private fun GroundShadow(modifier: Modifier = Modifier) {
    Canvas(
        modifier = modifier
            .width(130.dp)
            .height(28.dp)
    ) {
        drawOval(
            brush = Brush.radialGradient(
                colors = listOf(
                    NeonLime.copy(alpha = 0.55f),
                    NeonGreen.copy(alpha = 0.25f),
                    Color.Transparent
                ),
                center = Offset(size.width / 2f, size.height / 2f)
            )
        )
    }
}

@Composable
private fun OrbEyes() {
    Row(
        horizontalArrangement = Arrangement.spacedBy(16.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        SingleEye()
        SingleEye()
    }
}

@Composable
private fun SingleEye() {
    Canvas(modifier = Modifier.size(24.dp, 16.dp)) {
        val path = Path().apply {
            moveTo(0f, size.height * 0.85f)
            cubicTo(
                size.width * 0.35f, 0f,
                size.width * 0.65f, 0f,
                size.width, size.height * 0.85f
            )
        }
        drawPath(
            path = path,
            color = EyeMintGlow,
            style = Stroke(width = 4.dp.toPx(), cap = StrokeCap.Round)
        )
        // Inner white glow overlay
        drawPath(
            path = path,
            color = Color.White,
            style = Stroke(width = 2.dp.toPx(), cap = StrokeCap.Round)
        )
    }
}

// ─── 4. Primary Action Cards ────────────────────────────────────────────────

@Composable
private fun PrimaryActionCards(
    onChatClick: () -> Unit,
    onVoiceClick: () -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // Chat Card
        PrimaryActionCard(
            modifier = Modifier.weight(1f),
            icon = Icons.Default.ChatBubbleOutline,
            title = "Chat with Guru",
            subtitle = "Ask anything about\nyour finances",
            onClick = onChatClick
        )

        // Voice Card
        PrimaryActionCard(
            modifier = Modifier.weight(1f),
            icon = Icons.Default.MicNone,
            title = "Talk with Guru",
            subtitle = "Speak and get smart\nmoney advice",
            onClick = onVoiceClick
        )
    }
}

@Composable
private fun PrimaryActionCard(
    modifier: Modifier = Modifier,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    title: String,
    subtitle: String,
    onClick: () -> Unit
) {
    Card(
        modifier = modifier
            .clip(RoundedCornerShape(24.dp))
            .clickable(onClick = onClick)
            .border(1.dp, CardBorderColor, RoundedCornerShape(24.dp)),
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(20.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Box(
                modifier = Modifier
                    .size(48.dp)
                    .clip(CircleShape)
                    .background(WallyScreenBg),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = title,
                    tint = PrimaryForestGreen,
                    modifier = Modifier.size(26.dp)
                )
            }

            Spacer(modifier = Modifier.height(14.dp))

            Text(
                text = title,
                fontFamily = PoppinsFontFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 15.sp,
                color = DarkText,
                textAlign = TextAlign.Center
            )

            Spacer(modifier = Modifier.height(4.dp))

            Text(
                text = subtitle,
                fontFamily = InterFontFamily,
                fontSize = 12.sp,
                color = SubtitleText,
                textAlign = TextAlign.Center,
                lineHeight = 16.sp
            )
        }
    }
}

// ─── 5. Quick Prompt Grid (Row of 4 vertical Cards) ─────────────────────────

@Composable
private fun QuickPromptGrid(onPromptClick: (String) -> Unit) {
    val prompts = listOf(
        PromptItem("📊", "Show my\ntop expenses", "Show my top expenses"),
        PromptItem("🐷", "Get tips to\nsave more", "Get tips to save more"),
        PromptItem("📈", "Generate\nweekly recap", "Generate weekly recap"),
        PromptItem("📅", "Bills due\nthis week", "Bills due this week")
    )

    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        prompts.forEach { item ->
            QuickPromptCard(
                modifier = Modifier.weight(1f),
                emoji = item.emoji,
                displayText = item.displayText,
                onClick = { onPromptClick(item.fullPrompt) }
            )
        }
    }
}

private data class PromptItem(
    val emoji: String,
    val displayText: String,
    val fullPrompt: String
)

@Composable
private fun QuickPromptCard(
    modifier: Modifier = Modifier,
    emoji: String,
    displayText: String,
    onClick: () -> Unit
) {
    Card(
        modifier = modifier
            .height(115.dp)
            .clip(RoundedCornerShape(18.dp))
            .clickable(onClick = onClick)
            .border(1.dp, CardBorderColor, RoundedCornerShape(18.dp)),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 6.dp, vertical = 12.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Text(
                text = emoji,
                fontSize = 22.sp
            )

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = displayText,
                fontFamily = InterFontFamily,
                fontWeight = FontWeight.SemiBold,
                fontSize = 11.sp,
                color = DarkText,
                textAlign = TextAlign.Center,
                lineHeight = 14.sp
            )
        }
    }
}

// ─── Compact Orb Avatar & Chat Item ─────────────────────────────────────────

@Composable
fun WallyGlowingOrbAvatar(sizeDp: Dp) {
    Box(
        modifier = Modifier
            .size(sizeDp)
            .clip(CircleShape)
            .background(
                Brush.linearGradient(
                    colors = listOf(NeonGreen, NeonCyan, NeonLime)
                )
            )
            .border(1.5.dp, Color.White, CircleShape),
        contentAlignment = Alignment.Center
    ) {
        Row(
            horizontalArrangement = Arrangement.spacedBy(4.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "^",
                fontFamily = PoppinsFontFamily,
                fontWeight = FontWeight.ExtraBold,
                fontSize = (sizeDp.value * 0.35f).sp,
                color = EyeMintGlow
            )
            Text(
                text = "^",
                fontFamily = PoppinsFontFamily,
                fontWeight = FontWeight.ExtraBold,
                fontSize = (sizeDp.value * 0.35f).sp,
                color = EyeMintGlow
            )
        }
    }
}

@Composable
private fun ChatBubbleItem(message: ChatMessage) {
    val isUser = message.isUser
    val bgColor = if (isUser) PrimaryForestGreen else Color.White
    val textColor = if (isUser) Color.White else DarkText

    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = if (isUser) Arrangement.End else Arrangement.Start
    ) {
        Surface(
            color = bgColor,
            shape = RoundedCornerShape(
                topStart = 20.dp,
                topEnd = 20.dp,
                bottomStart = if (isUser) 20.dp else 4.dp,
                bottomEnd = if (isUser) 4.dp else 20.dp
            ),
            border = if (!isUser) BorderStroke(1.dp, CardBorderColor) else null,
            shadowElevation = 1.dp,
            modifier = Modifier.widthIn(max = 280.dp)
        ) {
            Text(
                text = message.content,
                fontFamily = InterFontFamily,
                color = textColor,
                fontSize = 14.sp,
                lineHeight = 20.sp,
                modifier = Modifier.padding(14.dp)
            )
        }
    }
}

