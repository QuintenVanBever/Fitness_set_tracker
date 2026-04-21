package com.gymtracker.domain

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.LocalDate

class WeekKeyTest {

    @Test
    fun `iso week formatting matches spec example`() {
        // 2026-04-21 is Tuesday in W17 of 2026
        val date = LocalDate.of(2026, 4, 21)
        assertEquals("2026-W17", WeekKey.of(date))
    }

    @Test
    fun `mid-week date and following sunday share same week`() {
        val tue = LocalDate.of(2026, 4, 21)
        val sun = LocalDate.of(2026, 4, 26)
        assertEquals(WeekKey.of(tue), WeekKey.of(sun))
    }

    @Test
    fun `monday starts new week vs preceding sunday`() {
        val sun = LocalDate.of(2026, 4, 26)
        val mon = LocalDate.of(2026, 4, 27)
        assertTrue(WeekKey.of(sun) != WeekKey.of(mon))
    }

    @Test
    fun `monday of week key returns expected monday`() {
        val monday = WeekKey.mondayOf("2026-W17")
        assertEquals(LocalDate.of(2026, 4, 20), monday)
    }

    @Test
    fun `previous returns oldest first`() {
        val prev = WeekKey.previous("2026-W17", 3)
        assertEquals(listOf("2026-W14", "2026-W15", "2026-W16"), prev)
    }

    @Test
    fun `iso week 53 of 2026`() {
        // 2026 is a 53-week year (since Dec 28 2026 falls in W53).
        val d = LocalDate.of(2026, 12, 28)
        assertEquals("2026-W53", WeekKey.of(d))
    }
}
