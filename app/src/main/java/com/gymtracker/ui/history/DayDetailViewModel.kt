package com.gymtracker.ui.history

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.gymtracker.data.entity.SetLogEntity
import com.gymtracker.data.repo.SetLogRepository
import com.gymtracker.domain.RepBucket
import com.gymtracker.util.ServiceLocator
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.time.LocalDate

data class DayDetailUiState(
    val date: LocalDate = LocalDate.now(),
    val logs: List<SetLogEntity> = emptyList()
)

@OptIn(kotlinx.coroutines.ExperimentalCoroutinesApi::class)
class DayDetailViewModel(
    private val setLogRepo: SetLogRepository
) : ViewModel() {

    private val date = MutableStateFlow(LocalDate.now())

    val state: StateFlow<DayDetailUiState> =
        combine(date, date.flatMapLatest { setLogRepo.observeDay(it) }) { d, logs ->
            DayDetailUiState(d, logs)
        }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), DayDetailUiState())

    fun setDate(d: LocalDate) { date.value = d }

    fun delete(log: SetLogEntity) = viewModelScope.launch {
        setLogRepo.delete(log)
    }

    fun updateBucket(log: SetLogEntity, newBucket: RepBucket) = viewModelScope.launch {
        setLogRepo.update(log.copy(repBucket = newBucket))
    }

    companion object {
        val Factory: ViewModelProvider.Factory = object : ViewModelProvider.Factory {
            @Suppress("UNCHECKED_CAST")
            override fun <T : ViewModel> create(modelClass: Class<T>): T =
                DayDetailViewModel(ServiceLocator.setLogRepo) as T
        }
    }
}
