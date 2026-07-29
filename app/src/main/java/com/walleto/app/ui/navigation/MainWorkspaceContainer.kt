package com.walleto.app.ui.navigation

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import com.walleto.app.ui.components.FloatingBottomNavBar
import com.walleto.app.ui.screens.*
import com.walleto.app.ui.screens.settings.*
import com.walleto.app.ui.theme.AppBackground
import com.walleto.app.ui.theme.SurfaceTintGreen

@Composable
fun MainWorkspaceContainer(
    onNavigateToPay: () -> Unit = {},
    onNavigateToAdd: () -> Unit = {},
    onNavigateToAddGoal: () -> Unit = {}
) {
    var currentDestination by rememberSaveable { mutableStateOf(AppDestination.HOME) }

    // Gradient wash for top-level tab roots
    val hasGradientHeader = currentDestination in listOf(
        AppDestination.HOME, 
        AppDestination.STATISTICS, 
        AppDestination.PROFILE
    )

    Scaffold(
        bottomBar = {
            FloatingBottomNavBar(
                currentDestination = currentDestination,
                onNavigate = { currentDestination = it }
            )
        }
    ) { paddingValues ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .background(
                    if (hasGradientHeader) 
                        Brush.verticalGradient(listOf(SurfaceTintGreen, AppBackground)) 
                    else 
                        Brush.verticalGradient(listOf(AppBackground, AppBackground))
                )
        ) {
            when (currentDestination) {
                AppDestination.HOME -> HomeScreen(
                    onNavigateToPay = onNavigateToPay,
                    onNavigateToAdd = onNavigateToAdd,
                    onNavigateToAddGoal = onNavigateToAddGoal
                )
                AppDestination.TRANSACTIONS -> TransactionsScreen()
                AppDestination.STATISTICS -> StatisticsYearScreen(onAdd = onNavigateToAdd)
                AppDestination.WALLY_AI -> WallyChatScreen()
                AppDestination.PROFILE -> SettingsHubScreen()
            }
        }
    }
}


