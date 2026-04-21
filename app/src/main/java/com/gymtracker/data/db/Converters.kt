package com.gymtracker.data.db

import androidx.room.TypeConverter
import com.gymtracker.domain.Location
import com.gymtracker.domain.Muscle
import com.gymtracker.domain.RepBucket

class Converters {

    @TypeConverter
    fun muscleListToString(list: List<Muscle>): String =
        list.joinToString(",") { it.name }

    @TypeConverter
    fun stringToMuscleList(value: String): List<Muscle> =
        if (value.isBlank()) emptyList()
        else value.split(",").mapNotNull { Muscle.fromName(it.trim()) }

    @TypeConverter
    fun stringIdListToString(list: List<String>): String =
        list.joinToString(",")

    @TypeConverter
    fun stringToStringIdList(value: String): List<String> =
        if (value.isBlank()) emptyList() else value.split(",")

    @TypeConverter
    fun locationToString(loc: Location): String = loc.name

    @TypeConverter
    fun stringToLocation(value: String): Location =
        Location.fromName(value) ?: Location.BOTH

    @TypeConverter
    fun repBucketToString(b: RepBucket): String = b.name

    @TypeConverter
    fun stringToRepBucket(value: String): RepBucket =
        RepBucket.fromName(value) ?: RepBucket.R_9_12
}
