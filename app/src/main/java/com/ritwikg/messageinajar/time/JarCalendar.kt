package com.ritwikg.messageinajar.time

import java.time.LocalDate
import java.time.temporal.ChronoUnit

object JarCalendar {
    fun opensOn(year: Int): LocalDate = LocalDate.of(year, 12, 21)

    /** This year's jar is open from Dec 21. */
    fun isOpen(today: LocalDate): Boolean = isOpen(opensOn(today.year), today)

    /** A jar never locks again once it has opened. */
    fun isOpen(opensOn: LocalDate, today: LocalDate): Boolean = !today.isBefore(opensOn)

    fun daysUntilOpen(today: LocalDate): Long =
        if (isOpen(today)) 0 else ChronoUnit.DAYS.between(today, opensOn(today.year))

    fun dayOfYear(today: LocalDate): Int = today.dayOfYear
}
