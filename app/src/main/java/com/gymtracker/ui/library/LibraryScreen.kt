package com.gymtracker.ui.library

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Archive
import androidx.compose.material.icons.filled.Unarchive
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.gymtracker.data.entity.ExerciseEntity
import com.gymtracker.domain.Location
import com.gymtracker.domain.Muscle

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LibraryScreen(
    onBack: () -> Unit,
    onAdd: () -> Unit,
    onEdit: (String) -> Unit,
    vm: LibraryViewModel = viewModel(factory = LibraryViewModel.Factory)
) {
    val state by vm.state.collectAsStateWithLifecycle()
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Exercise library") },
                navigationIcon = {
                    IconButton(onClick = onBack) { Icon(Icons.Filled.ArrowBack, "Back") }
                }
            )
        },
        floatingActionButton = {
            FloatingActionButton(onClick = onAdd) {
                Icon(Icons.Filled.Add, contentDescription = "Add")
            }
        }
    ) { padding ->
        Column(
            Modifier
                .padding(padding)
                .fillMaxSize()
                .padding(horizontal = 12.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                LocationChips(state.locationFilter, vm::setLocation, Modifier.weight(1f))
                Text("Archived", style = MaterialTheme.typography.bodyMedium)
                Spacer(Modifier.width(4.dp))
                Switch(checked = state.showArchived, onCheckedChange = { vm.toggleArchived() })
            }
            Spacer(Modifier.height(6.dp))
            MuscleChips(state.muscleFilter, vm::setMuscle)
            Spacer(Modifier.height(8.dp))
            LazyColumn(
                Modifier.fillMaxSize(),
                verticalArrangement = Arrangement.spacedBy(6.dp),
                contentPadding = androidx.compose.foundation.layout.PaddingValues(bottom = 96.dp)
            ) {
                items(state.exercises, key = { it.id }) { ex ->
                    ExerciseRow(
                        ex,
                        onClick = { onEdit(ex.id) },
                        onArchiveToggle = { vm.setArchived(ex.id, !ex.archived) }
                    )
                }
            }
        }
    }
}

@Composable
private fun LocationChips(selected: Location?, onPick: (Location?) -> Unit, modifier: Modifier = Modifier) {
    Row(modifier, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
        FilterChip(selected == null, { onPick(null) }, label = { Text("All") })
        FilterChip(selected == Location.HOME, { onPick(Location.HOME) }, label = { Text("Home") })
        FilterChip(selected == Location.GYM, { onPick(Location.GYM) }, label = { Text("Gym") })
    }
}

@Composable
private fun MuscleChips(selected: Muscle?, onPick: (Muscle?) -> Unit) {
    LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
        item {
            FilterChip(selected == null, { onPick(null) }, label = { Text("All muscles") })
        }
        items(Muscle.entries.toList(), key = { it.name }) { m ->
            FilterChip(selected == m, { onPick(m) }, label = { Text(m.displayName) })
        }
    }
}

@Composable
private fun ExerciseRow(
    ex: ExerciseEntity,
    onClick: () -> Unit,
    onArchiveToggle: () -> Unit
) {
    Row(
        Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(10.dp))
            .background(MaterialTheme.colorScheme.surface)
            .clickable(onClick = onClick)
            .padding(12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(Modifier.weight(1f)) {
            Text(
                ex.name,
                style = MaterialTheme.typography.bodyLarge,
                textDecoration = if (ex.archived) TextDecoration.LineThrough else TextDecoration.None
            )
            Text(
                "${ex.location.displayName} · ${ex.muscles.joinToString(" · ") { it.displayName }}",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f)
            )
        }
        IconButton(onClick = onArchiveToggle) {
            Icon(
                if (ex.archived) Icons.Filled.Unarchive else Icons.Filled.Archive,
                contentDescription = if (ex.archived) "Unarchive" else "Archive"
            )
        }
    }
}

