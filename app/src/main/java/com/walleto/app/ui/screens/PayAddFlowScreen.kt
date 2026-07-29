package com.walleto.app.ui.screens

import android.content.Intent
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.*
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.walleto.app.data.local.WalletoConstants
import com.walleto.app.ui.theme.*

enum class FlowMode {
    PAY,
    ADD,
    ADD_GOAL
}

val GOAL_ICONS = listOf("🎯", "✈️", "💻", "🎓", "📱", "🚗", "🏠", "🎁", "🛵", "🎧", "🏋️", "👟")

val UPI_APPS = listOf(
    UpiAppInfo("Google Pay", "com.google.android.apps.nbu.paisa.user", "🌐"),
    UpiAppInfo("PhonePe", "com.phonepe.app", "🟪"),
    UpiAppInfo("Paytm", "net.one97.paytm", "🟦"),
    UpiAppInfo("BHIM", "in.org.npci.upiapp", "🟧"),
    UpiAppInfo("Amazon Pay", "com.amazon.mShop.android.shopping", "🟩"),
    UpiAppInfo("Any Other App", "", "📱")
)

data class UpiAppInfo(val name: String, val packageName: String, val iconEmoji: String)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PayAddFlowScreen(
    initialMode: FlowMode = FlowMode.PAY,
    viewModel: AddTransactionViewModel,
    onNavigateBack: () -> Unit
) {
    val state by viewModel.uiState.collectAsState()
    val context = LocalContext.current

    var currentMode by remember { mutableStateOf(initialMode) }
    var showUpiAppPicker by remember { mutableStateOf(false) }

    // Goal creation local states
    var goalTitle by remember { mutableStateOf("") }
    var goalTargetAmount by remember { mutableStateOf("") }
    var goalSelectedIcon by remember { mutableStateOf("🎯") }

    val apiKey = remember {
        try {
            val masterKey = androidx.security.crypto.MasterKey.Builder(context)
                .setKeyScheme(androidx.security.crypto.MasterKey.KeyScheme.AES256_GCM)
                .build()
            val prefs = androidx.security.crypto.EncryptedSharedPreferences.create(
                context, "walleto_secure_prefs", masterKey,
                androidx.security.crypto.EncryptedSharedPreferences.PrefKeyEncryptionScheme.AES256_SIV,
                androidx.security.crypto.EncryptedSharedPreferences.PrefValueEncryptionScheme.AES256_GCM
            )
            prefs.getString("groq_api_key", "") ?: ""
        } catch (e: Exception) {
            ""
        }
    }

    val photoPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia(),
        onResult = { uri: Uri? ->
            if (uri != null) {
                viewModel.processScreenshot(uri, apiKey)
            }
        }
    )

    val upiIntentLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.StartActivityForResult(),
        onResult = {
            // Returned from UPI payment app handoff — surface screenshot or manual capture option
            showUpiAppPicker = false
        }
    )

    Scaffold(
        containerColor = AppBackground,
        topBar = {
            CenterAlignedTopAppBar(
                title = {
                    Text(
                        text = when (currentMode) {
                            FlowMode.PAY -> "Pay via UPI"
                            FlowMode.ADD -> "Add Transaction"
                            FlowMode.ADD_GOAL -> "New Savings Goal"
                        },
                        fontFamily = PoppinsFontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 18.sp,
                        color = TextPrimary
                    )
                },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) {
                        Icon(Icons.Default.Close, contentDescription = "Close", tint = TextPrimary)
                    }
                },
                colors = TopAppBarDefaults.centerAlignedTopAppBarColors(containerColor = AppBackground)
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(horizontal = 20.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Mode Segmented Control
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(20.dp))
                    .background(SurfaceWhite)
                    .padding(4.dp),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                listOf(
                    FlowMode.PAY to "Pay",
                    FlowMode.ADD to "Add",
                    FlowMode.ADD_GOAL to "Goal"
                ).forEach { (mode, label) ->
                    val isSelected = currentMode == mode
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(16.dp))
                            .background(if (isSelected) PrimaryForestGreen else Color.Transparent)
                            .clickable { currentMode = mode }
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

            AnimatedContent(
                targetState = currentMode,
                label = "FlowContent"
            ) { mode ->
                when (mode) {
                    FlowMode.PAY -> {
                        Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
                            // Step 1: UPI App Picker Card
                            Card(
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(20.dp),
                                colors = CardDefaults.cardColors(containerColor = SurfaceWhite)
                            ) {
                                Column(modifier = Modifier.padding(20.dp)) {
                                    Text(
                                        text = "Select UPI Payment App",
                                        fontFamily = PoppinsFontFamily,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 16.sp,
                                        color = TextPrimary
                                    )
                                    Spacer(modifier = Modifier.height(12.dp))

                                    UPI_APPS.chunked(3).forEach { rowApps ->
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                                        ) {
                                            rowApps.forEach { app ->
                                                Surface(
                                                    modifier = Modifier
                                                        .weight(1f)
                                                        .clip(RoundedCornerShape(14.dp))
                                                        .clickable {
                                                            showUpiAppPicker = false
                                                            // Persist pending payment flag to disk before external app handoff
                                                            val prefs = com.walleto.app.data.local.PreferenceManager(context)
                                                            prefs.setPendingPaymentCapture(true)

                                                            val intent = Intent(Intent.ACTION_VIEW, Uri.parse("upi://pay"))
                                                            if (app.packageName.isNotEmpty()) {
                                                                intent.setPackage(app.packageName)
                                                            }
                                                            try {
                                                                upiIntentLauncher.launch(intent)
                                                            } catch (e: Exception) {
                                                                val genericIntent = Intent(Intent.ACTION_VIEW, Uri.parse("upi://pay"))
                                                                try {
                                                                    upiIntentLauncher.launch(genericIntent)
                                                                } catch (ex: Exception) {
                                                                    // Fallback
                                                                }
                                                            }
                                                        },
                                                    color = SurfaceTintGreen,
                                                    shape = RoundedCornerShape(14.dp)
                                                ) {
                                                    Column(
                                                        modifier = Modifier.padding(12.dp),
                                                        horizontalAlignment = Alignment.CenterHorizontally
                                                    ) {
                                                        Text(app.iconEmoji, fontSize = 24.sp)
                                                        Spacer(modifier = Modifier.height(4.dp))
                                                        Text(
                                                            text = app.name,
                                                            fontFamily = InterFontFamily,
                                                            fontSize = 11.sp,
                                                            fontWeight = FontWeight.SemiBold,
                                                            color = PrimaryForestGreen
                                                        )
                                                    }
                                                }
                                            }
                                        }
                                        Spacer(modifier = Modifier.height(8.dp))
                                    }
                                }
                            }

                            // Capture options: Screenshot OCR or Manual entry
                            Text(
                                text = "Capture Payment Record",
                                fontFamily = PoppinsFontFamily,
                                fontWeight = FontWeight.Bold,
                                fontSize = 16.sp,
                                color = TextPrimary
                            )

                            TransactionEntryForm(
                                state = state,
                                viewModel = viewModel,
                                apiKey = apiKey,
                                photoPickerLauncher = photoPickerLauncher,
                                onSave = { type ->
                                    viewModel.saveTransaction(type, onNavigateBack)
                                }
                            )
                        }
                    }
                    FlowMode.ADD -> {
                        Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
                            Text(
                                text = "Record Cash / Missed Expense",
                                fontFamily = PoppinsFontFamily,
                                fontWeight = FontWeight.Bold,
                                fontSize = 16.sp,
                                color = TextPrimary
                            )

                            TransactionEntryForm(
                                state = state,
                                viewModel = viewModel,
                                apiKey = apiKey,
                                photoPickerLauncher = photoPickerLauncher,
                                onSave = { type ->
                                    viewModel.saveTransaction(type, onNavigateBack)
                                }
                            )
                        }
                    }
                    FlowMode.ADD_GOAL -> {
                        Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
                            Card(
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(20.dp),
                                colors = CardDefaults.cardColors(containerColor = SurfaceWhite)
                            ) {
                                Column(modifier = Modifier.padding(20.dp)) {
                                    Text(
                                        text = "Goal Details",
                                        fontFamily = PoppinsFontFamily,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 16.sp,
                                        color = TextPrimary
                                    )
                                    Spacer(modifier = Modifier.height(16.dp))

                                    Text(
                                        text = "Select Goal Icon",
                                        fontFamily = InterFontFamily,
                                        fontSize = 13.sp,
                                        color = TextSecondary
                                    )
                                    Spacer(modifier = Modifier.height(8.dp))

                                    LazyVerticalGrid(
                                        columns = GridCells.Fixed(6),
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .height(100.dp),
                                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                                        verticalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        items(GOAL_ICONS) { icon ->
                                            val isSelected = goalSelectedIcon == icon
                                            Box(
                                                modifier = Modifier
                                                    .size(40.dp)
                                                    .clip(CircleShape)
                                                    .background(if (isSelected) SurfaceTintGreen else AppBackground)
                                                    .border(
                                                        width = if (isSelected) 2.dp else 0.dp,
                                                        color = if (isSelected) PrimaryForestGreen else Color.Transparent,
                                                        shape = CircleShape
                                                    )
                                                    .clickable { goalSelectedIcon = icon },
                                                contentAlignment = Alignment.Center
                                            ) {
                                                Text(icon, fontSize = 20.sp)
                                            }
                                        }
                                    }

                                    Spacer(modifier = Modifier.height(16.dp))

                                    OutlinedTextField(
                                        value = goalTitle,
                                        onValueChange = { goalTitle = it },
                                        label = { Text("Goal Name (e.g. New Laptop)") },
                                        singleLine = true,
                                        modifier = Modifier.fillMaxWidth(),
                                        shape = RoundedCornerShape(14.dp)
                                    )

                                    Spacer(modifier = Modifier.height(12.dp))

                                    OutlinedTextField(
                                        value = goalTargetAmount,
                                        onValueChange = { goalTargetAmount = it },
                                        label = { Text("Target Amount (₹)") },
                                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                        singleLine = true,
                                        modifier = Modifier.fillMaxWidth(),
                                        shape = RoundedCornerShape(14.dp)
                                    )

                                    Spacer(modifier = Modifier.height(20.dp))

                                    Button(
                                        onClick = {
                                            val target = goalTargetAmount.toDoubleOrNull()
                                            if (goalTitle.isNotBlank() && target != null && target > 0) {
                                                viewModel.saveGoal(goalTitle, target, goalSelectedIcon, onNavigateBack)
                                            }
                                        },
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .height(52.dp),
                                        colors = ButtonDefaults.buttonColors(containerColor = PrimaryForestGreen),
                                        shape = CircleShape,
                                        enabled = goalTitle.isNotBlank() && (goalTargetAmount.toDoubleOrNull() ?: 0.0) > 0
                                    ) {
                                        Text(
                                            text = "Create Goal",
                                            fontFamily = PoppinsFontFamily,
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 16.sp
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

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TransactionEntryForm(
    state: AddTxState,
    viewModel: AddTransactionViewModel,
    apiKey: String,
    photoPickerLauncher: androidx.activity.result.ActivityResultLauncher<androidx.activity.result.PickVisualMediaRequest>,
    onSave: (String) -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = SurfaceWhite)
    ) {
        Column(modifier = Modifier.padding(20.dp)) {
            // OCR Launcher Button
            OutlinedButton(
                onClick = {
                    photoPickerLauncher.launch(
                        androidx.activity.result.PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                    )
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp),
                shape = CircleShape,
                colors = ButtonDefaults.outlinedButtonColors(contentColor = PrimaryForestGreen)
            ) {
                Icon(Icons.Default.CameraAlt, contentDescription = "OCR Screenshot", modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "Scan Receipt / Screenshot (OCR)",
                    fontFamily = InterFontFamily,
                    fontWeight = FontWeight.SemiBold
                )
            }

            if (state.isProcessingOcr) {
                Spacer(modifier = Modifier.height(12.dp))
                LinearProgressIndicator(modifier = Modifier.fillMaxWidth(), color = PrimaryForestGreen)
                Text(
                    text = "Reading text from screenshot...",
                    fontFamily = InterFontFamily,
                    color = TextSecondary,
                    fontSize = 12.sp,
                    modifier = Modifier.padding(top = 4.dp)
                )
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Amount field
            OutlinedTextField(
                value = state.amount,
                onValueChange = { viewModel.updateAmount(it) },
                label = { Text("Amount (₹)") },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                singleLine = true,
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(14.dp)
            )

            Spacer(modifier = Modifier.height(12.dp))

            // Merchant / Payee field
            OutlinedTextField(
                value = state.merchantName,
                onValueChange = { viewModel.updateMerchant(it) },
                label = { Text("Merchant / Paid To") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(14.dp)
            )

            Spacer(modifier = Modifier.height(16.dp))

            // Category Auto-Prediction & Chip Display
            if (state.isPredictingCategory) {
                LinearProgressIndicator(modifier = Modifier.fillMaxWidth(), color = PrimaryForestGreen)
                Text(
                    text = "AI predicting category...",
                    fontFamily = InterFontFamily,
                    color = TextSecondary,
                    fontSize = 12.sp,
                    modifier = Modifier.padding(top = 4.dp)
                )
            } else {
                Text(
                    text = "Category",
                    fontFamily = InterFontFamily,
                    fontWeight = FontWeight.Medium,
                    fontSize = 13.sp,
                    color = TextSecondary
                )
                Spacer(modifier = Modifier.height(6.dp))

                var showCategoryMenu by remember { mutableStateOf(false) }

                Surface(
                    color = SurfaceTintGreen,
                    shape = CircleShape,
                    modifier = Modifier
                        .clip(CircleShape)
                        .clickable { showCategoryMenu = true }
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            Icons.Default.AutoAwesome,
                            contentDescription = "Category",
                            tint = PrimaryForestGreen,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = state.predictedCategory ?: state.selectedCategory,
                            fontFamily = InterFontFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 13.sp,
                            color = PrimaryForestGreen
                        )
                        if (state.isAutoPredicted) {
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = "(Auto)",
                                fontFamily = InterFontFamily,
                                fontSize = 11.sp,
                                color = TextSecondary
                            )
                        }
                        Icon(
                            Icons.Default.ArrowDropDown,
                            contentDescription = "Expand",
                            tint = PrimaryForestGreen
                        )
                    }

                    DropdownMenu(
                        expanded = showCategoryMenu,
                        onDismissRequest = { showCategoryMenu = false }
                    ) {
                        WalletoConstants.CATEGORIES.forEach { category ->
                            DropdownMenuItem(
                                text = { Text(category, fontFamily = InterFontFamily) },
                                onClick = {
                                    viewModel.updateCategory(category)
                                    showCategoryMenu = false
                                }
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            // Action CTAs (SPENT vs ADDED)
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                Button(
                    onClick = { onSave("SPENT") },
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = PrimaryForestGreen),
                    shape = CircleShape,
                    enabled = state.amount.isNotBlank() && state.merchantName.isNotBlank()
                ) {
                    Text(
                        text = "Save Spent",
                        fontFamily = PoppinsFontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 14.sp
                    )
                }

                OutlinedButton(
                    onClick = { onSave("ADDED") },
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp),
                    shape = CircleShape,
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = PrimaryForestGreen),
                    enabled = state.amount.isNotBlank() && state.merchantName.isNotBlank()
                ) {
                    Text(
                        text = "Save Income",
                        fontFamily = PoppinsFontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 14.sp
                    )
                }
            }
        }
    }
}
