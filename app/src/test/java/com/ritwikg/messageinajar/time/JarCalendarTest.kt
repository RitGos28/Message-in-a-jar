package com.ritwikg.messageinajar.time

import java.time.LocalDate
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class JarCalendarTest {
    private fun d(y: Int, m: Int, day: Int) = LocalDate.of(y, m, day)

    @Test
    fun opensDec21() {
        assertEquals(d(2026, 12, 21), JarCalendar.opensOn(2026))
    }

    @Test
    fun openedJarStaysOpenForever() {
        val opens = JarCalendar.opensOn(2026)
        assertFalse(JarCalendar.isOpen(opens, d(2026, 12, 20)))
        assertTrue(JarCalendar.isOpen(opens, d(2026, 12, 21)))
        assertTrue(JarCalendar.isOpen(opens, d(2027, 1, 1)))
        assertTrue(JarCalendar.isOpen(opens, d(2040, 6, 1)))
    }

    @Test
    fun dec20IsSealed() {
        assertFalse(JarCalendar.isOpen(d(2026, 12, 20)))
        assertEquals(1L, JarCalendar.daysUntilOpen(d(2026, 12, 20)))
    }

    @Test
    fun dec21IsOpen() {
        assertTrue(JarCalendar.isOpen(d(2026, 12, 21)))
        assertEquals(0L, JarCalendar.daysUntilOpen(d(2026, 12, 21)))
    }

    @Test
    fun dec31IsOpen() {
        assertTrue(JarCalendar.isOpen(d(2026, 12, 31)))
        assertEquals(0L, JarCalendar.daysUntilOpen(d(2026, 12, 31)))
    }

    @Test
    fun newYearsJarIsSealedOnJan1() {
        assertFalse(JarCalendar.isOpen(d(2027, 1, 1)))
        assertEquals(354L, JarCalendar.daysUntilOpen(d(2027, 1, 1)))
        assertEquals(1, JarCalendar.dayOfYear(d(2027, 1, 1)))
    }

    @Test
    fun leapYear() {
        assertEquals(355L, JarCalendar.daysUntilOpen(d(2028, 1, 1)))
        assertEquals(60, JarCalendar.dayOfYear(d(2028, 2, 29)))
        assertEquals(61, JarCalendar.dayOfYear(d(2028, 3, 1)))
        assertEquals(356, JarCalendar.dayOfYear(d(2028, 12, 21)))
        assertEquals(366, JarCalendar.dayOfYear(d(2028, 12, 31)))
        assertTrue(JarCalendar.isOpen(d(2028, 12, 21)))
    }

    @Test
    fun nonLeapYear() {
        assertEquals(60, JarCalendar.dayOfYear(d(2026, 3, 1)))
        assertEquals(355, JarCalendar.dayOfYear(d(2026, 12, 21)))
        assertEquals(365, JarCalendar.dayOfYear(d(2026, 12, 31)))
    }

    @Test
    fun daysUntilOpenMidYear() {
        assertEquals(10L, JarCalendar.daysUntilOpen(d(2026, 12, 11)))
        assertEquals(1, JarCalendar.dayOfYear(d(2026, 1, 1)))
    }
}
