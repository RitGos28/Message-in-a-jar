package com.ritwikg.messageinajar.ui.settings

import com.ritwikg.messageinajar.BuildConfig
import com.ritwikg.messageinajar.Features
import com.ritwikg.messageinajar.bestEffort

import android.Manifest
import android.content.ActivityNotFoundException
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import android.text.format.DateFormat
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.ListItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.SnackbarResult
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TimePicker
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.rememberTimePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.core.content.ContextCompat
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.ritwikg.messageinajar.notify.Notifications
import kotlinx.coroutines.launch
import java.time.LocalTime
import java.time.format.DateTimeFormatter
import java.time.format.FormatStyle

/** Which toggle is waiting on the notification permission result. */
private enum class PendingToggle { DailyReminder }

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsScreen(
    snackbar: SnackbarHostState,
    onBack: () -> Unit,
    vm: SettingsViewModel = viewModel(factory = SettingsViewModel.Factory),
) {
    val settings by vm.settings.collectAsStateWithLifecycle()
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var pending by rememberSaveable { mutableStateOf<PendingToggle?>(null) }
    var showTimePicker by rememberSaveable { mutableStateOf(false) }

    fun enable(toggle: PendingToggle) = when (toggle) {
        PendingToggle.DailyReminder -> vm.setDailyReminder(true)
    }

    fun showNotificationsOff() {
        scope.launch {
            val result = snackbar.showSnackbar(
                message = "Notifications are off",
                actionLabel = "Settings",
                duration = SnackbarDuration.Long,
            )
            if (result == SnackbarResult.ActionPerformed) openNotificationSettings(context)
        }
    }

    val permissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { granted ->
        val toggle = pending
        pending = null
        if (granted && toggle != null && Notifications.canPost(context)) enable(toggle)
        else showNotificationsOff()
    }

    fun turnOnWithPermission(toggle: PendingToggle) {
        when {
            Notifications.canPost(context) -> enable(toggle)
            Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
                ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) !=
                PackageManager.PERMISSION_GRANTED -> {
                pending = toggle
                permissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
            }
            else -> showNotificationsOff()
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Settings") },
                navigationIcon = { TextButton(onClick = onBack) { Text("Back") } },
            )
        },
        snackbarHost = { SnackbarHost(snackbar) },
    ) { padding ->
        val s = settings
        if (s == null) {
            Box(Modifier.fillMaxSize().padding(padding), contentAlignment = Alignment.Center) {
                CircularProgressIndicator()
            }
            return@Scaffold
        }
        Column(
            Modifier
                .fillMaxSize()
                .padding(padding)
                .verticalScroll(rememberScrollState())
        ) {
            SwitchRow("Daily reminder", s.dailyReminder, { on ->
                if (on) turnOnWithPermission(PendingToggle.DailyReminder) else vm.setDailyReminder(false)
            })
            if (s.dailyReminder) {
                ListItem(
                    trailingContent = { Text(formatMinuteOfDay(s.reminderMinuteOfDay)) },
                    modifier = Modifier.clickable { showTimePicker = true },
                ) { Text("Reminder time") }
            }
            SwitchRow("Daily prompts", s.dailyPrompts, vm::setDailyPrompts)
            if (Features.BADGES) BadgesRow()
            if (Features.BACKUP) {
                HorizontalDivider()
                BackupSection(say = { msg -> scope.launch { snackbar.showSnackbar(msg) } })
            }
            if (Features.FEEDBACK) {
                HorizontalDivider()
                ListItem(
                    modifier = Modifier.clickable {
                        if (!sendFeedback(context)) scope.launch { snackbar.showSnackbar("No email app") }
                    },
                ) { Text("Feedback") }
            }
            // Bottle alerts and app lock come back with shared jars and the redesign.
        }

        if (showTimePicker) {
            ReminderTimeDialog(
                initialMinuteOfDay = s.reminderMinuteOfDay,
                onDismiss = { showTimePicker = false },
                onConfirm = { minute ->
                    showTimePicker = false
                    vm.setReminderMinuteOfDay(minute)
                },
            )
        }
    }
}

@Composable
private fun SwitchRow(
    title: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
) {
    ListItem(
        trailingContent = { Switch(checked = checked, onCheckedChange = onCheckedChange) },
        modifier = Modifier.clickable { onCheckedChange(!checked) },
    ) { Text(title) }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun ReminderTimeDialog(
    initialMinuteOfDay: Int,
    onDismiss: () -> Unit,
    onConfirm: (Int) -> Unit,
) {
    val context = LocalContext.current
    val state = rememberTimePickerState(
        initialHour = initialMinuteOfDay / 60,
        initialMinute = initialMinuteOfDay % 60,
        is24Hour = DateFormat.is24HourFormat(context),
    )
    AlertDialog(
        onDismissRequest = onDismiss,
        confirmButton = {
            TextButton(onClick = { onConfirm(state.hour * 60 + state.minute) }) { Text("OK") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel") } },
        text = { TimePicker(state = state) },
    )
}

private val timeFormat: DateTimeFormatter = DateTimeFormatter.ofLocalizedTime(FormatStyle.SHORT)

private fun formatMinuteOfDay(minute: Int): String =
    LocalTime.of((minute / 60).coerceIn(0, 23), (minute % 60).coerceIn(0, 59)).format(timeFormat)

private const val FEEDBACK_EMAIL = "ritwik@ritwikgossain.com"

/** Opens a draft in the user's email app; false if there is none. */
private fun sendFeedback(context: Context): Boolean {
    val subject = "Giara ${BuildConfig.VERSION_NAME} feedback"
    val intent = Intent(Intent.ACTION_SENDTO, Uri.parse("mailto:$FEEDBACK_EMAIL?subject=${Uri.encode(subject)}"))
    return try {
        context.startActivity(intent)
        true
    } catch (e: ActivityNotFoundException) {
        false
    }
}

private fun openNotificationSettings(context: Context) {
    val intent = Intent(android.provider.Settings.ACTION_APP_NOTIFICATION_SETTINGS)
        .putExtra(android.provider.Settings.EXTRA_APP_PACKAGE, context.packageName)
        .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
    bestEffort("open notification settings") { context.startActivity(intent) }
}
