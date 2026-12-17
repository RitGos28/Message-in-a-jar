package com.ritwikg.messageinajar.ui.settings

import android.content.Context
import androidx.compose.foundation.clickable
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ListItem
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.ritwikg.messageinajar.MessageInAJarApp
import com.ritwikg.messageinajar.backup.Ping
import com.ritwikg.messageinajar.update.AppUpdate
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.launch

private const val PREFS = "ping"
private const val KEY_UNTIL = "cooldown_until"

data class PingState(
    val running: Boolean = false,
    val attempt: Int = 0,
    /** Null until a run has finished. */
    val received: Boolean? = null,
    val cooldownUntil: Long = 0,
)

/** Lives with the activity, so a run carries on if Settings is closed. */
class PingViewModel(private val app: MessageInAJarApp) : ViewModel() {
    private val prefs = app.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
    val state = MutableStateFlow(PingState(cooldownUntil = prefs.getLong(KEY_UNTIL, 0)))

    fun ping(say: (String) -> Unit) {
        val s = state.value
        if (s.running || Ping.remaining(s.cooldownUntil, System.currentTimeMillis()) > 0) return
        if (AppUpdate.isOffline(app)) return say("Update to ping")
        state.value = PingState(running = true)
        viewModelScope.launch {
            val received = Ping.run(
                attempt = { app.container.backup.ping() },
                onAttempt = { state.value = PingState(running = true, attempt = it) },
            )
            val wait = if (received) Ping.SUCCESS_COOLDOWN_MILLIS else Ping.FAILURE_COOLDOWN_MILLIS
            val until = System.currentTimeMillis() + wait
            prefs.edit().putLong(KEY_UNTIL, until).apply()
            state.value = PingState(attempt = state.value.attempt, received = received, cooldownUntil = until)
        }
    }

    companion object {
        val Factory = viewModelFactory {
            initializer { PingViewModel(this[APPLICATION_KEY] as MessageInAJarApp) }
        }
    }
}

@Composable
fun PingRow(say: (String) -> Unit, vm: PingViewModel = viewModel(factory = PingViewModel.Factory)) {
    val state by vm.state.collectAsStateWithLifecycle()
    var now by remember { mutableLongStateOf(System.currentTimeMillis()) }
    LaunchedEffect(state.cooldownUntil) {
        do {
            now = System.currentTimeMillis()
            delay(1_000)
        } while (Ping.remaining(state.cooldownUntil, now) > 0)
    }
    val seconds = (Ping.remaining(state.cooldownUntil, now) + 999) / 1000
    val wait = if (seconds > 0) "Wait %d:%02d".format(seconds / 60, seconds % 60) else null
    val result = state.received?.let { if (it) "Received" else "No reply" }
    val line = if (state.running) "Try ${state.attempt} of ${Ping.ATTEMPTS}"
    else listOfNotNull(result, wait).joinToString(" \u00b7 ")
    // The ring fills a fifth per try, and completely on a reply.
    val progress = when {
        state.received == true -> 1f
        state.running -> (state.attempt - 1).coerceAtLeast(0) / Ping.ATTEMPTS.toFloat()
        state.received == false -> 1f
        else -> null
    }
    ListItem(
        supportingContent = if (line.isEmpty()) null else ({ Text(line) }),
        trailingContent = progress?.let { p ->
            {
                CircularProgressIndicator(
                    progress = { p },
                    color = if (state.received == false) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.primary,
                )
            }
        },
        modifier = Modifier.clickable(enabled = !state.running && wait == null) { vm.ping(say) },
    ) { Text("Ping server") }
}
