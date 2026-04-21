package com.gymtracker.ui.templates

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.gymtracker.domain.RepBucket

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TemplateRunnerScreen(
    templateId: String,
    onDone: () -> Unit,
    vm: TemplateRunnerViewModel = viewModel(factory = TemplateRunnerViewModel.Factory)
) {
    LaunchedEffect(templateId) { vm.load(templateId) }
    val state by vm.state.collectAsStateWithLifecycle()
    LaunchedEffect(state.finished) { if (state.finished) onDone() }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(state.templateName.ifBlank { "Template" }) },
                navigationIcon = {
                    IconButton(onClick = onDone) { Icon(Icons.Filled.ArrowBack, "Back") }
                }
            )
        }
    ) { padding ->
        val current = state.current
        if (current == null) {
            Box(Modifier.padding(padding).fillMaxSize(), contentAlignment = Alignment.Center) {
                Text("Loading…")
            }
            return@Scaffold
        }
        Column(
            Modifier
                .padding(padding)
                .fillMaxSize()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Text(
                "Exercise ${state.currentIndex + 1} / ${state.exercises.size}",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f)
            )
            Column(
                Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(12.dp))
                    .background(MaterialTheme.colorScheme.surface)
                    .padding(16.dp)
            ) {
                Text(current.name, style = MaterialTheme.typography.titleLarge)
                Text(
                    current.muscles.joinToString(" · ") { it.displayName },
                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f)
                )
                Spacer(Modifier.height(12.dp))
                Text(
                    "${state.setsThisExercise} sets logged",
                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f)
                )
            }

            Text("Tap a rep range to log a set", textAlign = TextAlign.Center, modifier = Modifier.fillMaxWidth())
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    LogBtn(RepBucket.R_6_8, vm::logSet, Modifier.weight(1f))
                    LogBtn(RepBucket.R_9_12, vm::logSet, Modifier.weight(1f))
                }
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    LogBtn(RepBucket.R_13_15, vm::logSet, Modifier.weight(1f))
                    LogBtn(RepBucket.R_15_PLUS, vm::logSet, Modifier.weight(1f))
                }
            }
            Spacer(Modifier.weight(1f))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedButton(
                    onClick = { vm.prevExercise() },
                    enabled = state.currentIndex > 0,
                    modifier = Modifier.weight(1f)
                ) { Text("Previous") }
                if (state.isLast) {
                    Button(
                        onClick = { vm.finish() },
                        modifier = Modifier.weight(1f)
                    ) { Text("Finish") }
                } else {
                    Button(
                        onClick = { vm.nextExercise() },
                        modifier = Modifier.weight(1f)
                    ) { Text("Next exercise") }
                }
            }
        }
    }
}

@Composable
private fun LogBtn(b: RepBucket, onPick: (RepBucket) -> Unit, modifier: Modifier = Modifier) {
    Button(
        onClick = { onPick(b) },
        modifier = modifier.height(56.dp)
    ) {
        Text(b.label, style = MaterialTheme.typography.titleMedium)
    }
}
