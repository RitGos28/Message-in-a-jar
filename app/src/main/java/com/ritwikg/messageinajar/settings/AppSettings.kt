package com.ritwikg.messageinajar.settings

data class AppSettings(
    val syncToCloud: Boolean = false,
    val dailyReminder: Boolean = false,
    val reminderMinuteOfDay: Int = 21 * 60 + 30,
    val dailyPrompts: Boolean = true,
    val bottleAlerts: Boolean = false,
    val appLock: Boolean = false,
)
