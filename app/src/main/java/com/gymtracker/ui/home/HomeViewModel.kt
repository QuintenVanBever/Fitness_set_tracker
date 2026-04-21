package com.gymtracker.ui.home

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
import kotlinx.coroutines.flow.stateIn
import java.time.LocalDate

data class MuscleProgress(
    val muscle: Muscle,
    val current: Int,
    val target: Int,
    val isFocus: Boolean
) {
    val band: Aggregations.ProgressBand = Aggregations.band(current, target)
    val fraction: Float = if (target <= 0) 1f else (current.toFloat() / target.toFloat()).coerceAtMost(2f)
}

data class HomeUiState(
    val weekKey: String = "",
    val progress: List<MuscleProgress> = emptyList(),
    val totalSetsToday: Int = 0
)

class HomeViewModel(
    private val setLogRepo: SetLogRepository,
    private val targetRepo: MuscleTargetRepository
) : ViewModel() {

    private val weekKeyFlow = MutableStateFlow(WeekKey.current())

    @OptIn(ExperimentalCoroutinesApi::class)
    val state: StateFlow<HomeUiState> = combine(
        weekKeyFlow.flatMapLatest { setLogRepo.observeWeek(it) },
        targetRepo.observeAll(),
        setLogRepo.observeCountForDate(LocalDate.now()),
        weekKeyFlow
    ) { weekLogs, targets, todayCount, weekKey ->
        val sets = Aggregations.setsPerMuscle(weekLogs)
        val targetsByMuscle = targets.associateBy { it.muscleId }
        val rows = Muscle.entries.map { m ->
            val t = targetsByMuscle[m.name]
            val target = if (t?.isFocus == true) t.focusTarget else (t?.defaultTarget ?: 0)
            MuscleProgress(
                muscle = m,
                current = sets[m] ?: 0,
                target = target,
                isFocus = t?.isFocus == true
            )
        }
        HomeUiState(
            weekKey = weekKey,
            progress = rows,
            totalSetsToday = todayCount
        )
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), HomeUiState())

    fun refreshWeek() {
        weekKeyFlow.value = WeekKey.current()
    }

    companion object {
        val Factory: ViewModelProvider.Factory = object : ViewModelProvider.Factory {
            @Suppress("UNCHECKED_CAST")
            override fun <T : ViewModel> create(modelClass: Class<T>): T =
                HomeViewModel(
                    setLogRepo = ServiceLocator.setLogRepo,
                    targetRepo = ServiceLocator.muscleTargetRepo
                ) as T
        }
    }
}
