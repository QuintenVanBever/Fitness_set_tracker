package com.gymtracker.data.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "muscle_targets")
data class MuscleTargetEntity(
    /** Stored as Muscle.name */
    @PrimaryKey val muscleId: String,
    val defaultTarget: Int,
    val focusTarget: Int,
    val isFocus: Boolean
)
