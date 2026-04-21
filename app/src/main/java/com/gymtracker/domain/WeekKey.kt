package com.gymtracker.domain

import java.time.DayOfWeek
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId
import java.time.temporal.IsoFields
import java.time.temporal.WeekFields
import java.util.Locale

/**
 * Week buckets are ISO 8601 week-based, Monday as first day.
 * Format: "yyyy-Www" e.g. "2026-W17".
 */
object WeekKey {

    fun of(localDate: LocalDate): String {
        val weekYear = localDate.get(IsoFields.WEEK_BASED_YEAR)
        val weekOfYear = localDate.get(IsoFields.WEEK_OF_WEEK_BASED_YEAR)
        return String.format(Locale.US, "%04d-W%02d", weekYear, weekOfYear)
    }

    fun ofInstant(instant: Instant, zone: ZoneId = ZoneId.systemDefault()): String =
        of(instant.atZone(zone).toLocalDate())

    fun mondayOf(weekKey: String, zone: ZoneId = ZoneId.systemDefault()): LocalDate {
        require(weekKey.matches(Regex("""\d{4}-W\d{2}"""))) { "bad week key: $weekKey" }
        val year = weekKey.substring(0, 4).toInt()
        val week = weekKey.substring(6).toInt()
        // ISO week-year + week number → Monday of that week.
        val wf = WeekFields.ISO
        return LocalDate.now(zone)
            .withYear(year)
            .with(wf.weekBasedYear(), year.toLong())
            .with(wf.weekOfWeekBasedYear(), week.toLong())
            .with(DayOfWeek.MONDAY)
    }

    fun current(zone: ZoneId = ZoneId.systemDefault()): String =
        of(LocalDate.now(zone))

    /** Return the previous N week keys (oldest first), excluding the given week. */
    fun previous(weekKey: String, count: Int, zone: ZoneId = ZoneId.systemDefault()): List<String> {
        val monday = mondayOf(weekKey, zone)
        return (count downTo 1).map { offset ->
            of(monday.minusWeeks(offset.toLong()))
        }
    }

    /** Last `count` week keys including current, oldest first. */
    fun lastN(count: Int, zone: ZoneId = ZoneId.systemDefault()): List<String> {
        val today = LocalDate.now(zone)
        return (count - 1 downTo 0).map { offset ->
            of(today.minusWeeks(offset.toLong()))
        }
    }
}
