package com.gymtracker.ui.history

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.ChevronLeft
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.gymtracker.data.repo.Aggregations
import com.gymtracker.domain.Muscle
import com.gymtracker.ui.common.bandColor
import java.time.DayOfWeek
import java.time.LocalDate
import java.time.YearMonth
import java.time.format.TextStyle
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HistoryScreen(
    onBack: () -> Unit,
    onOpenDay: (LocalDate) -> Unit,
    vm: HistoryViewModel = viewModel(factory = HistoryViewModel.Factory)
) {
    val state by vm.state.collectAsStateWithLifecycle()

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("History") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.Filled.ArrowBack, contentDescription = "Back")
                    }
                }
            )
        }
    ) { padding ->
        LazyColumn(
            Modifier
                .padding(padding)
                .fillMaxSize()
                .padding(horizontal = 12.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item { CalendarSection(state.month, state.daysWithLogs, vm::prevMonth, vm::nextMonth, onOpenDay) }
            item { WeekSummarySection(state, vm::prevWeek, vm::nextWeek) }
            item { TrendSection(state, vm::setTrendMuscle) }
            item { Spacer(Modifier.height(24.dp)) }
        }
    }
}

@Composable
private fun CalendarSection(
    month: YearMonth,
    daysWithLogs: Set<LocalDate>,
    onPrev: () -> Unit,
    onNext: () -> Unit,
    onOpenDay: (LocalDate) -> Unit
) {
    Column(
        Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .background(MaterialTheme.colorScheme.surface)
            .padding(12.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            IconButton(onClick = onPrev) { Icon(Icons.Filled.ChevronLeft, "Prev") }
            Text(
                "${month.month.getDisplayName(TextStyle.FULL, Locale.getDefault())} ${month.year}",
                style = MaterialTheme.typography.titleMedium,
                modifier = Modifier.weight(1f),
                textAlign = TextAlign.Center
            )
            IconButton(onClick = onNext) { Icon(Icons.Filled.ChevronRight, "Next") }
        }
        Spacer(Modifier.height(6.dp))
        Row(Modifier.fillMaxWidth()) {
            for (d in 0..6) {
                val dow = DayOfWeek.MONDAY.plus(d.toLong())
                Text(
                    dow.getDisplayName(TextStyle.SHORT, Locale.getDefault()).take(2),
                    Modifier.weight(1f),
                    textAlign = TextAlign.Center,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f)
                )
            }
        }
        MonthGrid(month, daysWithLogs, onOpenDay)
    }
}

@Composable
private fun MonthGrid(
    month: YearMonth,
    daysWithLogs: Set<LocalDate>,
    onOpenDay: (LocalDate) -> Unit
) {
    val firstOfMonth = month.atDay(1)
    val firstDow = firstOfMonth.dayOfWeek.value // Mon=1
    val leadingBlanks = (firstDow - 1).coerceAtLeast(0)
    val totalDays = month.lengthOfMonth()
    val cells = leadingBlanks + totalDays
    val rows = (cells + 6) / 7
    val today = LocalDate.now()

    Column {
        for (r in 0 until rows) {
            Row(Modifier.fillMaxWidth()) {
                for (c in 0..6) {
                    val cellIdx = r * 7 + c
                    val dayNum = cellIdx - leadingBlanks + 1
                    if (dayNum in 1..totalDays) {
                        val date = month.atDay(dayNum)
                        val hasLog = date in daysWithLogs
                        val isToday = date == today
                        Box(
                            Modifier
                                .weight(1f)
                                .padding(2.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Box(
                                Modifier
                                    .size(36.dp)
                                    .clip(CircleShape)
                                    .background(
                                        when {
                                            hasLog -> MaterialTheme.colorScheme.primary.copy(alpha = 0.25f)
                                            isToday -> MaterialTheme.colorScheme.primary.copy(alpha = 0.08f)
                                            else -> Color.Transparent
                                        }
                                    )
                                    .clickable { onOpenDay(date) },
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    dayNum.toString(),
                                    style = MaterialTheme.typography.bodyMedium,
                                    fontWeight = if (isToday) FontWeight.Bold else FontWeight.Normal
                                )
                            }
                        }
                    } else {
                        Box(Modifier.weight(1f).padding(2.dp)) {}
                    }
                }
            }
        }
    }
}

@Composable
private fun WeekSummarySection(
    state: HistoryUiState,
    onPrev: () -> Unit,
    onNext: () -> Unit
) {
    Column(
        Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .background(MaterialTheme.colorScheme.surface)
            .padding(12.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            IconButton(onClick = onPrev) { Icon(Icons.Filled.ChevronLeft, "Prev week") }
            Text(
                "Week ${state.weekKey}",
                style = MaterialTheme.typography.titleMedium,
                modifier = Modifier.weight(1f),
                textAlign = TextAlign.Center
            )
            IconButton(onClick = onNext) { Icon(Icons.Filled.ChevronRight, "Next week") }
        }
        Spacer(Modifier.height(8.dp))
        for (row in state.weekRows) {
            Row(
                Modifier
                    .fillMaxWidth()
                    .padding(vertical = 4.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    row.muscle.displayName,
                    Modifier.weight(1f),
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = if (row.isFocus) FontWeight.SemiBold else FontWeight.Normal
                )
                Box(
                    Modifier
                        .height(6.dp)
                        .weight(2f)
                        .clip(RoundedCornerShape(3.dp))
                        .background(MaterialTheme.colorScheme.onSurface.copy(alpha = 0.08f))
                ) {
                    val pct = if (row.target == 0) 1f else (row.current.toFloat() / row.target).coerceAtMost(1f)
                    Box(
                        Modifier
                            .fillMaxWidth(pct)
                            .height(6.dp)
                            .background(bandColor(Aggregations.band(row.current, row.target)))
                    )
                }
                Spacer(Modifier.size(8.dp))
                Text(
                    "${row.current}/${row.target}",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f)
                )
            }
        }
    }
}

@Composable
private fun TrendSection(state: HistoryUiState, onMuscle: (Muscle) -> Unit) {
    Column(
        Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .background(MaterialTheme.colorScheme.surface)
            .padding(12.dp)
    ) {
        Text(
            "Trend · last 12 weeks",
            style = MaterialTheme.typography.titleMedium
        )
        Spacer(Modifier.height(6.dp))
        LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            items(Muscle.entries.toList(), key = { it.name }) { m ->
                FilterChip(
                    selected = m == state.trendMuscle,
                    onClick = { onMuscle(m) },
                    label = { Text(m.displayName) }
                )
            }
        }
        Spacer(Modifier.height(12.dp))
        BarChart(state.trend.map { it.count })
    }
}

@Composable
private fun BarChart(values: List<Int>) {
    if (values.isEmpty()) return
    val max = (values.max().coerceAtLeast(1)).toFloat()
    Row(
        Modifier
            .fillMaxWidth()
            .height(120.dp),
        verticalAlignment = Alignment.Bottom,
        horizontalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        for (v in values) {
            val frac = (v / max).coerceIn(0f, 1f)
            Column(
                Modifier.weight(1f),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Box(
                    Modifier
                        .height((100f * frac).dp.coerceAtLeast(2.dp))
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(topStart = 3.dp, topEnd = 3.dp))
                        .background(MaterialTheme.colorScheme.primary)
                )
                Text(
                    v.toString(),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f)
                )
            }
        }
    }
}
