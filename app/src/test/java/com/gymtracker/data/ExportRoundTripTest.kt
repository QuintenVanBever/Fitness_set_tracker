package com.gymtracker.data

import com.gymtracker.data.export.ExportBundle
import com.gymtracker.data.export.ExportedExercise
import com.gymtracker.data.export.ExportedMuscleTarget
import com.gymtracker.data.export.ExportedSet
import com.gymtracker.data.export.ExportedTemplate
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import org.junit.Assert.assertEquals
import org.junit.Test

class ExportRoundTripTest {

    private val json = Json { prettyPrint = true; ignoreUnknownKeys = true; encodeDefaults = true }

    @Test
    fun `serializing then parsing preserves contents`() {
        val bundle = ExportBundle(
            schemaVersion = 1,
            exportedAtUtcMillis = 1_700_000_000_000L,
            exercises = listOf(
                ExportedExercise(
                    "seed_pushup",
                    "Push-up",
                    "HOME",
                    listOf("CHEST", "TRICEPS", "FRONT_DELTS", "CORE"),
                    archived = false,
                    isCustom = false
                )
            ),
            muscleTargets = listOf(
                ExportedMuscleTarget("CHEST", 10, 14, false)
            ),
            templates = listOf(
                ExportedTemplate("t1", "Push Day", listOf("seed_pushup"))
            ),
            sets = listOf(
                ExportedSet(
                    id = "s1",
                    timestampUtcMillis = 1_700_000_001_000L,
                    localDate = "2026-04-21",
                    isoWeekKey = "2026-W17",
                    exerciseId = "seed_pushup",
                    exerciseName = "Push-up",
                    repBucket = "R_9_12",
                    muscleSnapshot = listOf("CHEST", "TRICEPS")
                )
            )
        )
        val str = json.encodeToString(bundle)
        val parsed = json.decodeFromString<ExportBundle>(str)
        assertEquals(bundle, parsed)
    }
}
