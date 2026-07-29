package com.walleto.app.ui.screens

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.walleto.app.data.local.WalletoConstants
import com.walleto.app.data.local.entity.TransactionEntity
import com.walleto.app.data.repository.WalletoRepository
import kotlinx.coroutines.flow.*
import java.text.SimpleDateFormat
import java.util.*

enum class TimePeriod {
    WEEK,
    MONTH,
    YEAR
}

data class CategorySummary(
    val category: String,
    val totalAmount: Double,
    val percentageStr: String,
    val iconEmoji: String
)

data class ChartPointData(
    val label: String,
    val value: Double,
    val displayLabel: String
)

data class StatMetricData(
    val label: String,
    val mainValue: String,
    val secondaryValue: String
)

data class RecurringBill(
    val name: String,
    val amount: Double,
    val nextDueDate: String,
    val frequency: String,
    val iconEmoji: String
)

data class StatisticsUiState(
    val selectedPeriod: TimePeriod = TimePeriod.WEEK,
    val selectedYear: Int = Calendar.getInstance().get(Calendar.YEAR),
    val availableYears: List<Int> = listOf(Calendar.getInstance().get(Calendar.YEAR)),
    val categorySummaries: List<CategorySummary> = emptyList(),
    val chartPoints: List<ChartPointData> = emptyList(),
    val highestMetric: StatMetricData = StatMetricData("Highest Day", "N/A", "₹0"),
    val lowestMetric: StatMetricData = StatMetricData("Lowest Day", "N/A", "₹0"),
    val averageMetric: StatMetricData = StatMetricData("Daily Avg.", "₹0", "Per Day"),
    val recurringBills: List<RecurringBill> = emptyList(),
    val totalSpent: Double = 0.0,
    val periodTitleLabel: String = "Total Spent in 2025",
    val allTransactions: List<TransactionEntity> = emptyList()
)

data class PeriodState(val period: TimePeriod, val year: Int, val month: Int, val week: Int)

