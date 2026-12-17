package com.ritwikg.messageinajar.ui.write

/** Adds up the gaps between keystrokes. Long pauses and time away from the app don't count. */
class WritingTimer(private val maxGapMillis: Long = 30_000) {
    private var last: Long? = null
    var total = 0L
        private set

    fun typed(now: Long) {
        last?.let { gap -> if (now - gap <= maxGapMillis) total += now - gap }
        last = now
    }

    fun pause() {
        last = null
    }

    fun reset() {
        total = 0
        last = null
    }
}
