package com.ritwikg.messageinajar.ui.memory

/** A shake is two hard jolts within half a second; then it rests for a second. */
class ShakeDetector {
    private var jolt: Long? = null
    private var fired: Long? = null

    /** [force] is in g: 1 when the phone lies still. True when this reading completes a shake. */
    fun reading(force: Float, now: Long): Boolean {
        if (force < JOLT) return false
        if (fired?.let { now - it < REST_MILLIS } == true) return false
        val first = jolt
        if (first == null || now - first > WINDOW_MILLIS) {
            jolt = now
            return false
        }
        if (now - first < GAP_MILLIS) return false
        jolt = null
        fired = now
        return true
    }

    private companion object {
        const val JOLT = 2.3f
        const val GAP_MILLIS = 80L
        const val WINDOW_MILLIS = 500L
        const val REST_MILLIS = 1_000L
    }
}
