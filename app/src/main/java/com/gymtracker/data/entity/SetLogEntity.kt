package com.gymtracker.data.entity

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey
import com.gymtracker.domain.Muscle
import com.gymtracker.domain.RepBucket

@Entity(
    tableName = "set_logs",
    indices = [
        Index("isoWeekKey"),
        Index("localDate"),
        Index("exerciseId")
    ]
)
data class SetLogEntity(
    @PrimaryKey val id: String,
    val timestampUtcMillis: Long,
    /** ISO local date string yyyy-MM-dd. */
    val localDate: String,
    /** ISO week key e.g. 2026-W17. */
    val isoWeekKey: String,
    val exerciseId: String,
    val exerciseName: String,
    val repBucket: RepBucket,
    /** Frozen at log time per NFR-6. */
    val muscleSnapshot: List<Muscle>
)
