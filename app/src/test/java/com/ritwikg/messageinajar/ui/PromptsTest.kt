package com.ritwikg.messageinajar.ui

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.LocalDate

class PromptsTest {
    @Test
    fun promptsAreUniqueShortQuestions() {
        val all = Prompts.all
        assertEquals("duplicates", all.size, all.map { it.lowercase() }.toSet().size)
        all.forEach {
            assertTrue("not a question: $it", it.endsWith("?"))
            assertTrue("too long: $it", it.length <= 40)
        }
    }

    @Test
    fun everyDayOfALeapYearHasAPrompt() {
        var day = LocalDate.of(2028, 1, 1)
        while (day.year == 2028) {
            assertTrue(Prompts.forDay(day).isNotBlank())
            day = day.plusDays(1)
        }
    }
}
