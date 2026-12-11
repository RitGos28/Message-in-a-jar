package com.ritwikg.messageinajar.ui

import android.Manifest
import android.content.Context
import android.os.Build
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalContext
import com.ritwikg.messageinajar.notify.Notifications
import com.ritwikg.messageinajar.ui.home.HomeScreen
import com.ritwikg.messageinajar.ui.past.PastJarScreen
import com.ritwikg.messageinajar.ui.settings.SettingsScreen
import com.ritwikg.messageinajar.ui.write.WriteScreen
import kotlinx.coroutines.launch

enum class Screen { Home, Write, Settings, Past }

private const val PREFS = "ui"
private const val KEY_ASKED_NOTIFICATIONS = "asked_notifications"

@Composable
fun AppRoot() {
    var screen by rememberSaveable { mutableStateOf(Screen.Home) }
    var pastJarId by rememberSaveable { mutableLongStateOf(0L) }
    val snackbar = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()
    val context = LocalContext.current

    // Asked once, after the first seal, so the Dec 21 "jar is open" notification can be shown.
    val notificationPermission = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { }
    fun askForNotificationsOnce() {
        if (Build.VERSION.SDK_INT < 33 || Notifications.canPost(context)) return
        val prefs = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
        if (prefs.getBoolean(KEY_ASKED_NOTIFICATIONS, false)) return
        prefs.edit().putBoolean(KEY_ASKED_NOTIFICATIONS, true).apply()
        notificationPermission.launch(Manifest.permission.POST_NOTIFICATIONS)
    }

    BackHandler(enabled = screen != Screen.Home) { screen = Screen.Home }

    when (screen) {
        Screen.Home -> HomeScreen(
            snackbar = snackbar,
            onWrite = { screen = Screen.Write },
            onSettings = { screen = Screen.Settings },
            onOpenPast = { id ->
                pastJarId = id
                screen = Screen.Past
            },
        )
        Screen.Write -> WriteScreen(
            snackbar = snackbar,
            onBack = { screen = Screen.Home },
            onSaved = {
                screen = Screen.Home
                scope.launch { snackbar.showSnackbar("Sealed.") }
                askForNotificationsOnce()
            },
        )
        Screen.Settings -> SettingsScreen(
            snackbar = snackbar,
            onBack = { screen = Screen.Home },
        )
        Screen.Past -> PastJarScreen(
            jarId = pastJarId,
            onBack = { screen = Screen.Home },
        )
    }
}
