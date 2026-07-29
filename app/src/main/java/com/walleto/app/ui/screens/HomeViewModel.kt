package com.walleto.app.ui.screens

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.walleto.app.data.repository.WalletoRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.launch
import java.util.Calendar

data class HomeState(
    val userName: String = "",
    val monthlySpent: Double = 0.0,
    val monthlyRemaining: Double = 0.0,
    val monthlyBudget: Double = 0.0,
    val todaySpent: Double = 0.0,
    val mostlyOnCategory: String = "",
    val todayDeltaText: String = "0% vs yesterday",
    val isDeltaNegative: Boolean = false, // false = spent less or equal, true = spent more
    val activeGoals: List<GoalItem> = emptyList(),
    val isLoading: Boolean = true
)

class HomeViewModel(
    private val repository: WalletoRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(HomeState())
    val uiState: StateFlow<HomeState> = _uiState.asStateFlow()

    init {
        loadData()
    }

    private fun loadData() {
        viewModelScope.launch {
            combine(
                repository.getUserProfile(),
                repository.getAllTransactions(),
                repository.getAllGoals()
            ) { profile, txs, goals ->
                val name = profile?.name.orEmpty()
                val budget = profile?.monthlyBudget ?: 0.0

                // Date calculations for current month and today/yesterday
                val cal = Calendar.getInstance()
                val currentYear = cal.get(Calendar.YEAR)
                val currentMonth = cal.get(Calendar.MONTH)

                val startOfDay = cal.apply {
                    set(Calendar.HOUR_OF_DAY, 0)
                    set(Calendar.MINUTE, 0)
                    set(Calendar.SECOND, 0)
                    set(Calendar.MILLISECOND, 0)
                }.timeInMillis

                val startOfYesterday = cal.apply {
                    add(Calendar.DAY_OF_YEAR, -1)
                }.timeInMillis

                // Current month transactions (SPENT)
                val monthSpentTxs = txs.filter { tx ->
                    if (tx.type != "SPENT") return@filter false
                    val txCal = Calendar.getInstance().apply { timeInMillis = tx.dateMillis }
                    txCal.get(Calendar.YEAR) == currentYear && txCal.get(Calendar.MONTH) == currentMonth
                }

                val monthlySpent = monthSpentTxs.sumOf { it.amount }
                val monthlyRemaining = (budget - monthlySpent).coerceAtLeast(0.0)

                // Today spend
                val todaySpent = txs.filter { tx ->
                    tx.type == "SPENT" && tx.dateMillis >= startOfDay
                }.sumOf { it.amount }

                // Yesterday spend
                val yesterdaySpent = txs.filter { tx ->
                    tx.type == "SPENT" && tx.dateMillis in startOfYesterday until startOfDay
                }.sumOf { it.amount }

                // Delta percentage vs yesterday
                val (deltaText, isNegative) = when {
                    yesterdaySpent == 0.0 && todaySpent == 0.0 -> "0% vs yesterday" to false
                    yesterdaySpent == 0.0 -> "+100% vs yesterday" to true
                    else -> {
                        val diffPct = ((todaySpent - yesterdaySpent) / yesterdaySpent) * 100
                        if (diffPct >= 0) {
                            "+${diffPct.toInt()}% vs yesterday" to (diffPct > 0)
                        } else {
                            "${diffPct.toInt()}% vs yesterday" to false
                        }
                    }
                }

                // Mostly on category (for current month)
                val mostlyOn = monthSpentTxs
                    .groupBy { it.category }
                    .maxByOrNull { entry -> entry.value.sumOf { it.amount } }
                    ?.key.orEmpty()

                // Goal items
                val goalItems = goals.map {
                    GoalItem(
                        id = it.id,
                        title = it.title,
                        saved = it.currentAmount,
                        target = it.targetAmount,
                        emoji = it.emoji
                    )
                }

                HomeState(
                    userName = name,
                    monthlySpent = monthlySpent,
                    monthlyRemaining = monthlyRemaining,
                    monthlyBudget = budget,
                    todaySpent = todaySpent,
                    mostlyOnCategory = mostlyOn,
                    todayDeltaText = deltaText,
                    isDeltaNegative = isNegative,
                    activeGoals = goalItems,
                    isLoading = false
                )
            }.collect { newState ->
                _uiState.value = newState
            }
        }
    }

    class Factory(private val repository: WalletoRepository) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            return HomeViewModel(repository) as T
        }
    }
}


