package com.gymtracker.domain

enum class Muscle(val displayName: String) {
    CHEST("Chest"),
    LATS("Lats"),
    UPPER_BACK("Upper Back"),
    FRONT_DELTS("Front Delts"),
    SIDE_DELTS("Side Delts"),
    REAR_DELTS("Rear Delts"),
    BICEPS("Biceps"),
    TRICEPS("Triceps"),
    QUADS("Quads"),
    HAMSTRINGS("Hamstrings"),
    GLUTES("Glutes"),
    CALVES("Calves"),
    CORE("Core");

    companion object {
        fun fromName(name: String): Muscle? = entries.firstOrNull { it.name == name }
    }
}
