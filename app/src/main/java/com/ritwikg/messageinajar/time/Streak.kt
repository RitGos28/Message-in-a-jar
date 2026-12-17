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

    /** The longest run of weeks there has ever been. */
    fun longest(days: Collection<LocalDate>): Int {
        var best = 0
        var run = 0
        var previous: LocalDate? = null
        for (week in days.map(::monday).distinct().sorted()) {
            run = if (previous?.plusWeeks(1) == week) run + 1 else 1
            best = maxOf(best, run)
            previous = week
        }
        return best
    }

    private fun monday(day: LocalDate) = day.with(TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY))
}
