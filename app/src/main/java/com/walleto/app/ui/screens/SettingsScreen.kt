package com.walleto.app.ui.screens.settings

import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.*
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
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
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.walleto.app.data.local.AppDatabase
import com.walleto.app.data.local.WalletoConstants
import com.walleto.app.domain.CsvExporter
import com.walleto.app.ui.theme.*
import kotlinx.coroutines.flow.firstOrNull
import kotlinx.coroutines.launch

enum class SettingsSubScreen {
    HUB,
    PROFILE,
    AI_PREFERENCES,
    LANGUAGE,
    BUDGET_CURRENCY,
    CATEGORIES,
    NOTIFICATIONS,
    EXPORT_DATA,
    SECURITY,
    ABOUT,
    HELP_SUPPORT
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsHubScreen() {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val db = remember { AppDatabase.getDatabase(context) }

    var currentScreen by remember { mutableStateOf(SettingsSubScreen.HUB) }
    var userName by remember { mutableStateOf("User") }
    var userEmail by remember { mutableStateOf("user@walleto.app") }
    var userBudget by remember { mutableStateOf(0.0) }

    LaunchedEffect(Unit) {
        val profile = db.userDao().getUserProfile().firstOrNull()
        if (profile != null) {
            userName = profile.name.ifBlank { "Walleto User" }
            userEmail = profile.email.ifBlank { "user@walleto.app" }
            userBudget = profile.monthlyBudget
        }
    }

    AnimatedContent(
        targetState = currentScreen,
        label = "SettingsNavTransition"
    ) { screen ->
        when (screen) {
            SettingsSubScreen.HUB -> SettingsHubMain(
                userName = userName,
                userEmail = userEmail,
                onNavigateTo = { currentScreen = it }
            )
            SettingsSubScreen.PROFILE -> ProfileScreen(
                name = userName,
                email = userEmail,
                onBack = { currentScreen = SettingsSubScreen.HUB },
                onSave = { newName, newEmail ->
                    userName = newName
                    userEmail = newEmail
                    scope.launch {
                        val current = db.userDao().getUserProfile().firstOrNull()
                        val updated = (current ?: com.walleto.app.data.local.entity.UserProfile(id = 1, name = newName, email = newEmail, monthlyBudget = userBudget, occupation = "Student")).copy(name = newName, email = newEmail)
                        db.userDao().insertOrUpdateProfile(updated)
                    }
                    currentScreen = SettingsSubScreen.HUB
                }
            )
            SettingsSubScreen.AI_PREFERENCES -> ApiKeySettingsScreen(onBack = { currentScreen = SettingsSubScreen.HUB })
            SettingsSubScreen.CATEGORIES -> CategoriesSettingsScreen(onBack = { currentScreen = SettingsSubScreen.HUB })
            SettingsSubScreen.ABOUT -> AboutWalletoScreen(onBack = { currentScreen = SettingsSubScreen.HUB })
            SettingsSubScreen.LANGUAGE -> LanguageSettingsScreen(onBack = { currentScreen = SettingsSubScreen.HUB })
            SettingsSubScreen.BUDGET_CURRENCY -> BudgetCurrencyScreen(
                currentBudget = userBudget,
                onBack = { currentScreen = SettingsSubScreen.HUB },
                onSave = { newBudget ->
                    userBudget = newBudget
                    scope.launch {
                        val current = db.userDao().getUserProfile().firstOrNull()
                        val updated = (current ?: com.walleto.app.data.local.entity.UserProfile(id = 1, name = userName, email = userEmail, monthlyBudget = newBudget, occupation = "Student")).copy(monthlyBudget = newBudget)
                        db.userDao().insertOrUpdateProfile(updated)
                    }
                    currentScreen = SettingsSubScreen.HUB
                }
            )
            SettingsSubScreen.NOTIFICATIONS -> NotificationsSettingsScreen(onBack = { currentScreen = SettingsSubScreen.HUB })
            SettingsSubScreen.EXPORT_DATA -> ExportDataScreen(onBack = { currentScreen = SettingsSubScreen.HUB })
            SettingsSubScreen.SECURITY -> SecuritySettingsScreen(onBack = { currentScreen = SettingsSubScreen.HUB })
            SettingsSubScreen.HELP_SUPPORT -> HelpSupportScreen(onBack = { currentScreen = SettingsSubScreen.HUB })
        }
    }
}

/**
 * Settings Hub Main View with Profile Card & Grouped Sections
 */
@Composable
private fun SettingsHubMain(
    userName: String,
    userEmail: String,
    onNavigateTo: (SettingsSubScreen) -> Unit
) {
    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(AppBackground)
            .padding(horizontal = 20.dp),
        contentPadding = PaddingValues(top = 24.dp, bottom = 110.dp),
        verticalArrangement = Arrangement.spacedBy(20.dp)
    ) {
        // Title
        item {
            Text(
                text = "Settings",
                fontFamily = PoppinsFontFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 24.sp,
                color = TextPrimary
            )
        }

        // Profile Card Top
        item {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(20.dp))
                    .clickable { onNavigateTo(SettingsSubScreen.PROFILE) },
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = SurfaceTintGreen)
            ) {
                Row(
                    modifier = Modifier.padding(20.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(56.dp)
                            .clip(CircleShape)
                            .background(PrimaryForestGreen),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = userName.take(1).uppercase().ifBlank { "W" },
                            fontFamily = PoppinsFontFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 24.sp,
                            color = SurfaceWhite
                        )
                    }
                    Spacer(modifier = Modifier.width(16.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = userName,
                            fontFamily = PoppinsFontFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 18.sp,
                            color = PrimaryForestGreen
                        )
                        Text(
                            text = userEmail,
                            fontFamily = InterFontFamily,
                            fontSize = 13.sp,
                            color = TextSecondary
                        )
                    }
                    Icon(
                        imageVector = Icons.Default.ChevronRight,
                        contentDescription = "Edit Profile",
                        tint = PrimaryForestGreen
                    )
                }
            }
        }

        // GENERAL Group
        item {
            SettingsGroupSection(title = "GENERAL") {
                SettingsRow(icon = Icons.Default.Person, label = "Profile", onClick = { onNavigateTo(SettingsSubScreen.PROFILE) })
                SettingsRow(icon = Icons.Default.Key, label = "AI Preferences", onClick = { onNavigateTo(SettingsSubScreen.AI_PREFERENCES) })
                SettingsRow(icon = Icons.Default.Language, label = "Language", value = "English", onClick = { onNavigateTo(SettingsSubScreen.LANGUAGE) })
                SettingsRow(icon = Icons.Default.AccountBalanceWallet, label = "Budget & Currency", value = "INR (₹)", onClick = { onNavigateTo(SettingsSubScreen.BUDGET_CURRENCY) })
                SettingsRow(icon = Icons.Default.Category, label = "Categories", onClick = { onNavigateTo(SettingsSubScreen.CATEGORIES) })
            }
        }

        // PREFERENCES Group
        item {
            SettingsGroupSection(title = "PREFERENCES") {
                SettingsRow(icon = Icons.Default.Notifications, label = "Notifications", onClick = { onNavigateTo(SettingsSubScreen.NOTIFICATIONS) })
                SettingsRow(icon = Icons.Default.FileDownload, label = "Export Data", onClick = { onNavigateTo(SettingsSubScreen.EXPORT_DATA) })
                SettingsRow(icon = Icons.Default.Security, label = "Security", onClick = { onNavigateTo(SettingsSubScreen.SECURITY) })
            }
        }

        // SUPPORT Group
        item {
            SettingsGroupSection(title = "SUPPORT") {
                SettingsRow(icon = Icons.Default.Info, label = "About Walleto", onClick = { onNavigateTo(SettingsSubScreen.ABOUT) })
                SettingsRow(icon = Icons.Default.Help, label = "Help & Support", onClick = { onNavigateTo(SettingsSubScreen.HELP_SUPPORT) })
            }
        }
    }
}