class StatisticsViewModel(
    private val repository: WalletoRepository
) : ViewModel() {

    private val _selectedPeriod = MutableStateFlow(TimePeriod.WEEK)
    val selectedPeriod: StateFlow<TimePeriod> = _selectedPeriod.asStateFlow()

    private val _selectedYear = MutableStateFlow(Calendar.getInstance().get(Calendar.YEAR))
    val selectedYear: StateFlow<Int> = _selectedYear.asStateFlow()

    private val _selectedMonth = MutableStateFlow(Calendar.getInstance().get(Calendar.MONTH))
    private val _selectedWeekOfYear = MutableStateFlow(Calendar.getInstance().get(Calendar.WEEK_OF_YEAR))

    val uiState: StateFlow<StatisticsUiState> = combine(
        repository.getAllTransactions(),
        combine(_selectedPeriod, _selectedYear, _selectedMonth, _selectedWeekOfYear) { p, y, m, w ->
            PeriodState(p, y, m, w)
        }
    ) { transactions, ps ->
        computeState(transactions, ps.period, ps.year, ps.month, ps.week)
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = StatisticsUiState()
    )

    fun selectPeriod(period: TimePeriod) {
        _selectedPeriod.value = period
    }

    fun selectYear(year: Int) {
        _selectedYear.value = year
    }

    fun previousPeriod() {
        when (_selectedPeriod.value) {
            TimePeriod.WEEK -> {
                val cal = Calendar.getInstance().apply {
                    set(Calendar.YEAR, _selectedYear.value)
                    set(Calendar.WEEK_OF_YEAR, _selectedWeekOfYear.value)
                    add(Calendar.WEEK_OF_YEAR, -1)
                }
                _selectedYear.value = cal.get(Calendar.YEAR)
                _selectedWeekOfYear.value = cal.get(Calendar.WEEK_OF_YEAR)
            }
            TimePeriod.MONTH -> {
                var m = _selectedMonth.value - 1
                if (m < 0) {
                    m = 11
                    _selectedYear.value -= 1
                }
                _selectedMonth.value = m
            }
            TimePeriod.YEAR -> {}
        }
    }

    fun nextPeriod() {
        when (_selectedPeriod.value) {
            TimePeriod.WEEK -> {
                val cal = Calendar.getInstance().apply {
                    set(Calendar.YEAR, _selectedYear.value)
                    set(Calendar.WEEK_OF_YEAR, _selectedWeekOfYear.value)
                    add(Calendar.WEEK_OF_YEAR, 1)
                }
                _selectedYear.value = cal.get(Calendar.YEAR)
                _selectedWeekOfYear.value = cal.get(Calendar.WEEK_OF_YEAR)
            }
            TimePeriod.MONTH -> {
                var m = _selectedMonth.value + 1
                if (m > 11) {
                    m = 0
                    _selectedYear.value += 1
                }
                _selectedMonth.value = m
            }
            TimePeriod.YEAR -> {}
        }
    }

    private fun computeState(allTx: List<TransactionEntity>, period: TimePeriod, year: Int, month: Int, week: Int): StatisticsUiState {
        val spentTx = allTx.filter { it.type == "SPENT" }

        // Find available years from transactions (fallback to reasonable range)
        val currentYear = Calendar.getInstance().get(Calendar.YEAR)
        val startYear = currentYear - 5
        val availableYears = (currentYear downTo startYear).toList()

        val (filteredTx, periodTitleLabel) = when (period) {
            TimePeriod.WEEK -> {
                // Current week starting Sunday, scoped to selectedYear and selectedWeekOfYear
                val cal = Calendar.getInstance().apply {
                    set(Calendar.YEAR, year)
                    set(Calendar.WEEK_OF_YEAR, week)
                    set(Calendar.DAY_OF_WEEK, Calendar.SUNDAY)
                    set(Calendar.HOUR_OF_DAY, 0)
                    set(Calendar.MINUTE, 0)
                    set(Calendar.SECOND, 0)
                    set(Calendar.MILLISECOND, 0)
                }
                val startMillis = cal.timeInMillis
                val endCal = Calendar.getInstance().apply {
                    timeInMillis = startMillis
                    add(Calendar.DAY_OF_WEEK, 6)
                    set(Calendar.HOUR_OF_DAY, 23)
                    set(Calendar.MINUTE, 59)
                    set(Calendar.SECOND, 59)
                    set(Calendar.MILLISECOND, 999)
                }
                val endMillis = endCal.timeInMillis
                val sdf = SimpleDateFormat("MMM d", Locale.getDefault())
                Pair(
                    spentTx.filter { it.dateMillis in startMillis..endMillis },
                    "Total Spent (${sdf.format(Date(startMillis))} - ${sdf.format(Date(endMillis))})"
                )
            }
            TimePeriod.MONTH -> {
                // Selected Month and Year
                val cal = Calendar.getInstance().apply {
                    set(Calendar.YEAR, year)
                    set(Calendar.MONTH, month)
                }
                val sdfMonth = SimpleDateFormat("MMMM yyyy", Locale.getDefault())
                val filtered = spentTx.filter { tx ->
                    val c = Calendar.getInstance().apply { timeInMillis = tx.dateMillis }
                    c.get(Calendar.MONTH) == month && c.get(Calendar.YEAR) == year
                }
                Pair(filtered, "Total Spent in ${sdfMonth.format(cal.time)}")
            }
            TimePeriod.YEAR -> {
                // Multi-year range
                val startYr = (currentYear - 11).coerceAtLeast(2000)
                val filtered = spentTx.filter { tx ->
                    val c = Calendar.getInstance().apply { timeInMillis = tx.dateMillis }
                    c.get(Calendar.YEAR) in startYr..currentYear
                }
                Pair(filtered, "Total Spent ($startYr-$currentYear)")
            }
        }

        val totalSpent = filteredTx.sumOf { it.amount }

        // Category Breakdown Calculation with precise % of total spend
        val periodCategoryMap = filteredTx.groupBy { it.category }
            .mapValues { (_, txs) -> txs.sumOf { it.amount } }

        val allKnownCategories = (WalletoConstants.CATEGORIES + periodCategoryMap.keys + spentTx.map { it.category }).distinct()

        val categorySummaries = allKnownCategories.map { cat ->
            val amount = periodCategoryMap[cat] ?: 0.0
            val pctInt = if (totalSpent > 0) ((amount / totalSpent) * 100).toInt() else 0
            CategorySummary(
                category = cat,
                totalAmount = amount,
                percentageStr = "$pctInt%",
                iconEmoji = getEmojiForCategory(cat)
            )
        }.sortedWith(
            compareByDescending<CategorySummary> { it.totalAmount > 0 }
                .thenByDescending { it.totalAmount }
                .thenBy { it.category }
        )

        // Chart Data Calculation
        val chartPoints = computeChartPoints(spentTx, period, year, week)

        // Stat Cards (Highest, Lowest, Average) Calculation
        val (highest, lowest, average) = computeStatMetrics(spentTx, period, year, week)

        // Recurring bills calculation
        val recurringBills = computeRecurringBills(spentTx)

        return StatisticsUiState(
            selectedPeriod = period,
            selectedYear = year,
            availableYears = availableYears,
            categorySummaries = categorySummaries,
            chartPoints = chartPoints,
            highestMetric = highest,
            lowestMetric = lowest,
            averageMetric = average,
            recurringBills = recurringBills,
            totalSpent = totalSpent,
            periodTitleLabel = periodTitleLabel,
            allTransactions = allTx
        )
    }

    private fun computeChartPoints(
        spentTx: List<TransactionEntity>,
        period: TimePeriod,
        selectedYear: Int,
        selectedWeek: Int
    ): List<ChartPointData> {
        val dayFormat = SimpleDateFormat("EEE", Locale.getDefault())
        val monthFormat = SimpleDateFormat("MMM", Locale.getDefault())

        return when (period) {
            TimePeriod.WEEK -> {
                // Current week from Sunday (1) to Saturday (7)
                (Calendar.SUNDAY..Calendar.SATURDAY).map { dayOfWeek ->
                    val cal = Calendar.getInstance().apply {
                        set(Calendar.YEAR, selectedYear)
                        set(Calendar.WEEK_OF_YEAR, selectedWeek)
                        set(Calendar.DAY_OF_WEEK, dayOfWeek)
                    }
                    val startOfDay = Calendar.getInstance().apply {
                        timeInMillis = cal.timeInMillis
                        set(Calendar.HOUR_OF_DAY, 0); set(Calendar.MINUTE, 0); set(Calendar.SECOND, 0); set(Calendar.MILLISECOND, 0)
                    }.timeInMillis
                    val endOfDay = Calendar.getInstance().apply {
                        timeInMillis = cal.timeInMillis
                        set(Calendar.HOUR_OF_DAY, 23); set(Calendar.MINUTE, 59); set(Calendar.SECOND, 59); set(Calendar.MILLISECOND, 999)
                    }.timeInMillis

                    val daySpent = spentTx.filter { it.dateMillis in startOfDay..endOfDay }.sumOf { it.amount }
                    ChartPointData(
                        label = dayFormat.format(cal.time),
                        value = daySpent,
                        displayLabel = formatAmountLabel(daySpent)
                    )
                }
            }
            TimePeriod.MONTH -> {
                // Jan through Dec of selectedYear
                (0..11).map { monthIdx ->
                    val cal = Calendar.getInstance().apply {
                        set(Calendar.YEAR, selectedYear)
                        set(Calendar.MONTH, monthIdx)
                        set(Calendar.DAY_OF_MONTH, 1)
                    }
                    val monthSpent = spentTx.filter { tx ->
                        val txCal = Calendar.getInstance().apply { timeInMillis = tx.dateMillis }
                        txCal.get(Calendar.MONTH) == monthIdx && txCal.get(Calendar.YEAR) == selectedYear
                    }.sumOf { it.amount }

                    ChartPointData(
                        label = monthFormat.format(cal.time),
                        value = monthSpent,
                        displayLabel = formatAmountLabel(monthSpent)
                    )
                }
            }
            TimePeriod.YEAR -> {
                // Multi-year breakdown: last 12 years (e.g. 2014..2025)
                val currentYr = Calendar.getInstance().get(Calendar.YEAR)
                val startYr = (currentYr - 11).coerceAtLeast(2000)
                (startYr..currentYr).map { yr ->
                    val yearSpent = spentTx.filter { tx ->
                        val txCal = Calendar.getInstance().apply { timeInMillis = tx.dateMillis }
                        txCal.get(Calendar.YEAR) == yr
                    }.sumOf { it.amount }

                    ChartPointData(
                        label = "$yr",
                        value = yearSpent,
                        displayLabel = formatAmountLabel(yearSpent)
                    )
                }
            }
        }
    }

    private fun computeStatMetrics(
        spentTx: List<TransactionEntity>,
        period: TimePeriod,
        selectedYear: Int,
        selectedWeek: Int
    ): Triple<StatMetricData, StatMetricData, StatMetricData> {
        val currencyFormat = java.text.NumberFormat.getCurrencyInstance(Locale("en", "IN"))
        currencyFormat.maximumFractionDigits = 0

        return when (period) {
            TimePeriod.WEEK -> {
                val dayFormat = SimpleDateFormat("EEE", Locale.getDefault())
                val dailySpends = (Calendar.SUNDAY..Calendar.SATURDAY).map { dayOfWeek ->
                    val cal = Calendar.getInstance().apply {
                        set(Calendar.YEAR, selectedYear)
                        set(Calendar.WEEK_OF_YEAR, selectedWeek)
                        set(Calendar.DAY_OF_WEEK, dayOfWeek)
                    }
                    val startOfDay = Calendar.getInstance().apply {
                        timeInMillis = cal.timeInMillis
                        set(Calendar.HOUR_OF_DAY, 0); set(Calendar.MINUTE, 0); set(Calendar.SECOND, 0)
                    }.timeInMillis
                    val endOfDay = Calendar.getInstance().apply {
                        timeInMillis = cal.timeInMillis
                        set(Calendar.HOUR_OF_DAY, 23); set(Calendar.MINUTE, 59); set(Calendar.SECOND, 59)
                    }.timeInMillis

                    val amt = spentTx.filter { it.dateMillis in startOfDay..endOfDay }.sumOf { it.amount }
                    Triple(dayFormat.format(cal.time), amt, cal.time)
                }
                val highest = dailySpends.maxByOrNull { it.second } ?: Triple("N/A", 0.0, Date())
                val lowest = dailySpends.minByOrNull { it.second } ?: Triple("N/A", 0.0, Date())
                val avg = dailySpends.map { it.second }.average().takeIf { !it.isNaN() } ?: 0.0

                Triple(
                    StatMetricData("Highest Day", highest.first, currencyFormat.format(highest.second)),
                    StatMetricData("Lowest Day", lowest.first, currencyFormat.format(lowest.second)),
                    StatMetricData("Daily Avg.", currencyFormat.format(avg), "Per Day")
                )
            }
            TimePeriod.MONTH -> {
                val monthFormat = SimpleDateFormat("MMM", Locale.getDefault())
                val monthlySpends = (0..11).map { m ->
                    val amt = spentTx.filter { tx ->
                        val c = Calendar.getInstance().apply { timeInMillis = tx.dateMillis }
                        c.get(Calendar.MONTH) == m && c.get(Calendar.YEAR) == selectedYear
                    }.sumOf { it.amount }
                    val cal = Calendar.getInstance().apply { set(Calendar.MONTH, m) }
                    Pair(monthFormat.format(cal.time), amt)
                }
                val highest = monthlySpends.maxByOrNull { it.second } ?: Pair("N/A", 0.0)
                val lowest = monthlySpends.minByOrNull { it.second } ?: Pair("N/A", 0.0)
                val avg = monthlySpends.map { it.second }.average().takeIf { !it.isNaN() } ?: 0.0

                Triple(
                    StatMetricData("Highest Month", highest.first, currencyFormat.format(highest.second)),
                    StatMetricData("Lowest Month", lowest.first, currencyFormat.format(lowest.second)),
                    StatMetricData("Monthly Avg.", currencyFormat.format(avg), "Per Month")
                )
            }
            TimePeriod.YEAR -> {
                val yearSpends = spentTx.groupBy {
                    Calendar.getInstance().apply { timeInMillis = it.dateMillis }.get(Calendar.YEAR)
                }.mapValues { (_, txs) -> txs.sumOf { it.amount } }

                val defaultYears = if (yearSpends.isEmpty()) mapOf(selectedYear to 0.0) else yearSpends
                val highestKey = defaultYears.maxByOrNull { it.value }?.key ?: selectedYear
                val highestVal = defaultYears.maxByOrNull { it.value }?.value ?: 0.0

                val lowestKey = defaultYears.minByOrNull { it.value }?.key ?: selectedYear
                val lowestVal = defaultYears.minByOrNull { it.value }?.value ?: 0.0

                val avg = defaultYears.values.average().takeIf { !it.isNaN() } ?: 0.0

                Triple(
                    StatMetricData("Highest Year", "$highestKey", currencyFormat.format(highestVal)),
                    StatMetricData("Lowest Year", "$lowestKey", currencyFormat.format(lowestVal)),
                    StatMetricData("Yearly Avg.", currencyFormat.format(avg), "Per Year")
                )
            }
        }
    }

    private fun formatAmountLabel(amount: Double): String {
        return if (amount >= 100000) {
            String.format(Locale.getDefault(), "%.1fL", amount / 100000)
        } else if (amount >= 1000) {
            String.format(Locale.getDefault(), "%.1fK", amount / 1000)
        } else if (amount > 0) {
            "₹${amount.toInt()}"
        } else {
            "₹0"
        }
    }

    private fun computeRecurringBills(allSpentTx: List<TransactionEntity>): List<RecurringBill> {
        val groupedByMerchant = allSpentTx.groupBy { it.merchantName.lowercase().trim() }
        val sdf = SimpleDateFormat("dd MMM", Locale.getDefault())

        return groupedByMerchant.mapNotNull { (merchant, txs) ->
            if (txs.size >= 2) {
                val latestTx = txs.maxByOrNull { it.dateMillis }!!
                val avgAmount = txs.map { it.amount }.average()
                val nextDueCal = Calendar.getInstance().apply {
                    timeInMillis = latestTx.dateMillis
                    add(Calendar.DAY_OF_MONTH, 30)
                }
                RecurringBill(
                    name = latestTx.merchantName,
                    amount = avgAmount,
                    nextDueDate = "Due ${sdf.format(nextDueCal.time)}",
                    frequency = "Monthly",
                    iconEmoji = getEmojiForCategory(latestTx.category)
                )
            } else null
        }
    }

    private fun getEmojiForCategory(category: String): String {
        return when (category.lowercase()) {
            "food & dining", "food" -> "🍔"
            "transportation", "transport" -> "🚕"
            "shopping" -> "🛍️"
            "entertainment" -> "🎬"
            "utilities" -> "⚡"
            "education" -> "📚"
            "health & fitness" -> "💊"
            "gift/udhaar" -> "🎁"
            "groceries" -> "🛒"
            else -> "💳"
        }
    }

    class Factory(private val repository: WalletoRepository) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            return StatisticsViewModel(repository) as T
        }
    }
}

