package com.gymtracker.data.db.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.gymtracker.data.entity.SetLogEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface SetLogDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(log: SetLogEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(logs: List<SetLogEntity>)

    @Update
    suspend fun update(log: SetLogEntity)

    @Delete
    suspend fun delete(log: SetLogEntity)

    @Query("SELECT * FROM set_logs WHERE id = :id")
    suspend fun getById(id: String): SetLogEntity?

    @Query("SELECT * FROM set_logs WHERE isoWeekKey = :week ORDER BY timestampUtcMillis DESC")
    fun observeByWeek(week: String): Flow<List<SetLogEntity>>

    @Query("SELECT * FROM set_logs WHERE isoWeekKey = :week ORDER BY timestampUtcMillis DESC")
    suspend fun getByWeek(week: String): List<SetLogEntity>

    @Query("SELECT * FROM set_logs WHERE localDate = :localDate ORDER BY timestampUtcMillis DESC")
    fun observeByDate(localDate: String): Flow<List<SetLogEntity>>

    @Query("SELECT DISTINCT localDate FROM set_logs WHERE localDate >= :start AND localDate <= :end")
    suspend fun datesWithLogs(start: String, end: String): List<String>

    @Query("SELECT DISTINCT localDate FROM set_logs WHERE localDate >= :start AND localDate <= :end")
    fun observeDatesWithLogs(start: String, end: String): Flow<List<String>>

    @Query("SELECT * FROM set_logs ORDER BY timestampUtcMillis DESC LIMIT :limit")
    fun observeRecent(limit: Int): Flow<List<SetLogEntity>>

    @Query("SELECT * FROM set_logs ORDER BY timestampUtcMillis DESC LIMIT 1")
    suspend fun mostRecent(): SetLogEntity?

    @Query("SELECT * FROM set_logs ORDER BY timestampUtcMillis DESC")
    suspend fun all(): List<SetLogEntity>

    @Query("DELETE FROM set_logs")
    suspend fun deleteAll()

    @Query("SELECT COUNT(*) FROM set_logs WHERE localDate = :localDate")
    fun observeCountForDate(localDate: String): Flow<Int>
}
