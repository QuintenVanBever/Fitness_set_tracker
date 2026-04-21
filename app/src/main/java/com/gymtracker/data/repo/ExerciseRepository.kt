package com.gymtracker.data.repo

import com.gymtracker.data.db.dao.ExerciseDao
import com.gymtracker.data.entity.ExerciseEntity
import com.gymtracker.domain.Location
import com.gymtracker.domain.Muscle
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import java.util.UUID

class ExerciseRepository(private val dao: ExerciseDao) {

    fun observeActive(): Flow<List<ExerciseEntity>> = dao.observeActive()

    fun observeAll(): Flow<List<ExerciseEntity>> = dao.observeAll()

    fun observeFiltered(location: Location?, muscle: Muscle?): Flow<List<ExerciseEntity>> =
        dao.observeActive().map { list ->
            list.filter { ex ->
                (location == null || location == Location.BOTH ||
                    ex.location == location || ex.location == Location.BOTH) &&
                (muscle == null || ex.muscles.contains(muscle))
            }
        }

    suspend fun getById(id: String): ExerciseEntity? = dao.getById(id)

    suspend fun getByIds(ids: List<String>): List<ExerciseEntity> {
        if (ids.isEmpty()) return emptyList()
        val byId = dao.getByIds(ids).associateBy { it.id }
        return ids.mapNotNull { byId[it] }
    }

    suspend fun upsert(exercise: ExerciseEntity) = dao.upsert(exercise)

    suspend fun create(name: String, location: Location, muscles: List<Muscle>): ExerciseEntity {
        val e = ExerciseEntity(
            id = "user_${UUID.randomUUID()}",
            name = name.trim(),
            location = location,
            muscles = muscles,
            archived = false,
            isCustom = true
        )
        dao.upsert(e)
        return e
    }

    suspend fun setArchived(id: String, archived: Boolean) = dao.setArchived(id, archived)

    suspend fun insertSeedsIfMissing(seeds: List<ExerciseEntity>) =
        dao.insertAllIfMissing(seeds)
}
