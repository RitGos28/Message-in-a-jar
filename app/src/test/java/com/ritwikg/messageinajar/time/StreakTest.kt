package com.ritwikg.messageinajar.time

import org.junit.Assert.assertEquals
import org.junit.Test
import java.time.LocalDate

class StreakTest {
    private fun weeks(today: String, vararg days: String) =
        Streak.weeks(days.map(LocalDate::parse), LocalDate.parse(today))

    @Test fun noNotesNoStreak() = assertEquals(0, weeks("2026-12-17"))

    @Test fun severalNotesInAWeekCountOnce() = assertEquals(1, weeks("2026-12-17", "2026-12-14", "2026-12-17"))

    @Test fun thisWeekIsNotAMissUntilItEnds() = assertEquals(2, weeks("2026-12-17", "2026-12-01", "2026-12-13"))

    @Test fun aWholeWeekWithoutANoteResets() = assertEquals(0, weeks("2026-12-21", "2026-12-13"))

    @Test fun sundayAndMondayAreDifferentWeeks() = assertEquals(2, weeks("2026-12-14", "2026-12-13", "2026-12-14"))

    @Test fun carriesOverNewYear() = assertEquals(3, weeks("2027-01-06", "2026-12-23", "2026-12-31", "2027-01-05"))
}
