package com.gymtracker.data.db.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.gymtracker.data.entity.MuscleTargetEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface MuscleTargetDao {

    @Query("SELECT * FROM muscle_targets")
    fun observeAll(): Flow<List<MuscleTargetEntity>>

    @Query("SELECT * FROM muscle_targets")
    suspend fun all(): List<MuscleTargetEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(target: MuscleTargetEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertAll(targets: List<MuscleTargetEntity>)

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertAllIfMissing(targets: List<MuscleTargetEntity>)

    @Query("DELETE FROM muscle_targets")
    suspend fun deleteAll()

    @Query("SELECT COUNT(*) FROM muscle_targets")
    suspend fun count(): Int
}
