package com.gymtracker.ui.common

import androidx.compose.ui.graphics.Color
import com.gymtracker.data.repo.Aggregations.ProgressBand
import com.gymtracker.ui.theme.ProgressGood
import com.gymtracker.ui.theme.ProgressLow
import com.gymtracker.ui.theme.ProgressMid
import com.gymtracker.ui.theme.ProgressOver

fun bandColor(band: ProgressBand): Color = when (band) {
    ProgressBand.LOW -> ProgressLow
    ProgressBand.MID -> ProgressMid
    ProgressBand.GOOD -> ProgressGood
    ProgressBand.OVER -> ProgressOver
}
