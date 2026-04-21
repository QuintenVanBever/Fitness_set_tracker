package com.gymtracker.data.repo

import com.gymtracker.data.db.dao.SetLogDao
import com.gymtracker.data.entity.ExerciseEntity
import com.gymtracker.data.entity.SetLogEntity
import com.gymtracker.domain.RepBucket
import com.gymtracker.domain.WeekKey
import kotlinx.coroutines.flow.Flow
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId
import java.util.UUID

class SetLogRepository(private val dao: SetLogDao) {

    suspend fun logSet(
        exercise: ExerciseEntity,
        bucket: RepBucket,
        clock: () -> Instant = Instant::now,
        zone: ZoneId = ZoneId.systemDefault()
    ): SetLogEntity {
        val now = clock()
        val zoned = now.atZone(zone)
        val date = zoned.toLocalDate()
        val log = SetLogEntity(
            id = UUID.randomUUID().toString(),
            timestampUtcMillis = now.toEpochMilli(),
            localDate = date.toString(),
            isoWeekKey = WeekKey.of(date),
            exerciseId = exercise.id,
            exerciseName = exercise.name,
            repBucket = bucket,
            muscleSnapshot = exercise.muscles
        )
        dao.insert(log)
        return log
    }

    fun observeWeek(weekKey: String): Flow<List<SetLogEntity>> =
        dao.observeByWeek(weekKey)

    suspend fun getWeek(weekKey: String): List<SetLogEntity> = dao.getByWeek(weekKey)

    fun observeDay(localDate: LocalDate): Flow<List<SetLogEntity>> =
        dao.observeByDate(localDate.toString())

    fun observeRecent(limit: Int = 10): Flow<List<SetLogEntity>> =
        dao.observeRecent(limit)

    fun observeCountForDate(localDate: LocalDate): Flow<Int> =
        dao.observeCountForDate(localDate.toString())

    suspend fun mostRecent(): SetLogEntity? = dao.mostRecent()

    suspend fun datesWithLogs(start: LocalDate, end: LocalDate): List<LocalDate> =
        dao.datesWithLogs(start.toString(), end.toString()).map(LocalDate::parse)

    fun observeDatesWithLogs(start: LocalDate, end: LocalDate): Flow<List<LocalDate>> =
        kotlinx.coroutines.flow.flow {
            // simple bridge: turn the raw flow into LocalDate list
            dao.observeDatesWithLogs(start.toString(), end.toString())
                .collect { list -> emit(list.map(LocalDate::parse)) }
        }

    suspend fun update(log: SetLogEntity) = dao.update(log)

    suspend fun delete(log: SetLogEntity) = dao.delete(log)

    suspend fun all(): List<SetLogEntity> = dao.all()

    suspend fun replaceAll(logs: List<SetLogEntity>) {
        dao.deleteAll()
        if (logs.isNotEmpty()) dao.insertAll(logs)
    }
}
