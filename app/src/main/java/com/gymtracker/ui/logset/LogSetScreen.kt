package com.gymtracker.ui.logset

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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Replay
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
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
import com.gymtracker.data.entity.ExerciseEntity
import com.gymtracker.domain.Location
import com.gymtracker.domain.RepBucket

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LogSetScreen(
    onClose: () -> Unit,
    vm: LogSetViewModel = viewModel(factory = LogSetViewModel.Factory)
) {
    val state by vm.state.collectAsStateWithLifecycle()
    var pickedExercise by remember { mutableStateOf<ExerciseEntity?>(null) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Log set") },
                navigationIcon = {
                    IconButton(onClick = onClose) {
                        Icon(Icons.Filled.ArrowBack, contentDescription = "Back")
                    }
                },
                actions = {
                    if (state.lastLoggedExercise != null) {
                        IconButton(onClick = { vm.logRepeatLast() }) {
                            Icon(Icons.Filled.Replay, contentDescription = "Repeat last")
                        }
                    }
                }
            )
        }
    ) { padding ->
        Column(
            Modifier
                .padding(padding)
                .fillMaxSize()
                .padding(horizontal = 12.dp)
        ) {
            OutlinedTextField(
                value = state.query,
                onValueChange = vm::setQuery,
                label = { Text("Search exercise") },
                singleLine = true,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 8.dp)
            )
            Spacer(Modifier.height(8.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                FilterChip(
                    selected = state.locationFilter == null,
                    onClick = { vm.setLocation(null) },
                    label = { Text("All") }
                )
                FilterChip(
                    selected = state.locationFilter == Location.HOME,
                    onClick = { vm.setLocation(Location.HOME) },
                    label = { Text("Home") }
                )
                FilterChip(
                    selected = state.locationFilter == Location.GYM,
                    onClick = { vm.setLocation(Location.GYM) },
                    label = { Text("Gym") }
                )
            }
            if (state.recents.isNotEmpty() && state.query.isBlank()) {
                Spacer(Modifier.height(12.dp))
                Text(
                    "Recent",
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f)
                )
                Spacer(Modifier.height(6.dp))
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(state.recents, key = { it.id }) { ex ->
                        FilterChip(
                            selected = false,
                            onClick = { pickedExercise = ex },
                            label = { Text(ex.name) }
                        )
                    }
                }
            }
            Spacer(Modifier.height(12.dp))
            Text(
                "All exercises",
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f)
            )
            Spacer(Modifier.height(6.dp))
            LazyColumn(
                Modifier.fillMaxSize(),
                verticalArrangement = Arrangement.spacedBy(6.dp),
                contentPadding = androidx.compose.foundation.layout.PaddingValues(bottom = 24.dp)
            ) {
                items(state.results, key = { it.id }) { ex ->
                    ExerciseRow(ex) { pickedExercise = ex }
                }
                if (state.results.isEmpty()) {
                    item {
                        Text(
                            "No matches",
                            modifier = Modifier.padding(8.dp),
                            color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f)
                        )
                    }
                }
            }
        }
    }

    if (pickedExercise != null) {
        BucketPickerDialog(
            exercise = pickedExercise!!,
            onDismiss = { pickedExercise = null },
            onPick = { bucket ->
                vm.logSet(pickedExercise!!, bucket)
                pickedExercise = null
            }
        )
    }

    val justLogged = state.justLogged
    if (justLogged != null) {
        AlertDialog(
            onDismissRequest = { vm.clearJustLogged() },
            title = { Text("Logged") },
            text = {
                Text("${justLogged.exerciseName} · ${justLogged.repBucket.label}")
            },
            confirmButton = {
                TextButton(onClick = { vm.clearJustLogged() }) { Text("Add another") }
            },
            dismissButton = {
                TextButton(onClick = { vm.clearJustLogged(); onClose() }) { Text("Done") }
            }
        )
    }
}

@Composable
private fun ExerciseRow(ex: ExerciseEntity, onClick: () -> Unit) {
    Row(
        Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(10.dp))
            .background(MaterialTheme.colorScheme.surface)
            .padding(12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(Modifier.weight(1f)) {
            Text(ex.name, style = MaterialTheme.typography.bodyLarge)
            Text(
                ex.muscles.joinToString(" · ") { it.displayName },
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f)
            )
        }
        Button(onClick = onClick) { Text("Log") }
    }
}

@Composable
private fun BucketPickerDialog(
    exercise: ExerciseEntity,
    onDismiss: () -> Unit,
    onPick: (RepBucket) -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(exercise.name) },
        text = {
            Column {
                Text(
                    "Pick rep range",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f)
                )
                Spacer(Modifier.height(12.dp))
                BucketGrid(onPick)
            }
        },
        confirmButton = {},
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel") }
        }
    )
}

@Composable
private fun BucketGrid(onPick: (RepBucket) -> Unit) {
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            BucketChip(RepBucket.R_6_8, onPick, Modifier.weight(1f))
            BucketChip(RepBucket.R_9_12, onPick, Modifier.weight(1f))
        }
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            BucketChip(RepBucket.R_13_15, onPick, Modifier.weight(1f))
            BucketChip(RepBucket.R_15_PLUS, onPick, Modifier.weight(1f))
        }
    }
}

@Composable
private fun BucketChip(
    bucket: RepBucket,
    onPick: (RepBucket) -> Unit,
    modifier: Modifier = Modifier
) {
    Button(
        onClick = { onPick(bucket) },
        modifier = modifier.height(56.dp)
    ) {
        Text(bucket.label, style = MaterialTheme.typography.titleMedium)
    }
}
