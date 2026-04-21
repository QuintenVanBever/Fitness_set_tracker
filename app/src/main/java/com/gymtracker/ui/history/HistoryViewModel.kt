package com.gymtracker.ui.history

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.gymtracker.data.repo.Aggregations
import com.gymtracker.data.repo.MuscleTargetRepository
import com.gymtracker.data.repo.SetLogRepository
import com.gymtracker.domain.Muscle
import com.gymtracker.domain.WeekKey
import com.gymtracker.util.ServiceLocator
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.time.LocalDate
import java.time.YearMonth

data class WeekSummaryRow(
    val muscle: Muscle,
    val current: Int,
    val target: Int,
    val isFocus: Boolean
)

data class TrendPoint(val weekKey: String, val count: Int)

data class HistoryUiState(
    val month: YearMonth = YearMonth.now(),
    val daysWithLogs: Set<LocalDate> = emptySet(),
    val weekKey: String = WeekKey.current(),
    val weekRows: List<WeekSummaryRow> = emptyList(),
    val trendMuscle: Muscle = Muscle.CHEST,
    val trend: List<TrendPoint> = emptyList()
)

class HistoryViewModel(
    private val setLogRepo: SetLogRepository,
    private val targetRepo: MuscleTargetRepository
) : ViewModel() {

    private val month = MutableStateFlow(YearMonth.now())
    private val weekKey = MutableStateFlow(WeekKey.current())
    private val trendMuscle = MutableStateFlow(Muscle.CHEST)

    @OptIn(ExperimentalCoroutinesApi::class)
    private val daysFlow = month.flatMapLatest { ym ->
        val start = ym.atDay(1)
        val end = ym.atEndOfMonth()
        setLogRepo.observeDatesWithLogs(start, end)
    }

    @OptIn(ExperimentalCoroutinesApi::class)
    private val weekFlow = combine(
        weekKey.flatMapLatest { setLogRepo.observeWeek(it) },
        targetRepo.observeAll()
    ) { logs, targets ->
        val byMuscle = Aggregations.setsPerMuscle(logs)
        val byId = targets.associateBy { it.muscleId }
        Muscle.entries.map { m ->
            val t = byId[m.name]
            WeekSummaryRow(
                muscle = m,
                current = byMuscle[m] ?: 0,
                target = if (t?.isFocus == true) t.focusTarget else (t?.defaultTarget ?: 0),
                isFocus = t?.isFocus == true
            )
        }
    }

    @OptIn(ExperimentalCoroutinesApi::class)
    private val trendFlow = trendMuscle.flatMapLatest { m ->
        flow {
            val keys = WeekKey.lastN(12)
            val points = keys.map { wk ->
                val logs = setLogRepo.getWeek(wk)
                val sets = Aggregations.setsPerMuscle(logs)
                TrendPoint(wk, sets[m] ?: 0)
            }
            emit(points)
        }
    }

    private data class CalendarPart(val month: YearMonth, val days: List<LocalDate>)
    private data class WeekPart(val weekKey: String, val rows: List<WeekSummaryRow>)
    private data class TrendPart(val muscle: Muscle, val points: List<TrendPoint>)

    val state: StateFlow<HistoryUiState> = combine(
        combine(month, daysFlow, ::CalendarPart),
        combine(weekKey, weekFlow, ::WeekPart),
        combine(trendMuscle, trendFlow, ::TrendPart)
    ) { cal, wk, tr ->
        HistoryUiState(
            month = cal.month,
            daysWithLogs = cal.days.toSet(),
            weekKey = wk.weekKey,
            weekRows = wk.rows,
            trendMuscle = tr.muscle,
            trend = tr.points
        )
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), HistoryUiState())

    fun nextMonth() { month.value = month.value.plusMonths(1) }
    fun prevMonth() { month.value = month.value.minusMonths(1) }
    fun setWeekKey(wk: String) { weekKey.value = wk }
    fun nextWeek() {
        val monday = WeekKey.mondayOf(weekKey.value).plusWeeks(1)
        weekKey.value = WeekKey.of(monday)
    }
    fun prevWeek() {
        val monday = WeekKey.mondayOf(weekKey.value).minusWeeks(1)
        weekKey.value = WeekKey.of(monday)
    }
    fun setTrendMuscle(m: Muscle) { trendMuscle.value = m }

    /** Refresh trend (re-trigger flow). */
    fun refreshTrend() {
        viewModelScope.launch {
            // re-emit current value to trigger flatMapLatest
            val cur = trendMuscle.value
            trendMuscle.value = cur
        }
    }

    companion object {
        val Factory: ViewModelProvider.Factory = object : ViewModelProvider.Factory {
            @Suppress("UNCHECKED_CAST")
            override fun <T : ViewModel> create(modelClass: Class<T>): T =
                HistoryViewModel(
                    setLogRepo = ServiceLocator.setLogRepo,
                    targetRepo = ServiceLocator.muscleTargetRepo
                ) as T
        }
    }
}
