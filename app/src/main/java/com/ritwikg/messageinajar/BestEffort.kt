package com.ritwikg.messageinajar

import android.util.Log
import kotlin.coroutines.cancellation.CancellationException

/** Runs [block], logging and swallowing failures (but never swallowing coroutine cancellation). */
inline fun bestEffort(what: String, block: () -> Unit) {
    try {
        block()
    } catch (e: CancellationException) {
        throw e
    } catch (e: Exception) {
        Log.w("MessageInAJar", "$what failed", e)
    }
}
