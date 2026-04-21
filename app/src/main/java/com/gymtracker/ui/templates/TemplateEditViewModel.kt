package com.gymtracker.ui.templates

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.gymtracker.data.entity.ExerciseEntity
import com.gymtracker.data.entity.TemplateEntity
import com.gymtracker.data.repo.ExerciseRepository
import com.gymtracker.data.repo.TemplateRepository
import com.gymtracker.util.ServiceLocator
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class TemplateEditUiState(
    val id: String? = null,
    val name: String = "",
    val orderedExercises: List<ExerciseEntity> = emptyList(),
    val saved: Boolean = false,
    val error: String? = null
) {
    val isValid: Boolean = name.isNotBlank() && orderedExercises.isNotEmpty()
}

class TemplateEditViewModel(
    private val templateRepo: TemplateRepository,
    private val exerciseRepo: ExerciseRepository
) : ViewModel() {

    private val _state = MutableStateFlow(TemplateEditUiState())
    val state: StateFlow<TemplateEditUiState> = _state.asStateFlow()

    val allExercises: StateFlow<List<ExerciseEntity>> =
        exerciseRepo.observeActive()
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    fun load(id: String?) {
        if (id == null) return
        viewModelScope.launch {
            val t = templateRepo.getById(id) ?: return@launch
            val ex = exerciseRepo.getByIds(t.exerciseIds)
            _state.value = TemplateEditUiState(
                id = t.id,
                name = t.name,
                orderedExercises = ex
            )
        }
    }

    fun setName(n: String) { _state.value = _state.value.copy(name = n) }

    fun addExercise(ex: ExerciseEntity) {
        val cur = _state.value.orderedExercises
        if (ex in cur) return
        _state.value = _state.value.copy(orderedExercises = cur + ex)
    }

    fun removeAt(index: Int) {
        val cur = _state.value.orderedExercises.toMutableList()
        if (index in cur.indices) {
            cur.removeAt(index)
            _state.value = _state.value.copy(orderedExercises = cur)
        }
    }

    fun moveUp(index: Int) {
        val cur = _state.value.orderedExercises.toMutableList()
        if (index in 1 until cur.size) {
            val tmp = cur[index]; cur[index] = cur[index - 1]; cur[index - 1] = tmp
            _state.value = _state.value.copy(orderedExercises = cur)
        }
    }

    fun moveDown(index: Int) {
        val cur = _state.value.orderedExercises.toMutableList()
        if (index in 0 until cur.size - 1) {
            val tmp = cur[index]; cur[index] = cur[index + 1]; cur[index + 1] = tmp
            _state.value = _state.value.copy(orderedExercises = cur)
        }
    }

    fun save() {
        val s = _state.value
        if (!s.isValid) {
            _state.value = s.copy(error = "Name + at least one exercise required")
            return
        }
        viewModelScope.launch {
            if (s.id == null) {
                templateRepo.create(s.name, s.orderedExercises.map { it.id })
            } else {
                templateRepo.upsert(
                    TemplateEntity(
                        id = s.id,
                        name = s.name.trim(),
                        exerciseIds = s.orderedExercises.map { it.id }
                    )
                )
            }
            _state.value = _state.value.copy(saved = true)
        }
    }

    companion object {
        val Factory: ViewModelProvider.Factory = object : ViewModelProvider.Factory {
            @Suppress("UNCHECKED_CAST")
            override fun <T : ViewModel> create(modelClass: Class<T>): T =
                TemplateEditViewModel(
                    templateRepo = ServiceLocator.templateRepo,
                    exerciseRepo = ServiceLocator.exerciseRepo
                ) as T
        }
    }
}
