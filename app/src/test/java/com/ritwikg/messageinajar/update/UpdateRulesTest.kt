package com.ritwikg.messageinajar.update

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class UpdateRulesTest {
    @Test fun asksOnlyWhenNewer() {
        assertTrue(UpdateRules.shouldAsk(available = 19, installed = 18, declined = 0))
        assertFalse(UpdateRules.shouldAsk(available = 18, installed = 18, declined = 0))
    }

    @Test fun asksOncePerVersion() {
        assertFalse(UpdateRules.shouldAsk(available = 19, installed = 18, declined = 19))
        assertTrue(UpdateRules.shouldAsk(available = 20, installed = 18, declined = 19))
    }

    @Test fun offlineEndsAfterUpdating() {
        assertTrue(UpdateRules.isOffline(installed = 18, declined = 19))
        assertFalse(UpdateRules.isOffline(installed = 19, declined = 19))
        assertFalse(UpdateRules.isOffline(installed = 18, declined = 0))
    }
}
