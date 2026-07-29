package com.walleto.app.ui.screens

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.walleto.app.data.local.entity.TransactionEntity
import com.walleto.app.data.repository.WalletoRepository
import kotlinx.coroutines.flow.*
import java.text.NumberFormat
import java.text.SimpleDateFormat
import java.util.*

data class TransactionGroup(
    val headerTitle: String, // e.g. "Today, Mar 20" or "Yesterday, Dec 28"
    val transactions: List<TransactionEntity>
)

data class HistorySummary(
    val monthLabel: String = "June 2026",
    val spent: Double = 0.0,
    val saved: Double = 0.0
)

data class TransactionHistoryUiState(
    val monthLabel: String = "June 2026",
    val selectedFilterChip: String = "3M", // 3M, 6M, 9M
    val summarySpent: Double = 0.0,
    val summarySaved: Double = 0.0,
    val groupedTransactions: List<TransactionGroup> = emptyList(),
    val totalCount: Int = 0,
    val isLoading: Boolean = false
)

class TransactionHistoryViewModel(
    private val repository: WalletoRepository
) : ViewModel() {

    private val _selectedFilterChip = MutableStateFlow("3M")
    val selectedFilterChip: StateFlow<String> = _selectedFilterChip.asStateFlow()

    val uiState: StateFlow<TransactionHistoryUiState> = combine(
        repository.getAllTransactions(),
        repository.getAllGoals(),
        _selectedFilterChip
    ) { allTx, goals, filterChip ->
        val cal = Calendar.getInstance()
        val monthFormat = SimpleDateFormat("MMMM yyyy", Locale.getDefault())
        val currentMonthLabel = monthFormat.format(cal.time)

        val currentYear = cal.get(Calendar.YEAR)
        val currentMonth = cal.get(Calendar.MONTH)

        // Filter transactions for current month summary
        val monthSpent = allTx.filter { tx ->
            if (tx.type != "SPENT") return@filter false
            val txCal = Calendar.getInstance().apply { timeInMillis = tx.dateMillis }
            txCal.get(Calendar.YEAR) == currentYear && txCal.get(Calendar.MONTH) == currentMonth
        }.sumOf { it.amount }

        val totalSaved = goals.sumOf { it.currentAmount }

        val sorted = allTx.sortedByDescending { it.dateMillis }
        val grouped = groupTransactionsByDate(sorted)

        TransactionHistoryUiState(
            monthLabel = if (currentMonthLabel.isNotBlank()) currentMonthLabel else "June 2026",
            selectedFilterChip = filterChip,
            summarySpent = monthSpent,
            summarySaved = totalSaved,
            groupedTransactions = grouped,
            totalCount = sorted.size,
            isLoading = false
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = TransactionHistoryUiState(isLoading = true)
    )

    fun selectFilterChip(chip: String) {
        _selectedFilterChip.value = chip
    }

    private fun groupTransactionsByDate(transactions: List<TransactionEntity>): List<TransactionGroup> {
        val nowCal = Calendar.getInstance()
        val todayYear = nowCal.get(Calendar.YEAR)
        val todayDayOfYear = nowCal.get(Calendar.DAY_OF_YEAR)

        val yesterdayCal = Calendar.getInstance().apply { add(Calendar.DAY_OF_YEAR, -1) }
        val yesterdayYear = yesterdayCal.get(Calendar.YEAR)
        val yesterdayDayOfYear = yesterdayCal.get(Calendar.DAY_OF_YEAR)

        val dayMonthFormat = SimpleDateFormat("MMM d", Locale.getDefault())
        val fullDateFormat = SimpleDateFormat("EEE, MMM d, yyyy", Locale.getDefault())

        val map = LinkedHashMap<String, MutableList<TransactionEntity>>()

        for (tx in transactions) {
            val txCal = Calendar.getInstance().apply { timeInMillis = tx.dateMillis }
            val txYear = txCal.get(Calendar.YEAR)
            val txDayOfYear = txCal.get(Calendar.DAY_OF_YEAR)

            val header = when {
                txYear == todayYear && txDayOfYear == todayDayOfYear ->
                    "Today, ${dayMonthFormat.format(Date(tx.dateMillis))}"
                txYear == yesterdayYear && txDayOfYear == yesterdayDayOfYear ->
                    "Yesterday, ${dayMonthFormat.format(Date(tx.dateMillis))}"
                else -> fullDateFormat.format(Date(tx.dateMillis))
            }

            map.getOrPut(header) { mutableListOf() }.add(tx)
        }

        return map.map { (header, list) -> TransactionGroup(headerTitle = header, transactions = list) }
    }

    class Factory(private val repository: WalletoRepository) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            return TransactionHistoryViewModel(repository) as T
        }
    }
}
