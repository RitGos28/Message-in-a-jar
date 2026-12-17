package com.ritwikg.messageinajar.time

import org.junit.Assert.assertEquals
import org.junit.Test
import java.time.LocalDate

class BadgesTest {
    private val start = LocalDate.parse("2026-01-05")

    @Test fun nothingWithoutNotes() = assertEquals(emptySet<Badge>(), Badge.earned(emptyList(), start))

    @Test fun countsNotesAndTheLongestStreak() {
        val days = (0L..3L).map { start.plusWeeks(it) } + List(6) { start } + start.plusWeeks(20)
        assertEquals(
            setOf(Badge.FIRST_NOTE, Badge.TEN_NOTES, Badge.FOUR_WEEKS),
            Badge.earned(days, LocalDate.parse("2026-06-01")),
        )
    }

    @Test fun openedJarFromDecember21() {
        assertEquals(setOf(Badge.FIRST_NOTE), Badge.earned(listOf(start), LocalDate.parse("2026-12-20")))
        assertEquals(setOf(Badge.FIRST_NOTE, Badge.OPENED_JAR), Badge.earned(listOf(start), LocalDate.parse("2026-12-21")))
    }
}
