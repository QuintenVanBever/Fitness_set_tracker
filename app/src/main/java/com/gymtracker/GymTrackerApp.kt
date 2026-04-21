package com.gymtracker

import android.app.Application
import com.gymtracker.data.seed.SeedData
import com.gymtracker.util.ServiceLocator
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch

class GymTrackerApp : Application() {

    private val appScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    override fun onCreate() {
        super.onCreate()
        ServiceLocator.init(this)
        appScope.launch { seedIfNeeded() }
    }

    private suspend fun seedIfNeeded() {
        with(ServiceLocator) {
            if (muscleTargetRepo.all().isEmpty()) {
                muscleTargetRepo.upsertAll(SeedData.defaultTargets())
            }
            // INSERT OR IGNORE — preserves user edits on previously seeded rows.
            exerciseRepo.insertSeedsIfMissing(SeedData.defaultExercises())
        }
    }
}
