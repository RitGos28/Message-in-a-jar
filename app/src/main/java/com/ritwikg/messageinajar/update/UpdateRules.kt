package com.ritwikg.messageinajar.update

/** When to show the update screen, and when backup stays paused. Version codes throughout; 0 = never declined. */
object UpdateRules {
    /** Ask once for each newer version. */
    fun shouldAsk(available: Int, installed: Int, declined: Int) = available > installed && available > declined

    /** "Offline" lasts until the app is at least the version the user declined. */
    fun isOffline(installed: Int, declined: Int) = installed < declined
}
