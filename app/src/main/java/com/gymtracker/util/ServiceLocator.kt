package com.gymtracker.util

import android.content.Context
import com.gymtracker.data.db.AppDatabase
import com.gymtracker.data.export.ExportManager
import com.gymtracker.data.repo.ExerciseRepository
import com.gymtracker.data.repo.MuscleTargetRepository
import com.gymtracker.data.repo.SetLogRepository
import com.gymtracker.data.repo.TemplateRepository

/** Manual DI per spec (Hilt is overkill for a single-user app). */
object ServiceLocator {

    @Volatile private var initialized = false
    private lateinit var db: AppDatabase

    lateinit var exerciseRepo: ExerciseRepository private set
    lateinit var setLogRepo: SetLogRepository private set
    lateinit var muscleTargetRepo: MuscleTargetRepository private set
    lateinit var templateRepo: TemplateRepository private set
    lateinit var exportManager: ExportManager private set

    fun init(context: Context) {
        if (initialized) return
        synchronized(this) {
            if (initialized) return
            db = AppDatabase.get(context)
            exerciseRepo = ExerciseRepository(db.exerciseDao())
            setLogRepo = SetLogRepository(db.setLogDao())
            muscleTargetRepo = MuscleTargetRepository(db.muscleTargetDao())
            templateRepo = TemplateRepository(db.templateDao())
            exportManager = ExportManager(
                exerciseRepo = exerciseRepo,
                setLogRepo = setLogRepo,
                muscleTargetRepo = muscleTargetRepo,
                templateRepo = templateRepo
            )
            initialized = true
        }
    }
}
