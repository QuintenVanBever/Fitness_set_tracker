package com.gymtracker.domain

enum class Location(val displayName: String) {
    HOME("Home"),
    GYM("Gym"),
    BOTH("Both");

    companion object {
        fun fromName(name: String): Location? = entries.firstOrNull { it.name == name }
    }
}
