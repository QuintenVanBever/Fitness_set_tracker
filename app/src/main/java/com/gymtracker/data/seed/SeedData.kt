package com.gymtracker.data.seed

import com.gymtracker.data.entity.ExerciseEntity
import com.gymtracker.data.entity.MuscleTargetEntity
import com.gymtracker.domain.Location
import com.gymtracker.domain.Muscle
import com.gymtracker.domain.Muscle.*

/**
 * Seed values from the v1 spec (sections 3 and 4).
 * IDs are stable strings so first-run + re-seed don't duplicate.
 */
object SeedData {

    fun defaultTargets(): List<MuscleTargetEntity> = listOf(
        target(CHEST,        10, 14),
        target(LATS,         10, 14),
        target(UPPER_BACK,   10, 14),
        target(FRONT_DELTS,   6, 10),
        target(SIDE_DELTS,   10, 14),
        target(REAR_DELTS,    8, 12),
        target(BICEPS,        8, 12),
        target(TRICEPS,       8, 12),
        target(QUADS,        10, 14),
        target(HAMSTRINGS,    8, 12),
        target(GLUTES,        8, 12),
        target(CALVES,        8, 14),
        target(CORE,          6, 10)
    )

    private fun target(m: Muscle, def: Int, focus: Int) = MuscleTargetEntity(
        muscleId = m.name,
        defaultTarget = def,
        focusTarget = focus,
        isFocus = false
    )

    fun defaultExercises(): List<ExerciseEntity> = home() + gym()

    private fun ex(id: String, name: String, loc: Location, muscles: List<Muscle>) =
        ExerciseEntity(
            id = "seed_$id",
            name = name,
            location = loc,
            muscles = muscles,
            archived = false,
            isCustom = false
        )

    private fun home(): List<ExerciseEntity> = listOf(
        ex("pushup", "Push-up", Location.HOME, listOf(CHEST, TRICEPS, FRONT_DELTS, CORE)),
        ex("decline_pushup", "Decline push-up", Location.HOME, listOf(CHEST, FRONT_DELTS, TRICEPS)),
        ex("diamond_pushup", "Diamond push-up", Location.HOME, listOf(TRICEPS, CHEST, FRONT_DELTS)),
        ex("pike_pushup", "Pike push-up", Location.HOME, listOf(FRONT_DELTS, SIDE_DELTS, TRICEPS)),
        ex("pullup", "Pull-up", Location.HOME, listOf(LATS, BICEPS, UPPER_BACK)),
        ex("chinup", "Chin-up", Location.HOME, listOf(BICEPS, LATS, UPPER_BACK)),
        ex("inverted_row", "Inverted row", Location.HOME, listOf(UPPER_BACK, LATS, BICEPS, REAR_DELTS)),
        ex("band_row", "Band row", Location.HOME, listOf(UPPER_BACK, LATS, BICEPS, REAR_DELTS)),
        ex("band_face_pull", "Band face pull", Location.HOME, listOf(REAR_DELTS, UPPER_BACK)),
        ex("band_lat_raise", "Band lateral raise", Location.HOME, listOf(SIDE_DELTS)),
        ex("band_front_raise", "Band front raise", Location.HOME, listOf(FRONT_DELTS)),
        ex("band_pull_apart", "Band pull-apart", Location.HOME, listOf(REAR_DELTS, UPPER_BACK)),
        ex("band_curl", "Band curl", Location.HOME, listOf(BICEPS)),
        ex("band_overhead_tri", "Band overhead triceps extension", Location.HOME, listOf(TRICEPS)),
        ex("db_curl", "Dumbbell curl", Location.HOME, listOf(BICEPS)),
        ex("db_shoulder_press", "Dumbbell shoulder press", Location.HOME, listOf(FRONT_DELTS, SIDE_DELTS, TRICEPS)),
        ex("db_lat_raise", "Dumbbell lateral raise", Location.HOME, listOf(SIDE_DELTS)),
        ex("db_row", "Dumbbell row (one-arm)", Location.HOME, listOf(LATS, UPPER_BACK, BICEPS, REAR_DELTS)),
        ex("bw_squat", "Bodyweight squat", Location.HOME, listOf(QUADS, GLUTES)),
        ex("bulgarian_split", "Bulgarian split squat", Location.HOME, listOf(QUADS, GLUTES, HAMSTRINGS)),
        ex("reverse_lunge", "Reverse lunge", Location.HOME, listOf(QUADS, GLUTES, HAMSTRINGS)),
        ex("pistol_squat", "Pistol squat", Location.HOME, listOf(QUADS, GLUTES)),
        ex("band_rdl", "Band Romanian deadlift", Location.HOME, listOf(HAMSTRINGS, GLUTES)),
        ex("glute_bridge", "Glute bridge", Location.HOME, listOf(GLUTES, HAMSTRINGS)),
        ex("sl_glute_bridge", "Single-leg glute bridge", Location.HOME, listOf(GLUTES, HAMSTRINGS)),
        ex("standing_calf_raise_home", "Standing calf raise", Location.HOME, listOf(CALVES)),
        ex("sl_calf_raise", "Single-leg calf raise", Location.HOME, listOf(CALVES)),
        ex("hanging_knee_raise", "Hanging knee raise", Location.HOME, listOf(CORE)),
        ex("hanging_leg_raise", "Hanging leg raise", Location.HOME, listOf(CORE)),
        ex("plank", "Plank", Location.HOME, listOf(CORE)),
        ex("side_plank", "Side plank", Location.HOME, listOf(CORE)),
        ex("dead_bug", "Dead bug", Location.HOME, listOf(CORE)),
        ex("hollow_hold", "Hollow hold", Location.HOME, listOf(CORE)),
        ex("l_sit", "L-sit", Location.HOME, listOf(CORE, FRONT_DELTS)),
        ex("skipping_rope", "Skipping rope", Location.HOME, listOf(CALVES))
    )

