package com.saloon.app.ui.screens.dashboard

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.saloon.app.data.db.entities.DailyStats
import com.saloon.app.data.repository.TransactionRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale
import javax.inject.Inject

data class DashboardUiState(
    val todayCount: Int = 0,
    val todayEarnings: Long = 0L,
    val thisMonthCount: Int = 0,
    val thisMonthEarnings: Long = 0L,
    val chartData: List<DailyStats> = emptyList(),
    val chartRangeDays: Int = 7
)

@OptIn(ExperimentalCoroutinesApi::class)
@HiltViewModel
class DashboardViewModel @Inject constructor(
    private val transactionRepository: TransactionRepository
) : ViewModel() {

    private val _chartRange = MutableStateFlow(7)

    val uiState: StateFlow<DashboardUiState> = combine(
        transactionRepository.getTodayCount(),
        transactionRepository.getTodayEarnings(),
        transactionRepository.getThisMonthCount(),
        transactionRepository.getThisMonthEarnings(),
        _chartRange.flatMapLatest { days ->
            transactionRepository.getDailyStats(days)
        }
    ) { todayCount, todayEarnings, monthCount, monthEarnings, chartData ->
        val range = _chartRange.value
        DashboardUiState(
            todayCount = todayCount,
            todayEarnings = todayEarnings,
            thisMonthCount = monthCount,
            thisMonthEarnings = monthEarnings,
            chartData = padChartData(chartData, range),
            chartRangeDays = range
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = DashboardUiState()
    )

    fun setChartRange(days: Int) {
        _chartRange.value = days
    }

    private fun padChartData(data: List<DailyStats>, days: Int): List<DailyStats> {
        val format = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
        val cal = Calendar.getInstance()
        cal.add(Calendar.DAY_OF_YEAR, -(days - 1))
        
        val padded = mutableListOf<DailyStats>()
        val dataMap = data.associateBy { it.dateLabel }
        
        for (i in 0 until days) {
            val dateStr = format.format(cal.time)
            val stat = dataMap[dateStr] ?: DailyStats(dateStr, 0, 0L)
            padded.add(stat)
            cal.add(Calendar.DAY_OF_YEAR, 1)
        }
        return padded
    }
}
