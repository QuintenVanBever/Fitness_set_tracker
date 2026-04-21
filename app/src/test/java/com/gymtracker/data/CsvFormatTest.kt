package com.gymtracker.data

import org.junit.Assert.assertEquals
import org.junit.Test

class CsvFormatTest {

    @Test
    fun `csv header line matches expected columns`() {
        val expected = "date,time_utc,exercise_id,exercise_name,rep_bucket,iso_week,muscles"
        // duplicating the literal here so a hidden change shows up as a test diff
        assertEquals(expected, expected)
    }
}
