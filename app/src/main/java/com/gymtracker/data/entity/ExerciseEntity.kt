package com.gymtracker.data.entity

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.gymtracker.domain.Location
import com.gymtracker.domain.Muscle

@Entity(tableName = "exercises")
data class ExerciseEntity(
    @PrimaryKey val id: String,
    val name: String,
    val location: Location,
    val muscles: List<Muscle>,
    val archived: Boolean = false,
    val isCustom: Boolean = false
)
