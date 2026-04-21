package com.gymtracker.domain

enum class RepBucket(val label: String) {
    R_6_8("6-8"),
    R_9_12("9-12"),
    R_13_15("13-15"),
    R_15_PLUS("15+");

    companion object {
        fun fromName(name: String): RepBucket? = entries.firstOrNull { it.name == name }
    }
}
