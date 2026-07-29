package com.walleto.app.ui.screens.onboarding

import androidx.compose.animation.*
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.walleto.app.R
import com.walleto.app.ui.theme.*

// Colors matching exact reference mockup
private val CreamBackground = Color(0xFFFBF9F4)
private val DarkGreenText = Color(0xFF0F5E3E)
private val LightGreenGlow = Color(0xFFEAF6EB)
private val BorderColor = Color(0xFFE5E7EB)
private val TextMain = Color(0xFF111827)
private val TextMuted = Color(0xFF6B7280)

/**
 * Screen 1: Startup / Get Started
 */
@Composable
fun GetStartedScreen(
    onGetStarted: () -> Unit,
    onLoginClick: () -> Unit
) {
    Scaffold(containerColor = CreamBackground) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(horizontal = 28.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Spacer(modifier = Modifier.height(90.dp))

            // Sticker Mascot with light green circular background glow
            Box(
                modifier = Modifier.size(230.dp),
                contentAlignment = Alignment.Center
            ) {
                Box(
                    modifier = Modifier
                        .size(200.dp)
                        .clip(CircleShape)
                        .background(LightGreenGlow)
                )
                Image(
                    painter = painterResource(id = R.drawable.ic_mascot),
                    contentDescription = "Mascot",
                    modifier = Modifier.size(230.dp)
                )
            }

            Spacer(modifier = Modifier.height(40.dp))

            // Title
            Text(
                text = "Paisa samjho,\nzindagi badlo",
                fontSize = 38.sp,
                fontWeight = FontWeight.ExtraBold,
                fontFamily = PoppinsFontFamily,
                color = TextMain,
                textAlign = TextAlign.Center,
                lineHeight = 44.sp
            )

            Spacer(modifier = Modifier.height(16.dp))

            // Subtitle
            Text(
                text = "Your smart money companion\nfor everyday finances.",
                color = TextMuted,
                textAlign = TextAlign.Center,
                fontSize = 16.sp,
                lineHeight = 22.sp,
                fontFamily = InterFontFamily
            )

            Spacer(modifier = Modifier.weight(1f))

            // Primary Button
            Button(
                onClick = onGetStarted,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(62.dp),
                shape = RoundedCornerShape(18.dp),
                colors = ButtonDefaults.buttonColors(containerColor = DarkGreenText)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Get Started",
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold,
                        fontFamily = PoppinsFontFamily,
                        color = Color.White
                    )
                    Spacer(modifier = Modifier.weight(1f))
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                        contentDescription = "Arrow",
                        tint = Color.White,
                        modifier = Modifier.size(22.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            // Login Link
            val loginAnnotatedString = buildAnnotatedString {
                withStyle(style = SpanStyle(color = TextMuted, fontSize = 14.sp, fontFamily = InterFontFamily)) {
                    append("Already have an account? ")
                }
                withStyle(style = SpanStyle(color = DarkGreenText, fontWeight = FontWeight.Bold, fontSize = 14.sp, fontFamily = InterFontFamily)) {
                    append("Log in")
                }
            }
            Text(
                text = loginAnnotatedString,
                modifier = Modifier.clickable(onClick = onLoginClick)
            )

            Spacer(modifier = Modifier.height(40.dp))

            // Pager Indicator (3 dots)
            Row(
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(10.dp)
                        .clip(CircleShape)
                        .background(DarkGreenText)
                )
                Box(
                    modifier = Modifier
                        .size(10.dp)
                        .clip(CircleShape)
                        .background(Color.LightGray)
                )
                Box(
                    modifier = Modifier
                        .size(10.dp)
                        .clip(CircleShape)
                        .background(Color.LightGray)
                )
            }

            Spacer(modifier = Modifier.height(20.dp))
        }
    }
}

// ─── Reusable Onboarding Components ──────────────────────────────────────────

// ─── Reusable Onboarding Components ──────────────────────────────────────────

/** Top Bar with single back button */
@Composable
private fun OnboardingTopBar(onBackClick: (() -> Unit)? = null) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        if (onBackClick != null) {
            IconButton(onClick = onBackClick) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                    contentDescription = "Back",
                    tint = TextMain,
                    modifier = Modifier.size(24.dp)
                )
            }
        } else {
            Spacer(modifier = Modifier.size(48.dp))
        }
    }
}

