package com.gymtracker.data.db

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.TypeConverters
import com.gymtracker.data.db.dao.ExerciseDao
import com.gymtracker.data.db.dao.MuscleTargetDao
import com.gymtracker.data.db.dao.SetLogDao
import com.gymtracker.data.db.dao.TemplateDao
import com.gymtracker.data.entity.ExerciseEntity
import com.gymtracker.data.entity.MuscleTargetEntity
import com.gymtracker.data.entity.SetLogEntity
import com.gymtracker.data.entity.TemplateEntity

@Database(
    entities = [
        ExerciseEntity::class,
        SetLogEntity::class,
        MuscleTargetEntity::class,
        TemplateEntity::class
    ],
    version = 1,
    exportSchema = true
)
@TypeConverters(Converters::class)
abstract class AppDatabase : RoomDatabase() {
    abstract fun exerciseDao(): ExerciseDao
    abstract fun setLogDao(): SetLogDao
    abstract fun muscleTargetDao(): MuscleTargetDao
    abstract fun templateDao(): TemplateDao

    companion object {
        @Volatile private var INSTANCE: AppDatabase? = null

        fun get(context: Context): AppDatabase =
            INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "gym_tracker.db"
                ).build().also { INSTANCE = it }
            }
    }
}
