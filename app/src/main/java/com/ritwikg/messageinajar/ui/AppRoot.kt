package com.ritwikg.messageinajar.ui

import androidx.compose.material3.AlertDialog
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.LaunchedEffect
import com.ritwikg.messageinajar.Features
import com.ritwikg.messageinajar.MessageInAJarApp
import com.ritwikg.messageinajar.ui.settings.BackupViewModel
import kotlinx.coroutines.CancellationException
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
import com.ritwikg.messageinajar.ui.update.UpdateScreen
import com.ritwikg.messageinajar.update.AppUpdate
import com.ritwikg.messageinajar.ui.write.WriteScreen
import kotlinx.coroutines.launch

enum class Screen { Home, Write, Settings, Past }

private const val PREFS = "ui"
private const val KEY_ASKED_NOTIFICATIONS = "asked_notifications"
private const val KEY_OFFERED_RESTORE = "offered_restore"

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

    // New phone set up from the old one: Block Store brought the recovery code along. Offer once.
    var previousCode by remember { mutableStateOf<ByteArray?>(null) }
    var restoring by remember { mutableStateOf(false) }
    LaunchedEffect(Unit) {
        if (!Features.BACKUP) return@LaunchedEffect
        val prefs = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
        if (prefs.getBoolean(KEY_OFFERED_RESTORE, false)) return@LaunchedEffect
        val backup = (context.applicationContext as MessageInAJarApp).container.backup
        previousCode = backup.codeFromPreviousPhone()
        prefs.edit().putBoolean(KEY_OFFERED_RESTORE, true).apply()
    }
    previousCode?.let { code ->
        AlertDialog(
            onDismissRequest = {},
            title = { Text("Restore your notes?") },
            text = { Text("Found a backup from your other phone.") },
            confirmButton = {
                if (restoring) CircularProgressIndicator() else TextButton(onClick = {
                    restoring = true
                    scope.launch {
                        val backup = (context.applicationContext as MessageInAJarApp).container.backup
                        val msg = try {
                            val added = backup.restore(code)
                            if (added == 1) "Restored 1 note" else "Restored $added notes"
                        } catch (e: CancellationException) {
                            throw e
                        } catch (e: Exception) {
                            BackupViewModel.message(e)
                        }
                        restoring = false
                        previousCode = null
                        snackbar.showSnackbar(msg)
                    }
                }) { Text("Restore") }
            },
            dismissButton = { if (!restoring) TextButton(onClick = { previousCode = null }) { Text("Not now") } },
        )
    }

    var newVersion by rememberSaveable { mutableStateOf(0) }
    LaunchedEffect(Unit) {
        if (Features.UPDATE_PROMPT) AppUpdate.check(context) { newVersion = it }
    }
    // Only over Home, so a note being written is never swapped out.
    if (newVersion > 0 && screen == Screen.Home) {
        UpdateScreen(
            onUpdate = { AppUpdate.openStore(context) },
            onStayOffline = {
                AppUpdate.stayOffline(context, newVersion)
                newVersion = 0
            },
        )
        return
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
