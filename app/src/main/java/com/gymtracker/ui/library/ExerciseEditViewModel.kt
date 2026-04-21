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
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

data class ExerciseEditUiState(
    val id: String? = null,
    val name: String = "",
    val location: Location = Location.HOME,
    val muscles: Set<Muscle> = emptySet(),
    val archived: Boolean = false,
    val isCustom: Boolean = true,
    val saved: Boolean = false,
    val error: String? = null
) {
    val isValid: Boolean = name.isNotBlank() && muscles.isNotEmpty()
}

class ExerciseEditViewModel(
    private val repo: ExerciseRepository
) : ViewModel() {

    private val _state = MutableStateFlow(ExerciseEditUiState())
    val state: StateFlow<ExerciseEditUiState> = _state.asStateFlow()

    fun load(id: String?) {
        if (id == null) return
        viewModelScope.launch {
            val ex = repo.getById(id) ?: return@launch
            _state.value = ExerciseEditUiState(
                id = ex.id,
                name = ex.name,
                location = ex.location,
                muscles = ex.muscles.toSet(),
                archived = ex.archived,
                isCustom = ex.isCustom
            )
        }
    }

    fun setName(n: String) { _state.value = _state.value.copy(name = n, error = null) }
    fun setLocation(l: Location) { _state.value = _state.value.copy(location = l) }

    fun toggleMuscle(m: Muscle) {
        val cur = _state.value.muscles
        val next = if (m in cur) cur - m else cur + m
        _state.value = _state.value.copy(muscles = next)
    }

    fun save() {
        val s = _state.value
        if (!s.isValid) {
            _state.value = s.copy(error = "Name + at least one muscle required")
            return
        }
        viewModelScope.launch {
            if (s.id == null) {
                repo.create(s.name, s.location, s.muscles.toList())
            } else {
                repo.upsert(
                    ExerciseEntity(
                        id = s.id,
                        name = s.name.trim(),
                        location = s.location,
                        muscles = s.muscles.toList(),
                        archived = s.archived,
                        isCustom = s.isCustom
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
                ExerciseEditViewModel(ServiceLocator.exerciseRepo) as T
        }
    }
}
