package com.ritwikg.messageinajar.time

import java.time.DayOfWeek
import java.time.LocalDate
import java.time.temporal.TemporalAdjusters

/** Weeks in a row (Monday to Sunday) with at least one note. */
object Streak {
    /** The current week counts once it has a note, and doesn't break the streak before it ends. */
    fun weeks(days: Collection<LocalDate>, today: LocalDate): Int {
        val written = days.mapTo(HashSet()) { monday(it) }
        var week = monday(today)
        if (week !in written) week = week.minusWeeks(1)
        var count = 0
        while (week in written) {
            count++
            week = week.minusWeeks(1)
        }
        return count
    }

    private fun monday(day: LocalDate) = day.with(TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY))
}
