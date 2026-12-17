package com.ritwikg.messageinajar.backup

import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class PingTest {
    @Test fun stopsAtTheFirstReply() = runBlocking {
        val tries = mutableListOf<Int>()
        val waits = mutableListOf<Long>()
        assertTrue(Ping.run(attempt = { tries.size == 3 }, onAttempt = { tries += it }, wait = { waits += it }))
        assertEquals(listOf(1, 2, 3), tries)
        assertEquals(listOf(5_000L, 5_000L), waits)
    }

    @Test fun givesUpAfterFive() = runBlocking {
        val tries = mutableListOf<Int>()
        val waits = mutableListOf<Long>()
        assertFalse(Ping.run(attempt = { false }, onAttempt = { tries += it }, wait = { waits += it }))
        assertEquals(5, tries.size)
        assertEquals(4, waits.size)
    }

    @Test fun cooldownIsCapped() {
        assertEquals(0, Ping.remaining(until = 10, now = 20))
        assertEquals(Ping.SUCCESS_COOLDOWN_MILLIS, Ping.remaining(until = 10_000_000, now = 0))
    }
}
