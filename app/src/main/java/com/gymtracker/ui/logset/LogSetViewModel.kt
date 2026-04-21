package com.gymtracker.ui.logset

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.gymtracker.data.entity.ExerciseEntity
import com.gymtracker.data.entity.SetLogEntity
import com.gymtracker.data.repo.ExerciseRepository
import com.gymtracker.data.repo.SetLogRepository
import com.gymtracker.domain.Location
import com.gymtracker.domain.Muscle
import com.gymtracker.domain.RepBucket
import com.gymtracker.util.ServiceLocator
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class LogSetUiState(
    val query: String = "",
    val locationFilter: Location? = null,
    val muscleFilter: Muscle? = null,
    val recents: List<ExerciseEntity> = emptyList(),
    val results: List<ExerciseEntity> = emptyList(),
    val justLogged: SetLogEntity? = null,
    val lastLoggedExercise: ExerciseEntity? = null,
    val lastLoggedBucket: RepBucket? = null
)

class LogSetViewModel(
    private val exerciseRepo: ExerciseRepository,
    private val setLogRepo: SetLogRepository
) : ViewModel() {

    private val query = MutableStateFlow("")
    private val locationFilter = MutableStateFlow<Location?>(null)
    private val muscleFilter = MutableStateFlow<Muscle?>(null)
    private val justLogged = MutableStateFlow<SetLogEntity?>(null)
    private val lastEx = MutableStateFlow<ExerciseEntity?>(null)
    private val lastBucket = MutableStateFlow<RepBucket?>(null)

    @OptIn(ExperimentalCoroutinesApi::class)
    private val recentsFlow: Flow<List<ExerciseEntity>> = setLogRepo.observeRecent(20)
        .flatMapLatest { logs ->
            val distinctIds = logs.map { it.exerciseId }.distinct().take(5)
            flow { emit(exerciseRepo.getByIds(distinctIds)) }
        }

    @OptIn(ExperimentalCoroutinesApi::class)
    private val filteredFlow: Flow<List<ExerciseEntity>> =
        combine(query, locationFilter, muscleFilter) { q, loc, mus -> Triple(q, loc, mus) }
            .flatMapLatest { (q, loc, mus) ->
                exerciseRepo.observeFiltered(loc, mus).let { f ->
                    flow {
                        f.collect { list ->
                            emit(if (q.isBlank()) list else list.filter { it.name.contains(q, ignoreCase = true) })
                        }
                    }
                }
            }

    private data class Filters(val q: String, val loc: Location?, val mus: Muscle?)
    private data class LastInfo(val exercise: ExerciseEntity?, val bucket: RepBucket?)

    val state: StateFlow<LogSetUiState> = run {
        val filters: Flow<Filters> = combine(query, locationFilter, muscleFilter, ::Filters)
        val last: Flow<LastInfo> = combine(lastEx, lastBucket, ::LastInfo)
        combine(filters, recentsFlow, filteredFlow, justLogged, last) { f, recents, results, jl, l ->
            LogSetUiState(
                query = f.q,
                locationFilter = f.loc,
                muscleFilter = f.mus,
                recents = recents,
                results = results,
                justLogged = jl,
                lastLoggedExercise = l.exercise,
                lastLoggedBucket = l.bucket
            )
        }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), LogSetUiState())
    }

    fun setQuery(q: String) { query.value = q }
    fun setLocation(loc: Location?) { locationFilter.value = loc }
    fun setMuscle(m: Muscle?) { muscleFilter.value = m }

    fun logSet(exercise: ExerciseEntity, bucket: RepBucket) {
        viewModelScope.launch {
            val log = setLogRepo.logSet(exercise, bucket)
            justLogged.value = log
            lastEx.value = exercise
            lastBucket.value = bucket
        }
    }

    fun logRepeatLast() {
        val ex = lastEx.value
        val bucket = lastBucket.value
        if (ex != null && bucket != null) logSet(ex, bucket)
    }

    fun clearJustLogged() { justLogged.value = null }

    init {
        viewModelScope.launch {
            val recent = setLogRepo.mostRecent()
            if (recent != null) {
                val ex = exerciseRepo.getById(recent.exerciseId)
                if (ex != null) {
                    lastEx.value = ex
                    lastBucket.value = recent.repBucket
                }
            }
        }
    }

    companion object {
        val Factory: ViewModelProvider.Factory = object : ViewModelProvider.Factory {
            @Suppress("UNCHECKED_CAST")
            override fun <T : ViewModel> create(modelClass: Class<T>): T =
                LogSetViewModel(
                    exerciseRepo = ServiceLocator.exerciseRepo,
                    setLogRepo = ServiceLocator.setLogRepo
                ) as T
        }
    }
}
