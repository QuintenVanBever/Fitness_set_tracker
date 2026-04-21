package com.gymtracker.data

import com.gymtracker.data.entity.SetLogEntity
import com.gymtracker.data.repo.Aggregations
import com.gymtracker.data.repo.Aggregations.ProgressBand
import com.gymtracker.domain.Muscle
import com.gymtracker.domain.RepBucket
import org.junit.Assert.assertEquals
import org.junit.Test

class AggregationsTest {

    private fun log(muscles: List<Muscle>) = SetLogEntity(
        id = java.util.UUID.randomUUID().toString(),
        timestampUtcMillis = 0L,
        localDate = "2026-04-21",
        isoWeekKey = "2026-W17",
        exerciseId = "x",
        exerciseName = "x",
        repBucket = RepBucket.R_9_12,
        muscleSnapshot = muscles
    )

    @Test
    fun `compound lift increments each muscle once`() {
        val logs = listOf(
            log(listOf(Muscle.CHEST, Muscle.TRICEPS, Muscle.FRONT_DELTS)),
            log(listOf(Muscle.CHEST))
        )
        val sums = Aggregations.setsPerMuscle(logs)
        assertEquals(2, sums[Muscle.CHEST])
        assertEquals(1, sums[Muscle.TRICEPS])
        assertEquals(1, sums[Muscle.FRONT_DELTS])
        assertEquals(null, sums[Muscle.QUADS])
    }

    @Test
    fun `bands match thresholds`() {
        // target 10
        assertEquals(ProgressBand.LOW, Aggregations.band(0, 10))
        assertEquals(ProgressBand.LOW, Aggregations.band(4, 10))
        assertEquals(ProgressBand.MID, Aggregations.band(5, 10))
        assertEquals(ProgressBand.MID, Aggregations.band(9, 10))
        assertEquals(ProgressBand.GOOD, Aggregations.band(10, 10))
        assertEquals(ProgressBand.GOOD, Aggregations.band(14, 10))
        assertEquals(ProgressBand.OVER, Aggregations.band(15, 10))
        assertEquals(ProgressBand.OVER, Aggregations.band(20, 10))
    }

    @Test
    fun `target zero is treated as good`() {
        assertEquals(ProgressBand.GOOD, Aggregations.band(0, 0))
        assertEquals(ProgressBand.GOOD, Aggregations.band(5, 0))
    }
}
