package com.gymtracker.ui.templates

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.gymtracker.data.entity.ExerciseEntity
import com.gymtracker.data.repo.ExerciseRepository
import com.gymtracker.data.repo.SetLogRepository
import com.gymtracker.data.repo.TemplateRepository
import com.gymtracker.domain.RepBucket
import com.gymtracker.util.ServiceLocator
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

data class TemplateRunnerUiState(
    val templateName: String = "",
    val exercises: List<ExerciseEntity> = emptyList(),
    val currentIndex: Int = 0,
    val setsThisExercise: Int = 0,
    val finished: Boolean = false
) {
    val current: ExerciseEntity? = exercises.getOrNull(currentIndex)
    val isLast: Boolean = exercises.isNotEmpty() && currentIndex >= exercises.lastIndex
}

class TemplateRunnerViewModel(
    private val templateRepo: TemplateRepository,
    private val exerciseRepo: ExerciseRepository,
    private val setLogRepo: SetLogRepository
) : ViewModel() {

    private val _state = MutableStateFlow(TemplateRunnerUiState())
    val state: StateFlow<TemplateRunnerUiState> = _state.asStateFlow()

    fun load(id: String) {
        viewModelScope.launch {
            val t = templateRepo.getById(id) ?: return@launch
            val ex = exerciseRepo.getByIds(t.exerciseIds)
            _state.value = TemplateRunnerUiState(
                templateName = t.name,
                exercises = ex,
                currentIndex = 0,
                setsThisExercise = 0,
                finished = ex.isEmpty()
            )
        }
    }

    fun logSet(bucket: RepBucket) = viewModelScope.launch {
        val ex = _state.value.current ?: return@launch
        setLogRepo.logSet(ex, bucket)
        _state.value = _state.value.copy(setsThisExercise = _state.value.setsThisExercise + 1)
    }

    fun nextExercise() {
        val s = _state.value
        if (s.isLast) {
            _state.value = s.copy(finished = true)
        } else {
            _state.value = s.copy(currentIndex = s.currentIndex + 1, setsThisExercise = 0)
        }
    }

    fun prevExercise() {
        val s = _state.value
        if (s.currentIndex > 0) {
            _state.value = s.copy(currentIndex = s.currentIndex - 1, setsThisExercise = 0)
        }
    }

    fun finish() { _state.value = _state.value.copy(finished = true) }

    companion object {
        val Factory: ViewModelProvider.Factory = object : ViewModelProvider.Factory {
            @Suppress("UNCHECKED_CAST")
            override fun <T : ViewModel> create(modelClass: Class<T>): T =
                TemplateRunnerViewModel(
                    templateRepo = ServiceLocator.templateRepo,
                    exerciseRepo = ServiceLocator.exerciseRepo,
                    setLogRepo = ServiceLocator.setLogRepo
                ) as T
        }
    }
}