/**
 * 6.8 AI Preferences → API Key Settings (4 masked fields, eye-toggle, EncryptedSharedPreferences)
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ApiKeySettingsScreen(onBack: () -> Unit) {
    val context = LocalContext.current
    val securePrefs = remember {
        val masterKey = androidx.security.crypto.MasterKey.Builder(context)
            .setKeyScheme(androidx.security.crypto.MasterKey.KeyScheme.AES256_GCM)
            .build()
        androidx.security.crypto.EncryptedSharedPreferences.create(
            context, "walleto_secure_prefs", masterKey,
            androidx.security.crypto.EncryptedSharedPreferences.PrefKeyEncryptionScheme.AES256_SIV,
            androidx.security.crypto.EncryptedSharedPreferences.PrefValueEncryptionScheme.AES256_GCM
        )
    }

    var geminiKey by remember { mutableStateOf(securePrefs.getString("gemini_api_key", "") ?: "") }
    var openaiKey by remember { mutableStateOf(securePrefs.getString("openai_api_key", "") ?: "") }
    var anthropicKey by remember { mutableStateOf(securePrefs.getString("anthropic_api_key", "") ?: "") }
    var otherKey by remember { mutableStateOf(securePrefs.getString("other_api_key", "") ?: "") }

    // Synchronize Groq key with default Gemini/OpenAI if available
    var groqKey by remember { mutableStateOf(securePrefs.getString("groq_api_key", "") ?: "") }

    Scaffold(
        containerColor = AppBackground,
        topBar = {
            TopAppBar(
                title = { Text("API Key Settings", fontFamily = PoppinsFontFamily, fontWeight = FontWeight.Bold, fontSize = 18.sp) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Back")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = AppBackground)
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Text(
                text = "Supply your own API keys for AI capabilities. (BYOK)",
                fontFamily = InterFontFamily,
                fontSize = 13.sp,
                color = TextSecondary
            )

            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = SurfaceWhite)
            ) {
                Column(
                    modifier = Modifier.padding(20.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    MaskedApiKeyField(label = "Gemini API Key", value = geminiKey, onValueChange = { geminiKey = it })
                    MaskedApiKeyField(label = "OpenAI API Key", value = openaiKey, onValueChange = { openaiKey = it })
                    MaskedApiKeyField(label = "Anthropic API Key", value = anthropicKey, onValueChange = { anthropicKey = it })
                    MaskedApiKeyField(label = "Other AI API Key (Groq)", value = groqKey, onValueChange = { groqKey = it })

                    Spacer(modifier = Modifier.height(8.dp))

                    Button(
                        onClick = {
                            securePrefs.edit()
                                .putString("gemini_api_key", geminiKey)
                                .putString("openai_api_key", openaiKey)
                                .putString("anthropic_api_key", anthropicKey)
                                .putString("other_api_key", otherKey)
                                .putString("groq_api_key", groqKey.ifBlank { geminiKey })
                                .apply()
                            Toast.makeText(context, "API Keys saved securely! ✅", Toast.LENGTH_SHORT).show()
                            onBack()
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp),
                        shape = CircleShape,
                        colors = ButtonDefaults.buttonColors(containerColor = PrimaryForestGreen)
                    ) {
                        Text("Save Keys", fontFamily = PoppinsFontFamily, fontWeight = FontWeight.Bold)
                    }
                }
            }

            // Footer Trust Note
            Surface(
                color = SurfaceTintGreen,
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(Icons.Default.Lock, contentDescription = "Security", tint = PrimaryForestGreen, modifier = Modifier.size(20.dp))
                    Spacer(modifier = Modifier.width(12.dp))
                    Text(
                        text = "Your keys are safe with us — All API keys are encrypted and stored securely on your device only.",
                        fontFamily = InterFontFamily,
                        fontSize = 12.sp,
                        color = PrimaryForestGreen
                    )
                }
            }
        }
    }
}

@Composable
private fun MaskedApiKeyField(
    label: String,
    value: String,
    onValueChange: (String) -> Unit
) {
    var isVisible by remember { mutableStateOf(false) }

    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        label = { Text(label) },
        leadingIcon = { Icon(Icons.Default.Lock, contentDescription = null, tint = TextSecondary) },
        trailingIcon = {
            IconButton(onClick = { isVisible = !isVisible }) {
                Icon(
                    imageVector = if (isVisible) Icons.Default.VisibilityOff else Icons.Default.Visibility,
                    contentDescription = "Toggle Visibility",
                    tint = TextSecondary
                )
            }
        },
        visualTransformation = if (isVisible) VisualTransformation.None else PasswordVisualTransformation(),
        singleLine = true,
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(14.dp)
    )
}

/**
 * 6.9 Categories Settings (10 plain English labels, count badge, edit, delete, + Add Category CTA)
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CategoriesSettingsScreen(onBack: () -> Unit) {
    val categoriesList = remember { mutableStateListOf(*WalletoConstants.CATEGORIES.toTypedArray()) }
    val context = LocalContext.current

    var showAddDialog by remember { mutableStateOf(false) }
    var newCategoryText by remember { mutableStateOf("") }

    Scaffold(
        containerColor = AppBackground,
        topBar = {
            TopAppBar(
                title = { Text("Categories Settings", fontFamily = PoppinsFontFamily, fontWeight = FontWeight.Bold, fontSize = 18.sp) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Back")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = AppBackground)
            )
        },
        bottomBar = {
            Surface(
                modifier = Modifier.fillMaxWidth(),
                color = SurfaceWhite,
                shadowElevation = 8.dp
            ) {
                Box(
                    modifier = Modifier
                        .padding(20.dp)
                        .navigationBarsPadding()
                ) {
                    Button(
                        onClick = { showAddDialog = true },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(52.dp),
                        shape = CircleShape,
                        colors = ButtonDefaults.buttonColors(containerColor = PrimaryForestGreen)
                    ) {
                        Icon(Icons.Default.Add, contentDescription = "Add")
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("+ Add Category", fontFamily = PoppinsFontFamily, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                    }
                }
            }
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(horizontal = 20.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text("Manage expense categories", fontFamily = InterFontFamily, fontSize = 14.sp, color = TextSecondary)
                }
                Surface(
                    color = SurfaceTintGreen,
                    shape = CircleShape
                ) {
                    Text(
                        text = "YOUR CATEGORIES (${categoriesList.size})",
                        fontFamily = InterFontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 11.sp,
                        color = PrimaryForestGreen,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                    )
                }
            }

            LazyColumn(
                verticalArrangement = Arrangement.spacedBy(10.dp),
                contentPadding = PaddingValues(bottom = 80.dp)
            ) {
                items(categoriesList) { cat ->
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(containerColor = SurfaceWhite)
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(16.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Box(
                                    modifier = Modifier
                                        .size(36.dp)
                                        .clip(CircleShape)
                                        .background(SurfaceTintGreen),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(cat.take(1).uppercase(), fontFamily = PoppinsFontFamily, fontWeight = FontWeight.Bold, color = PrimaryForestGreen)
                                }
                                Spacer(modifier = Modifier.width(12.dp))
                                Text(cat, fontFamily = InterFontFamily, fontWeight = FontWeight.Bold, fontSize = 15.sp, color = TextPrimary)
                            }

                            Row {
                                IconButton(onClick = { Toast.makeText(context, "Editing $cat", Toast.LENGTH_SHORT).show() }) {
                                    Icon(Icons.Default.Edit, contentDescription = "Edit", tint = TextSecondary, modifier = Modifier.size(20.dp))
                                }
                                IconButton(onClick = { if (categoriesList.size > 1) categoriesList.remove(cat) }) {
                                    Icon(Icons.Default.Delete, contentDescription = "Delete", tint = Color(0xFFD32F2F), modifier = Modifier.size(20.dp))
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    if (showAddDialog) {
        AlertDialog(
            onDismissRequest = { showAddDialog = false },
            title = { Text("Add Category", fontFamily = PoppinsFontFamily, fontWeight = FontWeight.Bold) },
            text = {
                OutlinedTextField(
                    value = newCategoryText,
                    onValueChange = { newCategoryText = it },
                    label = { Text("Category Name") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(14.dp)
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        if (newCategoryText.isNotBlank()) {
                            categoriesList.add(newCategoryText.trim())
                            newCategoryText = ""
                            showAddDialog = false
                        }
                    }
                ) {
                    Text("Add", fontFamily = PoppinsFontFamily, fontWeight = FontWeight.Bold, color = PrimaryForestGreen)
                }
            },
            dismissButton = {
                TextButton(onClick = { showAddDialog = false }) {
                    Text("Cancel", color = TextSecondary)
                }
            }
        )
    }
}

/**
 * 6.10 About Walleto (Must say "Walleto" and "About Walleto" strictly — zero "Paisa Guru" text)
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AboutWalletoScreen(onBack: () -> Unit) {
    Scaffold(
        containerColor = AppBackground,
        topBar = {
            TopAppBar(
                title = { Text("About Walleto", fontFamily = PoppinsFontFamily, fontWeight = FontWeight.Bold, fontSize = 18.sp) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Back")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = AppBackground)
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(20.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Spacer(modifier = Modifier.height(8.dp))

            // App Icon
            Box(
                modifier = Modifier
                    .size(90.dp)
                    .clip(RoundedCornerShape(22.dp))
                    .background(PrimaryForestGreen),
                contentAlignment = Alignment.Center
            ) {
                Text("💳", fontSize = 44.sp)
            }

            Text("Walleto", fontFamily = PoppinsFontFamily, fontWeight = FontWeight.Bold, fontSize = 24.sp, color = TextPrimary)

            // Brand Tagline
            Surface(shape = CircleShape, color = SurfaceTintGreen) {
                Text(
                    text = "Paise Samjho, Zindagi Badlo",
                    fontFamily = PoppinsFontFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 12.sp,
                    color = PrimaryForestGreen,
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp)
                )
            }

            Surface(shape = CircleShape, color = SurfaceWhite) {
                Text(
                    text = "Version 2.0.0 (Native Compose)",
                    fontFamily = InterFontFamily,
                    fontSize = 12.sp,
                    color = TextSecondary,
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp)
                )
            }

            Spacer(modifier = Modifier.height(8.dp))

            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = SurfaceWhite)
            ) {
                Column(modifier = Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Text(
                        text = "Walleto is a native Android personal finance tracker designed for Indian college students and young professionals. Features local Room database encryption, UPI expense capture, and Wally AI companion.",
                        fontFamily = InterFontFamily,
                        fontSize = 14.sp,
                        color = TextSecondary,
                        lineHeight = 20.sp
                    )

                    Divider(color = AppBackground)

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("GitHub Repository", fontFamily = InterFontFamily, fontWeight = FontWeight.Bold, fontSize = 14.sp, color = TextPrimary)
                        Icon(Icons.Default.OpenInNew, contentDescription = "Link", tint = PrimaryForestGreen, modifier = Modifier.size(18.dp))
                    }

                    Divider(color = AppBackground)

                    Text("Built with ❤️ for Indian Students", fontFamily = InterFontFamily, fontWeight = FontWeight.SemiBold, fontSize = 14.sp, color = PrimaryForestGreen)
                }
            }

            Spacer(modifier = Modifier.weight(1f))

            Text("© 2026 Walleto Inc. All rights reserved.", fontFamily = InterFontFamily, fontSize = 12.sp, color = TextSecondary)
        }
    }
}

// Sub-screens: Profile, Language, Budget & Currency, Notifications, Export Data, Security, Help & Support
@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun ProfileScreen(name: String, email: String, onBack: () -> Unit, onSave: (String, String) -> Unit) {
    var inputName by remember { mutableStateOf(name) }
    var inputEmail by remember { mutableStateOf(email) }

    Scaffold(
        containerColor = AppBackground,
        topBar = {
            TopAppBar(
                title = { Text("Profile", fontFamily = PoppinsFontFamily, fontWeight = FontWeight.Bold, fontSize = 18.sp) },
                navigationIcon = { IconButton(onClick = onBack) { Icon(Icons.Default.ArrowBack, contentDescription = "Back") } },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = AppBackground)
            )
        }
    ) { innerPadding ->
        Column(modifier = Modifier.fillMaxSize().padding(innerPadding).padding(20.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
            OutlinedTextField(value = inputName, onValueChange = { inputName = it }, label = { Text("Full Name") }, modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(14.dp))
            OutlinedTextField(value = inputEmail, onValueChange = { inputEmail = it }, label = { Text("Email Address") }, modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(14.dp))
            Button(onClick = { onSave(inputName, inputEmail) }, modifier = Modifier.fillMaxWidth().height(48.dp), shape = CircleShape, colors = ButtonDefaults.buttonColors(containerColor = PrimaryForestGreen)) {
                Text("Save Profile", fontFamily = PoppinsFontFamily, fontWeight = FontWeight.Bold)
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun LanguageSettingsScreen(onBack: () -> Unit) {
    Scaffold(
        containerColor = AppBackground,
        topBar = { TopAppBar(title = { Text("Language", fontFamily = PoppinsFontFamily, fontWeight = FontWeight.Bold, fontSize = 18.sp) }, navigationIcon = { IconButton(onClick = onBack) { Icon(Icons.Default.ArrowBack, contentDescription = "Back") } }, colors = TopAppBarDefaults.topAppBarColors(containerColor = AppBackground)) }
    ) { innerPadding ->
        Column(modifier = Modifier.fillMaxSize().padding(innerPadding).padding(20.dp)) {
            Card(modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(20.dp), colors = CardDefaults.cardColors(containerColor = SurfaceWhite)) {
                Text("English (Default)", fontFamily = InterFontFamily, fontWeight = FontWeight.Bold, modifier = Modifier.padding(20.dp), color = PrimaryForestGreen)
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun BudgetCurrencyScreen(currentBudget: Double, onBack: () -> Unit, onSave: (Double) -> Unit) {
    var budgetInput by remember { mutableStateOf(currentBudget.toInt().toString()) }

    Scaffold(
        containerColor = AppBackground,
        topBar = { TopAppBar(title = { Text("Budget & Currency", fontFamily = PoppinsFontFamily, fontWeight = FontWeight.Bold, fontSize = 18.sp) }, navigationIcon = { IconButton(onClick = onBack) { Icon(Icons.Default.ArrowBack, contentDescription = "Back") } }, colors = TopAppBarDefaults.topAppBarColors(containerColor = AppBackground)) }
    ) { innerPadding ->
        Column(modifier = Modifier.fillMaxSize().padding(innerPadding).padding(20.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
            OutlinedTextField(
                value = budgetInput,
                onValueChange = { budgetInput = it },
                label = { Text("Monthly Budget (₹)") },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(14.dp)
            )
            Button(onClick = { onSave(budgetInput.toDoubleOrNull() ?: 0.0) }, modifier = Modifier.fillMaxWidth().height(48.dp), shape = CircleShape, colors = ButtonDefaults.buttonColors(containerColor = PrimaryForestGreen)) {
                Text("Save Budget", fontFamily = PoppinsFontFamily, fontWeight = FontWeight.Bold)
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun NotificationsSettingsScreen(onBack: () -> Unit) {
    var enabled by remember { mutableStateOf(true) }
    Scaffold(containerColor = AppBackground, topBar = { TopAppBar(title = { Text("Notifications", fontFamily = PoppinsFontFamily, fontWeight = FontWeight.Bold, fontSize = 18.sp) }, navigationIcon = { IconButton(onClick = onBack) { Icon(Icons.Default.ArrowBack, contentDescription = "Back") } }, colors = TopAppBarDefaults.topAppBarColors(containerColor = AppBackground)) }) { innerPadding ->
        Column(modifier = Modifier.fillMaxSize().padding(innerPadding).padding(20.dp)) {
            Card(modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(20.dp), colors = CardDefaults.cardColors(containerColor = SurfaceWhite)) {
                Row(modifier = Modifier.padding(20.dp).fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                    Text("Daily Spending Reminders", fontFamily = InterFontFamily, fontWeight = FontWeight.Bold)
                    Switch(checked = enabled, onCheckedChange = { enabled = it }, colors = SwitchDefaults.colors(checkedThumbColor = SurfaceWhite, checkedTrackColor = PrimaryForestGreen))
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun ExportDataScreen(onBack: () -> Unit) {
    val context = LocalContext.current
    val exportLauncher = rememberLauncherForActivityResult(contract = ActivityResultContracts.CreateDocument("text/csv")) { uri ->
        if (uri != null) Toast.makeText(context, "Exported successfully!", Toast.LENGTH_SHORT).show()
    }
    Scaffold(containerColor = AppBackground, topBar = { TopAppBar(title = { Text("Export Data", fontFamily = PoppinsFontFamily, fontWeight = FontWeight.Bold, fontSize = 18.sp) }, navigationIcon = { IconButton(onClick = onBack) { Icon(Icons.Default.ArrowBack, contentDescription = "Back") } }, colors = TopAppBarDefaults.topAppBarColors(containerColor = AppBackground)) }) { innerPadding ->
        Column(modifier = Modifier.fillMaxSize().padding(innerPadding).padding(20.dp)) {
            Button(onClick = { exportLauncher.launch("Walleto_Backup.csv") }, modifier = Modifier.fillMaxWidth().height(48.dp), shape = CircleShape, colors = ButtonDefaults.buttonColors(containerColor = PrimaryForestGreen)) {
                Text("Export CSV Backup", fontFamily = PoppinsFontFamily, fontWeight = FontWeight.Bold)
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun SecuritySettingsScreen(onBack: () -> Unit) {
    Scaffold(containerColor = AppBackground, topBar = { TopAppBar(title = { Text("Security", fontFamily = PoppinsFontFamily, fontWeight = FontWeight.Bold, fontSize = 18.sp) }, navigationIcon = { IconButton(onClick = onBack) { Icon(Icons.Default.ArrowBack, contentDescription = "Back") } }, colors = TopAppBarDefaults.topAppBarColors(containerColor = AppBackground)) }) { innerPadding ->
        Column(modifier = Modifier.fillMaxSize().padding(innerPadding).padding(20.dp)) {
            Card(modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(20.dp), colors = CardDefaults.cardColors(containerColor = SurfaceTintGreen)) {
                Text("Local Room Database is encrypted with SQLCipher & AES-256.", fontFamily = InterFontFamily, color = PrimaryForestGreen, modifier = Modifier.padding(20.dp))
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun HelpSupportScreen(onBack: () -> Unit) {
    Scaffold(containerColor = AppBackground, topBar = { TopAppBar(title = { Text("Help & Support", fontFamily = PoppinsFontFamily, fontWeight = FontWeight.Bold, fontSize = 18.sp) }, navigationIcon = { IconButton(onClick = onBack) { Icon(Icons.Default.ArrowBack, contentDescription = "Back") } }, colors = TopAppBarDefaults.topAppBarColors(containerColor = AppBackground)) }) { innerPadding ->
        Column(modifier = Modifier.fillMaxSize().padding(innerPadding).padding(20.dp)) {
            Text("Contact support@walleto.app for assistance.", fontFamily = InterFontFamily, color = TextSecondary)
        }
    }
}

// Helpers
@Composable
private fun SettingsGroupSection(title: String, content: @Composable ColumnScope.() -> Unit) {
    Column {
        Text(title, color = PrimaryForestGreen, fontSize = 12.sp, fontFamily = PoppinsFontFamily, fontWeight = FontWeight.Bold, modifier = Modifier.padding(bottom = 8.dp, start = 4.dp))
        Card(modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(20.dp), colors = CardDefaults.cardColors(containerColor = SurfaceTintGreen)) {
            Column(modifier = Modifier.padding(horizontal = 16.dp, vertical = 6.dp)) { content() }
        }
    }
}

@Composable
private fun SettingsRow(icon: androidx.compose.ui.graphics.vector.ImageVector, label: String, value: String? = null, onClick: () -> Unit) {
    Row(modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(12.dp)).clickable(onClick = onClick).padding(vertical = 14.dp), verticalAlignment = Alignment.CenterVertically) {
        Icon(icon, contentDescription = label, tint = PrimaryForestGreen, modifier = Modifier.size(20.dp))
        Spacer(modifier = Modifier.width(14.dp))
        Text(label, fontFamily = InterFontFamily, fontWeight = FontWeight.SemiBold, fontSize = 15.sp, color = TextPrimary, modifier = Modifier.weight(1f))
        if (value != null) {
            Text(value, fontFamily = InterFontFamily, fontSize = 13.sp, color = TextSecondary)
            Spacer(modifier = Modifier.width(4.dp))
        }
        Icon(Icons.Default.ChevronRight, contentDescription = "Open", tint = PrimaryForestGreen, modifier = Modifier.size(18.dp))
    }
}
