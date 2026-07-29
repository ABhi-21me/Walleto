package com.walleto.app.ui.screens.onboarding

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.walleto.app.data.local.AppDatabase
import com.walleto.app.ui.theme.AppBackground
import com.walleto.app.ui.theme.PoppinsFontFamily
import com.walleto.app.ui.theme.PrimaryForestGreen
import com.walleto.app.ui.theme.SurfaceTintGreen
import kotlinx.coroutines.flow.firstOrNull
import kotlinx.coroutines.launch

@Composable
fun SplashScreen(
    onNavigateToOnboarding: () -> Unit,
    onNavigateToHome: () -> Unit
) {
    val context = LocalContext.current

    LaunchedEffect(Unit) {
        val prefs = com.walleto.app.data.local.PreferenceManager(context)
        val db = AppDatabase.getDatabase(context)
        val userProfile = db.userDao().getUserProfile().firstOrNull()
        val loggedInUserId = prefs.getLoggedInUserId()

        // Returning users with valid session and completed onboarding skip straight to Home
        if (prefs.isOnboardingCompleted() || loggedInUserId != null || (userProfile != null && userProfile.name.isNotBlank())) {
            onNavigateToHome()
        } else {
            onNavigateToOnboarding()
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(AppBackground),
        contentAlignment = Alignment.Center
    ) {
        Box(
            modifier = Modifier
                .size(100.dp)
                .clip(CircleShape)
                .background(SurfaceTintGreen),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = "W",
                fontFamily = PoppinsFontFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 48.sp,
                color = PrimaryForestGreen
            )
        }
    }
}