    private fun gym(): List<ExerciseEntity> = listOf(
        ex("bench_press", "Barbell bench press", Location.GYM, listOf(CHEST, TRICEPS, FRONT_DELTS)),
        ex("incline_db_press", "Incline dumbbell press", Location.GYM, listOf(CHEST, FRONT_DELTS, TRICEPS)),
        ex("cable_fly", "Cable fly", Location.GYM, listOf(CHEST)),
        ex("barbell_row", "Barbell row", Location.GYM, listOf(UPPER_BACK, LATS, BICEPS, REAR_DELTS)),
        ex("lat_pulldown", "Lat pulldown", Location.GYM, listOf(LATS, BICEPS, UPPER_BACK)),
        ex("seated_cable_row", "Seated cable row", Location.GYM, listOf(UPPER_BACK, LATS, BICEPS)),
        ex("t_bar_row", "T-bar row", Location.GYM, listOf(UPPER_BACK, LATS, BICEPS)),
        ex("ohp", "Overhead press (barbell)", Location.GYM, listOf(FRONT_DELTS, SIDE_DELTS, TRICEPS)),
        ex("cable_lat_raise", "Cable lateral raise", Location.GYM, listOf(SIDE_DELTS)),
        ex("reverse_pec_deck", "Reverse pec deck", Location.GYM, listOf(REAR_DELTS, UPPER_BACK)),
        ex("cable_face_pull", "Cable face pull", Location.GYM, listOf(REAR_DELTS, UPPER_BACK)),
        ex("barbell_curl", "Barbell curl", Location.GYM, listOf(BICEPS)),
        ex("preacher_curl", "Preacher curl", Location.GYM, listOf(BICEPS)),
        ex("hammer_curl", "Hammer curl", Location.GYM, listOf(BICEPS)),
        ex("triceps_pushdown", "Cable triceps pushdown", Location.GYM, listOf(TRICEPS)),
        ex("skull_crusher", "Skull crusher", Location.GYM, listOf(TRICEPS)),
        ex("close_grip_bench", "Close-grip bench", Location.GYM, listOf(TRICEPS, CHEST, FRONT_DELTS)),
        ex("back_squat", "Back squat", Location.GYM, listOf(QUADS, GLUTES, HAMSTRINGS)),
        ex("front_squat", "Front squat", Location.GYM, listOf(QUADS, GLUTES, CORE)),
        ex("leg_press", "Leg press", Location.GYM, listOf(QUADS, GLUTES, HAMSTRINGS)),
        ex("leg_extension", "Leg extension", Location.GYM, listOf(QUADS)),
        ex("rdl", "Romanian deadlift", Location.GYM, listOf(HAMSTRINGS, GLUTES)),
        ex("leg_curl", "Leg curl", Location.GYM, listOf(HAMSTRINGS)),
        ex("hip_thrust", "Hip thrust", Location.GYM, listOf(GLUTES, HAMSTRINGS)),
        ex("standing_calf_raise_machine", "Standing calf raise (machine)", Location.GYM, listOf(CALVES)),
        ex("seated_calf_raise", "Seated calf raise", Location.GYM, listOf(CALVES)),
        ex("cable_crunch", "Cable crunch", Location.GYM, listOf(CORE)),
        ex("ab_wheel", "Ab wheel rollout", Location.GYM, listOf(CORE))
    )
}
