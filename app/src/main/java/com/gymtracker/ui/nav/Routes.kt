package com.gymtracker.ui.nav

object Routes {
    const val HOME = "home"
    const val LOG_SET = "log_set"
    const val HISTORY = "history"
    const val DAY_DETAIL = "day_detail/{date}"
    fun dayDetail(date: String) = "day_detail/$date"
    const val LIBRARY = "library"
    const val EXERCISE_EDIT = "exercise_edit?id={id}"
    fun exerciseEdit(id: String? = null) = "exercise_edit?id=${id ?: ""}"
    const val TEMPLATES = "templates"
    const val TEMPLATE_EDIT = "template_edit?id={id}"
    fun templateEdit(id: String? = null) = "template_edit?id=${id ?: ""}"
    const val TEMPLATE_RUNNER = "template_runner/{id}"
    fun templateRunner(id: String) = "template_runner/$id"
    const val SETTINGS = "settings"
}
