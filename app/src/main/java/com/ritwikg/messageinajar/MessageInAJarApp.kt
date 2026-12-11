package com.ritwikg.messageinajar

import android.app.Application
import android.content.Context
import com.ritwikg.messageinajar.data.AppDatabase
import com.ritwikg.messageinajar.data.JarRepository
import com.ritwikg.messageinajar.data.LegacyMigration
import com.ritwikg.messageinajar.notify.Notifications
import com.ritwikg.messageinajar.notify.Scheduler
import com.ritwikg.messageinajar.settings.SettingsRepository
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.launch
import java.time.LocalDate

class AppContainer(context: Context) {
    private val appContext = context.applicationContext

    val db: AppDatabase by lazy { AppDatabase.get(appContext) }
    val jars: JarRepository by lazy { JarRepository(db) }
    val settings: SettingsRepository by lazy { SettingsRepository(appContext) }
}

class MessageInAJarApp : Application() {
    val container: AppContainer by lazy { AppContainer(this) }

    private val appScope = CoroutineScope(SupervisorJob() + Dispatchers.Default)

    override fun onCreate() {
        super.onCreate()
        runCatching { Notifications.ensureChannels(this) }
        appScope.launch {
            runCatching { LegacyMigration.run(this@MessageInAJarApp, container.jars) }
            runCatching { container.jars.purgeExpired(LocalDate.now()) }
            runCatching {
                container.settings.settings
                    .distinctUntilChanged()
                    .collect { s -> runCatching { Scheduler.apply(this@MessageInAJarApp, s) } }
            }
        }
    }
}
