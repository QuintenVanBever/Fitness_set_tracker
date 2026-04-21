package com.gymtracker.ui.history

import androidx.compose.foundation.background
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.AssistChip
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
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
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.gymtracker.data.entity.SetLogEntity
import com.gymtracker.domain.RepBucket
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId
import java.time.format.DateTimeFormatter

@OptIn(ExperimentalMaterial3Api::class, ExperimentalFoundationApi::class)
@Composable
fun DayDetailScreen(
    dateArg: String,
    onBack: () -> Unit,
    vm: DayDetailViewModel = viewModel(factory = DayDetailViewModel.Factory)
) {
    LaunchedEffect(dateArg) {
        runCatching { LocalDate.parse(dateArg) }.getOrNull()?.let(vm::setDate)
    }
    val state by vm.state.collectAsStateWithLifecycle()
    var pendingEdit by remember { mutableStateOf<SetLogEntity?>(null) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(state.date.format(DateTimeFormatter.ofPattern("EEEE d MMM yyyy")))
                },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.Filled.ArrowBack, contentDescription = "Back")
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
            if (state.logs.isEmpty()) {
                Text(
                    "No sets logged this day.",
                    Modifier
                        .fillMaxWidth()
                        .padding(24.dp),
                    textAlign = TextAlign.Center,
                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f)
                )
            } else {
                LazyColumn(
                    Modifier.fillMaxSize(),
                    verticalArrangement = Arrangement.spacedBy(6.dp),
                    contentPadding = androidx.compose.foundation.layout.PaddingValues(top = 8.dp, bottom = 24.dp)
                ) {
                    items(state.logs, key = { it.id }) { log ->
                        SetRow(log, onLongPress = { pendingEdit = log })
                    }
                }
            }
        }
    }

    val edit = pendingEdit
    if (edit != null) {
        AlertDialog(
            onDismissRequest = { pendingEdit = null },
            title = { Text(edit.exerciseName) },
            text = {
                Column {
                    Text(
                        "Edit rep range or delete this set",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f)
                    )
                    Spacer(Modifier.padding(6.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        for (b in RepBucket.entries) {
                            AssistChip(
                                onClick = {
                                    vm.updateBucket(edit, b)
                                    pendingEdit = null
                                },
                                label = { Text(b.label) },
                                enabled = b != edit.repBucket
                            )
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { pendingEdit = null }) { Text("Close") }
            },
            dismissButton = {
                TextButton(
                    onClick = {
                        vm.delete(edit)
                        pendingEdit = null
                    }
                ) { Text("Delete") }
            }
        )
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun SetRow(log: SetLogEntity, onLongPress: () -> Unit) {
    val time = Instant.ofEpochMilli(log.timestampUtcMillis)
        .atZone(ZoneId.systemDefault())
        .toLocalTime()
        .format(DateTimeFormatter.ofPattern("HH:mm"))
    Column(
        Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(10.dp))
            .background(MaterialTheme.colorScheme.surface)
            .combinedClickable(
                onClick = {},
                onLongClick = onLongPress
            )
            .padding(12.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(log.exerciseName, style = MaterialTheme.typography.bodyLarge, modifier = Modifier.weight(1f))
            Text(log.repBucket.label, style = MaterialTheme.typography.bodyMedium)
        }
        Text(
            "$time · ${log.muscleSnapshot.joinToString(", ") { it.displayName }}",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f)
        )
    }
}
