package com.ritwikg.messageinajar.ui.memory

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class ShakeDetectorTest {
    @Test fun needsTwoJoltsCloseTogether() {
        val d = ShakeDetector()
        assertFalse(d.reading(3f, 0))
        assertFalse(d.reading(1f, 100))
        assertTrue(d.reading(3f, 200))
    }

    @Test fun ignoresOneBumpAndSlowOnes() {
        val d = ShakeDetector()
        assertFalse(d.reading(3f, 0))
        assertFalse(d.reading(3f, 20))
        assertFalse(d.reading(3f, 900))
    }

    @Test fun restsAfterFiring() {
        val d = ShakeDetector()
        d.reading(3f, 0)
        assertTrue(d.reading(3f, 200))
        assertFalse(d.reading(3f, 300))
        assertFalse(d.reading(3f, 500))
        assertFalse(d.reading(3f, 1_300))
        assertTrue(d.reading(3f, 1_500))
    }
}
