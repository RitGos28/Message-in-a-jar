package com.ritwikg.messageinajar.time

import java.time.LocalDate
import java.time.temporal.ChronoUnit

object JarCalendar {
    fun opensOn(year: Int): LocalDate = LocalDate.of(year, 12, 21)

    fun locksOn(year: Int): LocalDate = LocalDate.of(year + 1, 1, 1)

    fun isOpen(today: LocalDate): Boolean = !today.isBefore(opensOn(today.year))

    fun daysUntilOpen(today: LocalDate): Long =
        if (isOpen(today)) 0 else ChronoUnit.DAYS.between(today, opensOn(today.year))

    fun dayOfYear(today: LocalDate): Int = today.dayOfYear
}
