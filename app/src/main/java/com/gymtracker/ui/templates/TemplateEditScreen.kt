package com.gymtracker.ui.templates

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.ArrowDownward
import androidx.compose.material.icons.filled.ArrowUpward
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TemplateEditScreen(
    templateId: String?,
    onDone: () -> Unit,
    vm: TemplateEditViewModel = viewModel(factory = TemplateEditViewModel.Factory)
) {
    LaunchedEffect(templateId) { vm.load(templateId) }
    val state by vm.state.collectAsStateWithLifecycle()
    val allExercises by vm.allExercises.collectAsStateWithLifecycle()
    LaunchedEffect(state.saved) { if (state.saved) onDone() }

    var showPicker by remember { mutableStateOf(false) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(if (state.id == null) "New template" else "Edit template") },
                navigationIcon = {
                    IconButton(onClick = onDone) { Icon(Icons.Filled.ArrowBack, "Back") }
                }
            )
        }
    ) { padding ->
        Column(
            Modifier
                .padding(padding)
                .fillMaxSize()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            OutlinedTextField(
                value = state.name,
                onValueChange = vm::setName,
                label = { Text("Template name") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text("Exercises", style = MaterialTheme.typography.titleMedium, modifier = Modifier.weight(1f))
                OutlinedButton(onClick = { showPicker = true }) {
                    Icon(Icons.Filled.Add, contentDescription = null)
                    Spacer(Modifier.padding(2.dp))
                    Text("Add")
                }
            }
            LazyColumn(
                Modifier
                    .weight(1f)
                    .fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                itemsIndexed(state.orderedExercises, key = { _, e -> e.id }) { idx, ex ->
                    Row(
                        Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(10.dp))
                            .background(MaterialTheme.colorScheme.surface)
                            .padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("${idx + 1}.", modifier = Modifier.padding(end = 8.dp))
                        Text(ex.name, modifier = Modifier.weight(1f))
                        IconButton(onClick = { vm.moveUp(idx) }) { Icon(Icons.Filled.ArrowUpward, "Up") }
                        IconButton(onClick = { vm.moveDown(idx) }) { Icon(Icons.Filled.ArrowDownward, "Down") }
                        IconButton(onClick = { vm.removeAt(idx) }) { Icon(Icons.Filled.Close, "Remove") }
                    }
                }
            }
            if (state.error != null) {
                Text(state.error!!, color = MaterialTheme.colorScheme.error)
            }
            Button(
                onClick = vm::save,
                enabled = state.isValid,
                modifier = Modifier.fillMaxWidth()
            ) { Text("Save") }
        }
    }

    if (showPicker) {
        ExercisePickerDialog(
            available = allExercises.filter { e -> state.orderedExercises.none { it.id == e.id } },
            onPick = { ex -> vm.addExercise(ex); showPicker = false },
            onDismiss = { showPicker = false }
        )
    }
}

@Composable
private fun ExercisePickerDialog(
    available: List<com.gymtracker.data.entity.ExerciseEntity>,
    onPick: (com.gymtracker.data.entity.ExerciseEntity) -> Unit,
    onDismiss: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Add exercise") },
        text = {
            LazyColumn(Modifier.fillMaxWidth().height(360.dp)) {
                itemsIndexed(available, key = { _, e -> e.id }) { _, ex ->
                    TextButton(
                        onClick = { onPick(ex) },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(ex.name, modifier = Modifier.fillMaxWidth())
                    }
                }
            }
        },
        confirmButton = {},
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel") }
        }
    )
}
