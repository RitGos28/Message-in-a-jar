package com.ritwikg.messageinajar.time

import java.time.LocalDate

/** Earned from the days of the notes already stored; nothing extra is saved. */
enum class Badge(val label: String) {
    FIRST_NOTE("First note"),
    TEN_NOTES("10 notes"),
    FIFTY_NOTES("50 notes"),
    HUNDRED_NOTES("100 notes"),
    FOUR_WEEKS("4-week streak"),
    TWELVE_WEEKS("12-week streak"),
    OPENED_JAR("Opened a jar");

    companion object {
        /** [days] has one item per note. */
        fun earned(days: List<LocalDate>, today: LocalDate): Set<Badge> {
            val notes = days.size
            val streak = Streak.longest(days)
            return entries.filterTo(mutableSetOf()) { badge ->
                when (badge) {
                    FIRST_NOTE -> notes >= 1
                    TEN_NOTES -> notes >= 10
                    FIFTY_NOTES -> notes >= 50
                    HUNDRED_NOTES -> notes >= 100
                    FOUR_WEEKS -> streak >= 4
                    TWELVE_WEEKS -> streak >= 12
                    OPENED_JAR -> days.any { JarCalendar.isOpen(JarCalendar.opensOn(it.year), today) }
                }
            }
        }
    }
}