/** 2-step Progress Dots */
@Composable
private fun ProgressDots(step: Int) {
    Row(
        horizontalArrangement = Arrangement.spacedBy(10.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(10.dp)
                .clip(CircleShape)
                .background(if (step == 1) DarkGreenText else Color.LightGray)
        )
        Box(
            modifier = Modifier
                .size(10.dp)
                .clip(CircleShape)
                .background(if (step == 2) DarkGreenText else Color.LightGray)
        )
    }
}

/** Mascot / Guru Illustration Component */
@Composable
private fun GuruIllustration() {
    Box(
        modifier = Modifier.size(160.dp),
        contentAlignment = Alignment.Center
    ) {
        Box(
            modifier = Modifier
                .size(140.dp)
                .clip(CircleShape)
                .background(LightGreenGlow)
        )
        Image(
            painter = painterResource(id = R.drawable.ic_mascot),
            contentDescription = "Mascot",
            modifier = Modifier.size(160.dp)
        )
    }
}

/** Bottom Pinned Primary CTA Button (Scaffold bottomBar slot) */
@Composable
private fun PinnedContinueButton(
    text: String,
    onClick: () -> Unit,
    enabled: Boolean = true
) {
    Surface(
        color = CreamBackground,
        modifier = Modifier.fillMaxWidth()
    ) {
        Box(
            modifier = Modifier
                .padding(horizontal = 24.dp, vertical = 24.dp)
                .navigationBarsPadding()
        ) {
            Button(
                onClick = onClick,
                enabled = enabled,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(64.dp),
                shape = RoundedCornerShape(22.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = DarkGreenText,
                    disabledContainerColor = DarkGreenText.copy(alpha = 0.5f)
                )
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = text,
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold,
                        fontFamily = PoppinsFontFamily,
                        color = Color.White,
                        modifier = Modifier.weight(1f),
                        textAlign = TextAlign.Center
                    )
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                        contentDescription = "Arrow",
                        tint = Color.White,
                        modifier = Modifier.size(22.dp)
                    )
                }
            }
        }
    }
}

// ─── Screen 2: Name Screen ───────────────────────────────────────────────────

/**
 * Screen 2: "What should Guru call you?" (Name Screen)
 * Strictly follows Scaffold(topBar, bottomBar, Content Column with pinned button) layout
 */
@Composable
fun NameScreen(
    name: String,
    onNameChange: (String) -> Unit,
    onContinue: () -> Unit,
    onBack: (() -> Unit)? = null
) {
    Scaffold(
        containerColor = CreamBackground,
        topBar = { OnboardingTopBar(onBackClick = onBack) },
        bottomBar = {
            PinnedContinueButton(
                text = "Continue",
                onClick = onContinue,
                enabled = name.isNotBlank()
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(horizontal = 24.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // 1. Progress Indicator
            ProgressDots(step = 1)

            Spacer(modifier = Modifier.height(32.dp))

            // 2. Mascot Section
            GuruIllustration()

            Spacer(modifier = Modifier.height(40.dp))

            // 3. Title Section (Heading & Subtitle)
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(
                    text = "What should Guru\ncall you?",
                    fontFamily = PoppinsFontFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 28.sp,
                    color = TextMain,
                    textAlign = TextAlign.Center,
                    lineHeight = 36.sp
                )
                Spacer(modifier = Modifier.height(12.dp))
                Text(
                    text = "We'll personalize your experience.",
                    fontFamily = InterFontFamily,
                    fontSize = 15.sp,
                    color = TextMuted,
                    textAlign = TextAlign.Center
                )
            }

            Spacer(modifier = Modifier.height(36.dp))

            // 4. Name Input Field (Outlined Card, 68dp Height, 22dp Radius, 1dp Border)
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(68.dp),
                shape = RoundedCornerShape(22.dp),
                color = Color.White,
                border = androidx.compose.foundation.BorderStroke(1.dp, BorderColor)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(horizontal = 20.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Outlined.Person,
                        contentDescription = "Person",
                        tint = DarkGreenText,
                        modifier = Modifier.size(24.dp)
                    )
                    Spacer(modifier = Modifier.width(16.dp))
                    BasicTextField(
                        value = name,
                        onValueChange = onNameChange,
                        singleLine = true,
                        textStyle = androidx.compose.ui.text.TextStyle(
                            fontFamily = InterFontFamily,
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 17.sp,
                            color = TextMain
                        ),
                        cursorBrush = SolidColor(DarkGreenText),
                        modifier = Modifier.fillMaxWidth(),
                        decorationBox = { innerTextField ->
                            Box(contentAlignment = Alignment.CenterStart) {
                                if (name.isEmpty()) {
                                    Text(
                                        text = "Enter your name",
                                        fontFamily = InterFontFamily,
                                        fontSize = 17.sp,
                                        color = TextMuted
                                    )
                                }
                                innerTextField()
                            }
                        }
                    )
                }
            }

            Spacer(modifier = Modifier.weight(1f))
        }
    }
}

