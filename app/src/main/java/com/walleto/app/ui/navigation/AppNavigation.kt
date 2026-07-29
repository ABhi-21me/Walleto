package com.walleto.app.ui.navigation

import androidx.compose.animation.*
import androidx.compose.animation.core.tween
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.walleto.app.ui.screens.*
import com.walleto.app.ui.screens.settings.*
import com.walleto.app.ui.screens.onboarding.*

private const val ANIM_DURATION = 350

@Composable
fun AppNavigation(
    modifier: Modifier = Modifier,
    navController: NavHostController = rememberNavController(),
    isPendingCapture: Boolean = false,
    onPendingCaptureHandled: () -> Unit = {}
) {
    androidx.compose.runtime.LaunchedEffect(isPendingCapture) {
        if (isPendingCapture) {
            navController.navigate("pay") {
                popUpTo("splash") { inclusive = true }
            }
            onPendingCaptureHandled()
        }
    }

    NavHost(
        navController = navController,
        startDestination = "splash",
        modifier = modifier,
        enterTransition = { fadeIn(tween(ANIM_DURATION)) + slideInHorizontally(tween(ANIM_DURATION)) { it / 4 } },
        exitTransition = { fadeOut(tween(ANIM_DURATION)) + slideOutHorizontally(tween(ANIM_DURATION)) { -it / 4 } },
        popEnterTransition = { fadeIn(tween(ANIM_DURATION)) + slideInHorizontally(tween(ANIM_DURATION)) { -it / 4 } },
        popExitTransition = { fadeOut(tween(ANIM_DURATION)) + slideOutHorizontally(tween(ANIM_DURATION)) { it / 4 } }
    ) {
        composable("splash") {
            SplashScreen(
                onNavigateToOnboarding = {
                    navController.navigate("onboarding_get_started") {
                        popUpTo("splash") { inclusive = true }
                    }
                },
                onNavigateToHome = {
                    navController.navigate("main") {
                        popUpTo("splash") { inclusive = true }
                    }
                }
            )
        }

        composable("onboarding_get_started") {
            GetStartedScreen(
                onGetStarted = { navController.navigate("onboarding_name") },
                onLoginClick = { navController.navigate("login") }
            )
        }

        composable("login") {
            val context = androidx.compose.ui.platform.LocalContext.current
            val db = remember { com.walleto.app.data.local.AppDatabase.getDatabase(context) }
            val viewModel: OnboardingViewModel = androidx.lifecycle.viewmodel.compose.viewModel(
                factory = OnboardingViewModel.Factory(context.applicationContext as android.app.Application, db.userDao())
            )

            LoginScreen(
                onLogin = { name, email ->
                    viewModel.updateName(name)
                    viewModel.saveUserProfile {
                        navController.navigate("main") {
                            popUpTo("onboarding_get_started") { inclusive = true }
                        }
                    }
                },
                onNavigateToSignup = { navController.navigate("signup") },
                onBack = { navController.popBackStack() }
            )
        }

        composable("signup") {
            val context = androidx.compose.ui.platform.LocalContext.current
            val db = remember { com.walleto.app.data.local.AppDatabase.getDatabase(context) }
            val viewModel: OnboardingViewModel = androidx.lifecycle.viewmodel.compose.viewModel(
                factory = OnboardingViewModel.Factory(context.applicationContext as android.app.Application, db.userDao())
            )

            SignupScreen(
                onSignup = { name, email ->
                    viewModel.updateName(name)
                    viewModel.saveUserProfile {
                        navController.navigate("onboarding_budget") {
                            popUpTo("signup") { inclusive = true }
                        }
                    }
                },
                onNavigateToLogin = { navController.navigate("login") { popUpTo("signup") { inclusive = true } } },
                onBack = { navController.popBackStack() }
            )
        }

        composable("onboarding_name") {
            val context = androidx.compose.ui.platform.LocalContext.current
            val db = remember { com.walleto.app.data.local.AppDatabase.getDatabase(context) }
            val viewModel: OnboardingViewModel = androidx.lifecycle.viewmodel.compose.viewModel(
                factory = OnboardingViewModel.Factory(context.applicationContext as android.app.Application, db.userDao())
            )
            val state by viewModel.uiState.collectAsState()

            NameScreen(
                name = state.name,
                onNameChange = { viewModel.updateName(it) },
                onContinue = { navController.navigate("onboarding_budget") },
                onBack = { navController.popBackStack() }
            )
        }

        composable("onboarding_budget") {
            val context = androidx.compose.ui.platform.LocalContext.current
            val db = remember { com.walleto.app.data.local.AppDatabase.getDatabase(context) }
            val viewModel: OnboardingViewModel = androidx.lifecycle.viewmodel.compose.viewModel(
                factory = OnboardingViewModel.Factory(context.applicationContext as android.app.Application, db.userDao())
            )
            val state by viewModel.uiState.collectAsState()

            BudgetScreen(
                budget = state.monthlyBudget,
                onBudgetChange = { viewModel.updateBudget(it) },
                onGetStarted = {
                    viewModel.saveUserProfile {
                        navController.navigate("main") {
                            popUpTo("onboarding_get_started") { inclusive = true }
                        }
                    }
                },
                onBack = { navController.popBackStack() }
            )
        }

        composable("pay") {
            val context = androidx.compose.ui.platform.LocalContext.current
            val repository = remember {
                val db = com.walleto.app.data.local.AppDatabase.getDatabase(context)
                com.walleto.app.data.repository.WalletoRepository(db.transactionDao(), db.userDao(), db.goalDao())
            }
            val ocrProcessor = remember { com.walleto.app.domain.OcrProcessor(context) }
            val viewModel: AddTransactionViewModel = androidx.lifecycle.viewmodel.compose.viewModel(
                factory = AddTransactionViewModel.Factory(repository, ocrProcessor)
            )
            PayAddFlowScreen(
                initialMode = FlowMode.PAY,
                viewModel = viewModel,
                onNavigateBack = { navController.popBackStack() }
            )
        }

        composable("add") {
            val context = androidx.compose.ui.platform.LocalContext.current
            val repository = remember {
                val db = com.walleto.app.data.local.AppDatabase.getDatabase(context)
                com.walleto.app.data.repository.WalletoRepository(db.transactionDao(), db.userDao(), db.goalDao())
            }
            val ocrProcessor = remember { com.walleto.app.domain.OcrProcessor(context) }
            val viewModel: AddTransactionViewModel = androidx.lifecycle.viewmodel.compose.viewModel(
                factory = AddTransactionViewModel.Factory(repository, ocrProcessor)
            )
            PayAddFlowScreen(
                initialMode = FlowMode.ADD,
                viewModel = viewModel,
                onNavigateBack = { navController.popBackStack() }
            )
        }

        composable("add_goal") {
            val context = androidx.compose.ui.platform.LocalContext.current
            val repository = remember {
                val db = com.walleto.app.data.local.AppDatabase.getDatabase(context)
                com.walleto.app.data.repository.WalletoRepository(db.transactionDao(), db.userDao(), db.goalDao())
            }
            val ocrProcessor = remember { com.walleto.app.domain.OcrProcessor(context) }
            val viewModel: AddTransactionViewModel = androidx.lifecycle.viewmodel.compose.viewModel(
                factory = AddTransactionViewModel.Factory(repository, ocrProcessor)
            )
            PayAddFlowScreen(
                initialMode = FlowMode.ADD_GOAL,
                viewModel = viewModel,
                onNavigateBack = { navController.popBackStack() }
            )
        }

        composable("main") {
            MainWorkspaceContainer(
                onNavigateToPay = { navController.navigate("pay") },
                onNavigateToAdd = { navController.navigate("add") },
                onNavigateToAddGoal = { navController.navigate("add_goal") }
            )
        }
    }
}

