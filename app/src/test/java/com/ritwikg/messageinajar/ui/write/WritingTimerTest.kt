package com.ritwikg.messageinajar.ui.write

import org.junit.Assert.assertEquals
import org.junit.Test

class WritingTimerTest {
    @Test fun countsTypingButNotLongPausesOrTimeAway() {
        val timer = WritingTimer(maxGapMillis = 30_000)
        timer.typed(1_000)
        timer.typed(3_000)          // +2s
        timer.typed(100_000)        // long pause: nothing
        timer.typed(101_000)        // +1s
        timer.pause()               // left the app
        timer.typed(105_000)        // nothing
        assertEquals(3_000, timer.total)
        timer.reset()
        assertEquals(0, timer.total)
    }
}
