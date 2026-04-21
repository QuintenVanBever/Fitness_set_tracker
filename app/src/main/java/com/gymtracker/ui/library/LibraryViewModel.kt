package com.gymtracker.ui.library

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.gymtracker.data.entity.ExerciseEntity
import com.gymtracker.data.repo.ExerciseRepository
import com.gymtracker.domain.Location
import com.gymtracker.domain.Muscle
import com.gymtracker.util.ServiceLocator
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class LibraryUiState(
    val locationFilter: Location? = null,
    val muscleFilter: Muscle? = null,
    val showArchived: Boolean = false,
    val exercises: List<ExerciseEntity> = emptyList()
)

class LibraryViewModel(
    private val repo: ExerciseRepository
) : ViewModel() {

    private val locationFilter = MutableStateFlow<Location?>(null)
    private val muscleFilter = MutableStateFlow<Muscle?>(null)
    private val showArchived = MutableStateFlow(false)

    val state: StateFlow<LibraryUiState> = combine(
        repo.observeAll(), locationFilter, muscleFilter, showArchived
    ) { all, loc, mus, archived ->
        val filtered = all.filter { ex ->
            (archived || !ex.archived) &&
            (loc == null || ex.location == loc || ex.location == Location.BOTH) &&
            (mus == null || ex.muscles.contains(mus))
        }
        LibraryUiState(loc, mus, archived, filtered)
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), LibraryUiState())

    fun setLocation(loc: Location?) { locationFilter.value = loc }
    fun setMuscle(m: Muscle?) { muscleFilter.value = m }
    fun toggleArchived() { showArchived.value = !showArchived.value }

    fun setArchived(id: String, archived: Boolean) = viewModelScope.launch {
        repo.setArchived(id, archived)
    }

    companion object {
        val Factory: ViewModelProvider.Factory = object : ViewModelProvider.Factory {
            @Suppress("UNCHECKED_CAST")
            override fun <T : ViewModel> create(modelClass: Class<T>): T =
                LibraryViewModel(ServiceLocator.exerciseRepo) as T
        }
    }
}
