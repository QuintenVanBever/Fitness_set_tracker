package com.gymtracker.data.repo

import com.gymtracker.data.entity.SetLogEntity
import com.gymtracker.domain.Muscle

/** Pure aggregation helpers (testable, no Android deps). */
object Aggregations {

    /** Sum sets per muscle from a list of logs. */
    fun setsPerMuscle(logs: List<SetLogEntity>): Map<Muscle, Int> {
        val out = mutableMapOf<Muscle, Int>()
        for (l in logs) {
            for (m in l.muscleSnapshot) {
                out[m] = (out[m] ?: 0) + 1
            }
        }
        return out
    }

    enum class ProgressBand { LOW, MID, GOOD, OVER }

    fun band(current: Int, target: Int): ProgressBand {
        if (target <= 0) return ProgressBand.GOOD
        val pct = current.toDouble() / target.toDouble()
        return when {
            pct < 0.5 -> ProgressBand.LOW
            pct < 1.0 -> ProgressBand.MID
            pct < 1.5 -> ProgressBand.GOOD
            else -> ProgressBand.OVER
        }
    }
}
