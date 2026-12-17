package com.ritwikg.messageinajar.backup

import kotlinx.coroutines.delay

/** Up to five tries, five seconds apart. Then a cooldown: long after a reply, short after none. */
object Ping {
    const val ATTEMPTS = 5
    const val WAIT_MILLIS = 5_000L
    const val SUCCESS_COOLDOWN_MILLIS = 5 * 60_000L
    const val FAILURE_COOLDOWN_MILLIS = 60_000L

    suspend fun run(
        attempt: suspend () -> Boolean,
        onAttempt: (Int) -> Unit,
        wait: suspend (Long) -> Unit = { delay(it) },
    ): Boolean {
        for (n in 1..ATTEMPTS) {
            onAttempt(n)
            if (attempt()) return true
            if (n < ATTEMPTS) wait(WAIT_MILLIS)
        }
        return false
    }

    /** Never longer than the longest cooldown, so a changed phone clock can't lock the button. */
    fun remaining(until: Long, now: Long) = (until - now).coerceIn(0, SUCCESS_COOLDOWN_MILLIS)
}