// ─── Screen 3: Budget Screen ─────────────────────────────────────────────────

/**
 * Screen 3: "What's your monthly budget?" (Budget Screen)
 * Strictly follows Scaffold(topBar, bottomBar, Content Column with pinned button) layout
 */
@Composable
fun BudgetScreen(
    budget: String,
    onBudgetChange: (String) -> Unit,
    onGetStarted: () -> Unit,
    onBack: (() -> Unit)? = null
) {
    Scaffold(
        containerColor = CreamBackground,
        topBar = { OnboardingTopBar(onBackClick = onBack) },
        bottomBar = {
            PinnedContinueButton(
                text = "Get Started",
                onClick = onGetStarted
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(horizontal = 24.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // 1. Progress Indicator
            ProgressDots(step = 2)

            Spacer(modifier = Modifier.height(32.dp))

            // 2. Mascot Section
            GuruIllustration()

            Spacer(modifier = Modifier.height(40.dp))

            // 3. Title Section (Heading & Subtitle)
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(
                    text = "What's your\nmonthly budget?",
                    fontFamily = PoppinsFontFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 28.sp,
                    color = TextMain,
                    textAlign = TextAlign.Center,
                    lineHeight = 36.sp
                )
                Spacer(modifier = Modifier.height(12.dp))
                Text(
                    text = "This helps Guru track your spending\nand keep you on target.",
                    fontFamily = InterFontFamily,
                    fontSize = 15.sp,
                    color = TextMuted,
                    textAlign = TextAlign.Center,
                    lineHeight = 22.sp
                )
            }

            Spacer(modifier = Modifier.height(36.dp))

            // 4. Budget Input Card (Outlined Card with ₹ + Vertical Divider + Centered Number Field)
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(84.dp),
                shape = RoundedCornerShape(22.dp),
                color = Color.White,
                border = androidx.compose.foundation.BorderStroke(1.dp, BorderColor)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(horizontal = 24.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    // Currency Symbol ₹
                    Text(
                        text = "₹",
                        fontFamily = PoppinsFontFamily,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 32.sp,
                        color = DarkGreenText
                    )

                    Spacer(modifier = Modifier.width(18.dp))

                    // Vertical Divider
                    Box(
                        modifier = Modifier
                            .width(1.dp)
                            .height(40.dp)
                            .background(BorderColor)
                    )

                    Spacer(modifier = Modifier.width(18.dp))

                    // Centered Number TextField
                    BasicTextField(
                        value = budget,
                        onValueChange = { newValue ->
                            if (newValue.isEmpty() || newValue.all { it.isDigit() }) {
                                onBudgetChange(newValue)
                            }
                        },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true,
                        textStyle = androidx.compose.ui.text.TextStyle(
                            fontFamily = PoppinsFontFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 42.sp,
                            color = DarkGreenText,
                            textAlign = TextAlign.Center
                        ),
                        cursorBrush = SolidColor(DarkGreenText),
                        modifier = Modifier.fillMaxWidth(),
                        decorationBox = { innerTextField ->
                            Box(
                                modifier = Modifier.fillMaxWidth(),
                                contentAlignment = Alignment.Center
                            ) {
                                if (budget.isEmpty()) {
                                    Text(
                                        text = "0",
                                        fontFamily = PoppinsFontFamily,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 42.sp,
                                        color = DarkGreenText,
                                        textAlign = TextAlign.Center
                                    )
                                }
                                innerTextField()
                            }
                        }
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // 5. Helper Text
            Text(
                text = "You can change this anytime in Settings.",
                fontFamily = InterFontFamily,
                fontSize = 13.sp,
                color = TextMuted,
                textAlign = TextAlign.Center
            )

            Spacer(modifier = Modifier.weight(1f))
        }
    }
}
