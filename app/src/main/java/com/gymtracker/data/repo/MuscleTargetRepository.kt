package com.gymtracker.data.repo

import com.gymtracker.data.db.dao.MuscleTargetDao
import com.gymtracker.data.entity.MuscleTargetEntity
import com.gymtracker.data.seed.SeedData
import com.gymtracker.domain.Muscle
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class MuscleTargetRepository(private val dao: MuscleTargetDao) {

    fun observeAll(): Flow<List<MuscleTargetEntity>> = dao.observeAll()

    /** Map of muscle → effective target (focus or default). */
    fun observeEffectiveTargets(): Flow<Map<Muscle, Int>> =
        dao.observeAll().map { list ->
            list.mapNotNull { t ->
                val m = Muscle.fromName(t.muscleId) ?: return@mapNotNull null
                m to if (t.isFocus) t.focusTarget else t.defaultTarget
            }.toMap()
        }

    fun observeFocusFlags(): Flow<Map<Muscle, Boolean>> =
        dao.observeAll().map { list ->
            list.mapNotNull { t ->
                val m = Muscle.fromName(t.muscleId) ?: return@mapNotNull null
                m to t.isFocus
            }.toMap()
        }

    suspend fun all(): List<MuscleTargetEntity> = dao.all()

    suspend fun upsert(target: MuscleTargetEntity) = dao.upsert(target)

    suspend fun upsertAll(targets: List<MuscleTargetEntity>) = dao.upsertAll(targets)

    suspend fun resetToDefaults() {
        dao.upsertAll(SeedData.defaultTargets())
    }
}
