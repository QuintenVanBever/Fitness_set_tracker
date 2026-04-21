package com.gymtracker.data.export

import com.gymtracker.data.entity.ExerciseEntity
import com.gymtracker.data.entity.MuscleTargetEntity
import com.gymtracker.data.entity.SetLogEntity
import com.gymtracker.data.entity.TemplateEntity
import com.gymtracker.data.repo.ExerciseRepository
import com.gymtracker.data.repo.MuscleTargetRepository
import com.gymtracker.data.repo.SetLogRepository
import com.gymtracker.data.repo.TemplateRepository
import com.gymtracker.domain.Location
import com.gymtracker.domain.Muscle
import com.gymtracker.domain.RepBucket
import kotlinx.coroutines.flow.first
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json

class ExportManager(
    private val exerciseRepo: ExerciseRepository,
    private val setLogRepo: SetLogRepository,
    private val muscleTargetRepo: MuscleTargetRepository,
    private val templateRepo: TemplateRepository
) {

    private val json = Json {
        prettyPrint = true
        ignoreUnknownKeys = true
        encodeDefaults = true
    }

    suspend fun buildBundle(now: Long = System.currentTimeMillis()): ExportBundle {
        val exercises = exerciseRepo.observeAll().first()
        val targets = muscleTargetRepo.all()
        val templates = templateRepo.all()
        val sets = setLogRepo.all()
        return ExportBundle(
            schemaVersion = 1,
            exportedAtUtcMillis = now,
            exercises = exercises.map { it.toExported() },
            muscleTargets = targets.map { it.toExported() },
            templates = templates.map { it.toExported() },
            sets = sets.map { it.toExported() }
        )
    }

    suspend fun exportJson(): String = json.encodeToString(buildBundle())

    suspend fun exportCsv(): String = buildString {
        appendLine("date,time_utc,exercise_id,exercise_name,rep_bucket,iso_week,muscles")
        for (s in setLogRepo.all()) {
            append(s.localDate); append(',')
            append(s.timestampUtcMillis); append(',')
            append(csv(s.exerciseId)); append(',')
            append(csv(s.exerciseName)); append(',')
            append(s.repBucket.name); append(',')
            append(s.isoWeekKey); append(',')
            append(csv(s.muscleSnapshot.joinToString("|") { it.name }))
            append('\n')
        }
    }

    suspend fun importJson(content: String): ImportResult {
        val bundle = runCatching { json.decodeFromString<ExportBundle>(content) }
            .getOrElse { return ImportResult.Failure("Invalid JSON: ${it.message}") }

        val exercises = bundle.exercises.map { it.toEntity() }
        val targets = bundle.muscleTargets.map { it.toEntity() }
        val templates = bundle.templates.map { it.toEntity() }
        val sets = bundle.sets.map { it.toEntity() }

        // Replace strategy: full restore
        muscleTargetRepo.upsertAll(targets)
        exercises.forEach { exerciseRepo.upsert(it) }
        templates.forEach { templateRepo.upsert(it) }
        setLogRepo.replaceAll(sets)

        return ImportResult.Success(
            exercises = exercises.size,
            templates = templates.size,
            sets = sets.size,
            targets = targets.size
        )
    }

    private fun csv(s: String): String {
        if (s.any { it == ',' || it == '"' || it == '\n' }) {
            return "\"" + s.replace("\"", "\"\"") + "\""
        }
        return s
    }

    sealed class ImportResult {
        data class Success(
            val exercises: Int,
            val templates: Int,
            val sets: Int,
            val targets: Int
        ) : ImportResult()
        data class Failure(val message: String) : ImportResult()
    }
}

private fun ExerciseEntity.toExported() = ExportedExercise(
    id, name, location.name, muscles.map { it.name }, archived, isCustom
)

private fun ExportedExercise.toEntity() = ExerciseEntity(
    id = id,
    name = name,
    location = Location.fromName(location) ?: Location.BOTH,
    muscles = muscles.mapNotNull { Muscle.fromName(it) },
    archived = archived,
    isCustom = isCustom
)

private fun MuscleTargetEntity.toExported() = ExportedMuscleTarget(
    muscleId, defaultTarget, focusTarget, isFocus
)

private fun ExportedMuscleTarget.toEntity() = MuscleTargetEntity(
    muscleId, defaultTarget, focusTarget, isFocus
)

private fun TemplateEntity.toExported() = ExportedTemplate(id, name, exerciseIds)

private fun ExportedTemplate.toEntity() = TemplateEntity(id, name, exerciseIds)

private fun SetLogEntity.toExported() = ExportedSet(
    id, timestampUtcMillis, localDate, isoWeekKey, exerciseId, exerciseName,
    repBucket.name, muscleSnapshot.map { it.name }
)

private fun ExportedSet.toEntity() = SetLogEntity(
    id = id,
    timestampUtcMillis = timestampUtcMillis,
    localDate = localDate,
    isoWeekKey = isoWeekKey,
    exerciseId = exerciseId,
    exerciseName = exerciseName,
    repBucket = RepBucket.fromName(repBucket) ?: RepBucket.R_9_12,
    muscleSnapshot = muscleSnapshot.mapNotNull { Muscle.fromName(it) }
)
