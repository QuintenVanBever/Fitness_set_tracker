package com.gymtracker.data.export

import kotlinx.serialization.Serializable

@Serializable
data class ExportBundle(
    val schemaVersion: Int = 1,
    val exportedAtUtcMillis: Long,
    val exercises: List<ExportedExercise>,
    val muscleTargets: List<ExportedMuscleTarget>,
    val templates: List<ExportedTemplate>,
    val sets: List<ExportedSet>
)

@Serializable
data class ExportedExercise(
    val id: String,
    val name: String,
    val location: String,
    val muscles: List<String>,
    val archived: Boolean,
    val isCustom: Boolean
)

@Serializable
data class ExportedMuscleTarget(
    val muscleId: String,
    val defaultTarget: Int,
    val focusTarget: Int,
    val isFocus: Boolean
)

@Serializable
data class ExportedTemplate(
    val id: String,
    val name: String,
    val exerciseIds: List<String>
)

@Serializable
data class ExportedSet(
    val id: String,
    val timestampUtcMillis: Long,
    val localDate: String,
    val isoWeekKey: String,
    val exerciseId: String,
    val exerciseName: String,
    val repBucket: String,
    val muscleSnapshot: List<String>
)
