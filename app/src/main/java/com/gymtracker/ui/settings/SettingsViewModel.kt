package com.gymtracker.ui.settings

import android.content.Context
import android.net.Uri
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.gymtracker.data.entity.MuscleTargetEntity
import com.gymtracker.data.export.ExportFiles
import com.gymtracker.data.export.ExportManager
import com.gymtracker.data.repo.MuscleTargetRepository
import com.gymtracker.domain.Muscle
import com.gymtracker.util.ServiceLocator
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

data class TargetRow(
    val muscle: Muscle,
    val defaultTarget: Int,
    val focusTarget: Int,
    val isFocus: Boolean
)

data class SettingsUiState(
    val rows: List<TargetRow> = emptyList(),
    val message: String? = null
)

class SettingsViewModel(
    private val targetRepo: MuscleTargetRepository,
    private val exportManager: ExportManager
) : ViewModel() {

    private val message = MutableStateFlow<String?>(null)

    val state: StateFlow<SettingsUiState> = combine(
        targetRepo.observeAll().map { list ->
            val byId = list.associateBy { it.muscleId }
            Muscle.entries.map { m ->
                val t = byId[m.name]
                TargetRow(
                    muscle = m,
                    defaultTarget = t?.defaultTarget ?: 0,
                    focusTarget = t?.focusTarget ?: 0,
                    isFocus = t?.isFocus == true
                )
            }
        },
        message
    ) { rows, msg ->
        SettingsUiState(rows, msg)
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), SettingsUiState())

    fun setDefault(muscle: Muscle, value: Int) = update(muscle) { it.copy(defaultTarget = value) }
    fun setFocus(muscle: Muscle, value: Int) = update(muscle) { it.copy(focusTarget = value) }
    fun toggleFocusFlag(muscle: Muscle, isFocus: Boolean) = update(muscle) { it.copy(isFocus = isFocus) }

    private fun update(muscle: Muscle, mut: (MuscleTargetEntity) -> MuscleTargetEntity) =
        viewModelScope.launch {
            val current = targetRepo.all().firstOrNull { it.muscleId == muscle.name }
                ?: MuscleTargetEntity(muscle.name, 0, 0, false)
            targetRepo.upsert(mut(current))
        }

    fun resetDefaults() = viewModelScope.launch {
        targetRepo.resetToDefaults()
        message.value = "Reset to research defaults"
    }

    fun exportJson(context: Context, share: (Uri) -> Unit) = viewModelScope.launch {
        val content = exportManager.exportJson()
        val uri = withContext(Dispatchers.IO) {
            ExportFiles.writeJson(context, content, "gym_tracker_${System.currentTimeMillis()}.json")
        }
        share(uri)
    }

    fun exportCsv(context: Context, share: (Uri) -> Unit) = viewModelScope.launch {
        val content = exportManager.exportCsv()
        val uri = withContext(Dispatchers.IO) {
            ExportFiles.writeCsv(context, content, "gym_tracker_${System.currentTimeMillis()}.csv")
        }
        share(uri)
    }

    fun importJson(context: Context, uri: Uri) = viewModelScope.launch {
        val content = withContext(Dispatchers.IO) {
            context.contentResolver.openInputStream(uri)?.bufferedReader()?.use { it.readText() }
        }
        if (content == null) {
            message.value = "Could not read file"
            return@launch
        }
        when (val result = exportManager.importJson(content)) {
            is ExportManager.ImportResult.Success ->
                message.value = "Imported ${result.sets} sets, ${result.exercises} exercises"
            is ExportManager.ImportResult.Failure ->
                message.value = "Import failed: ${result.message}"
        }
    }

    fun clearMessage() { message.value = null }

    companion object {
        val Factory: ViewModelProvider.Factory = object : ViewModelProvider.Factory {
            @Suppress("UNCHECKED_CAST")
            override fun <T : ViewModel> create(modelClass: Class<T>): T =
                SettingsViewModel(
                    targetRepo = ServiceLocator.muscleTargetRepo,
                    exportManager = ServiceLocator.exportManager
                ) as T
        }
    }
}
