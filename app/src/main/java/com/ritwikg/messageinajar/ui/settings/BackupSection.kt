package com.ritwikg.messageinajar.ui.settings

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.os.Build
import android.os.PersistableBundle
import android.text.format.DateUtils
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ListItem
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.ritwikg.messageinajar.Features
import com.ritwikg.messageinajar.MessageInAJarApp
import com.ritwikg.messageinajar.backup.BackupCrypto
import com.ritwikg.messageinajar.backup.BackupManager
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.launch
import java.io.IOException

const val MIN_PASSWORD = 10

class BackupViewModel(private val backup: BackupManager) : ViewModel() {
    val status = backup.status
    val busy = MutableStateFlow(false)
    /** The code to show once, right after turning backup on or restoring. */
    val newCode = MutableStateFlow<String?>(null)

    fun recoveryCode() = backup.recoveryCode()
    fun accountId() = backup.accountId()

    fun turnOn(say: (String) -> Unit) = run(say) {
        newCode.value = backup.enable()
    }

    fun turnOff(say: (String) -> Unit) = run(say) {
        backup.disableAndDelete()
        say("Backup deleted")
    }

    fun syncNow(say: (String) -> Unit) = run(say) {
        backup.syncNow()
        say("Backed up")
    }

    fun restoreWithCode(text: String, say: (String) -> Unit, done: () -> Unit) = run(say) {
        val code = BackupCrypto.parseCode(text) ?: throw BackupManager.Failure.WrongCode()
        say(restored(backup.restore(code)))
        done()
    }

    fun restoreWithPassword(id: String, password: String, say: (String) -> Unit, done: () -> Unit) = run(say) {
        say(restored(backup.restoreWithPassword(id, password.toCharArray())))
        done()
    }

    fun setPassword(password: String, say: (String) -> Unit, done: () -> Unit) = run(say) {
        backup.setPassword(password.toCharArray())
        say("Password set")
        done()
    }

    fun removePassword(say: (String) -> Unit) = run(say) {
        backup.removePassword()
        say("Password removed")
    }

    private fun restored(added: Int) = if (added == 1) "Restored 1 note" else "Restored $added notes"

    private fun run(say: (String) -> Unit, block: suspend () -> Unit) {
        if (busy.value) return
        busy.value = true
        viewModelScope.launch {
            try {
                block()
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                say(message(e))
            } finally {
                busy.value = false
            }
        }
    }

    companion object {
        fun message(e: Exception): String = when (e) {
            is BackupManager.Failure.WrongCode -> "Wrong code"
            is BackupManager.Failure.WrongPassword -> "Wrong ID or password"
            is BackupManager.Failure.TooManyTries -> "Too many tries. Try in an hour"
            is BackupManager.Failure.NoBackupFound -> "No backup found"
            is BackupManager.Failure.Offline -> "Update to back up"
            is IOException -> "Couldn't reach the server"
            else -> "Something went wrong"
        }

        val Factory = viewModelFactory {
            initializer {
                val app = this[APPLICATION_KEY] as MessageInAJarApp
                BackupViewModel(app.container.backup)
            }
        }
    }
}

private enum class BackupDialog { Code, Restore, Password, ConfirmOff }

@Composable
fun BackupSection(
    say: (String) -> Unit,
    vm: BackupViewModel = viewModel(factory = BackupViewModel.Factory),
) {
    val status by vm.status.collectAsStateWithLifecycle()
    val busy by vm.busy.collectAsStateWithLifecycle()
    val newCode by vm.newCode.collectAsStateWithLifecycle()
    var dialog by rememberSaveable { mutableStateOf<BackupDialog?>(null) }

    ListItem(
        supportingContent = { Text("Encrypted. Self-hosted server: keep your own copy too.") },
        trailingContent = {
            if (busy) CircularProgressIndicator(Modifier) else Switch(
                checked = status.enabled,
                onCheckedChange = { on -> if (on) vm.turnOn(say) else dialog = BackupDialog.ConfirmOff },
            )
        },
    ) { Text("Backup") }

    if (status.enabled) {
        ListItem(
            supportingContent = { Text(status.lastBackup?.let { "Last: " + DateUtils.getRelativeTimeSpanString(it) } ?: "Not yet") },
            modifier = Modifier.clickable(enabled = !busy) { vm.syncNow(say) },
        ) { Text("Back up now") }
        if (Features.PING) PingRow(say)
        ListItem(modifier = Modifier.clickable { dialog = BackupDialog.Code }) { Text("Recovery code") }
        ListItem(
            supportingContent = { Text(if (status.hasPassword) "On" else "Off") },
            modifier = Modifier.clickable(enabled = !busy) { dialog = BackupDialog.Password },
        ) { Text("Password") }
    } else {
        ListItem(modifier = Modifier.clickable(enabled = !busy) { dialog = BackupDialog.Restore }) { Text("Restore") }
    }

    newCode?.let { code ->
        CodeDialog(code, vm.accountId(), title = "Save this code") { vm.newCode.value = null }
    }
    when (dialog) {
        BackupDialog.Code -> vm.recoveryCode()?.let { CodeDialog(it, vm.accountId(), "Recovery code") { dialog = null } }
            ?: run { dialog = null }
        BackupDialog.Restore -> RestoreDialog(
            busy = busy,
            onCode = { vm.restoreWithCode(it, say) { dialog = null } },
            onPassword = { id, pw -> vm.restoreWithPassword(id, pw, say) { dialog = null } },
            onDismiss = { dialog = null },
        )
        BackupDialog.Password -> PasswordDialog(
            hasPassword = status.hasPassword,
            busy = busy,
            onSet = { vm.setPassword(it, say) { dialog = null } },
            onRemove = { vm.removePassword(say); dialog = null },
            onDismiss = { dialog = null },
        )
        BackupDialog.ConfirmOff -> AlertDialog(
            onDismissRequest = { dialog = null },
            title = { Text("Delete backup?") },
            text = { Text("Removes it from the server. Notes stay on this phone.") },
            confirmButton = { TextButton(onClick = { dialog = null; vm.turnOff(say) }) { Text("Delete") } },
            dismissButton = { TextButton(onClick = { dialog = null }) { Text("Cancel") } },
        )
        null -> Unit
    }
}

@Composable
private fun CodeDialog(code: String, accountId: String?, title: String, onDone: () -> Unit) {
    val context = LocalContext.current
    AlertDialog(
        onDismissRequest = {},
        title = { Text(title) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Text(code, fontFamily = FontFamily.Monospace, style = MaterialTheme.typography.titleMedium)
                Text("Lose this and your phone, and the backup is gone.")
                accountId?.let { Text("ID $it", style = MaterialTheme.typography.bodySmall) }
            }
        },
        confirmButton = { TextButton(onClick = onDone) { Text("Done") } },
        dismissButton = { TextButton(onClick = { copySensitive(context, code) }) { Text("Copy") } },
    )
}

@Composable
private fun RestoreDialog(
    busy: Boolean,
    onCode: (String) -> Unit,
    onPassword: (String, String) -> Unit,
    onDismiss: () -> Unit,
) {
    var usePassword by rememberSaveable { mutableStateOf(false) }
    var code by rememberSaveable { mutableStateOf("") }
    var id by rememberSaveable { mutableStateOf("") }
    var password by rememberSaveable { mutableStateOf("") }
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Restore") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                if (!usePassword) {
                    OutlinedTextField(
                        value = code, onValueChange = { code = it.take(40) }, label = { Text("Recovery code") },
                        singleLine = true, modifier = Modifier.fillMaxWidth(),
                        keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Characters, autoCorrectEnabled = false),
                    )
                    TextButton(onClick = { usePassword = true }) { Text("Use password") }
                } else {
                    OutlinedTextField(
                        value = id, onValueChange = { id = it.take(24) }, label = { Text("ID") },
                        singleLine = true, modifier = Modifier.fillMaxWidth(),
                        keyboardOptions = KeyboardOptions(autoCorrectEnabled = false),
                    )
                    OutlinedTextField(
                        value = password, onValueChange = { password = it }, label = { Text("Password") },
                        singleLine = true, modifier = Modifier.fillMaxWidth(),
                        visualTransformation = PasswordVisualTransformation(),
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                    )
                    TextButton(onClick = { usePassword = false }) { Text("Use recovery code") }
                }
            }
        },
        confirmButton = {
            if (busy) CircularProgressIndicator() else TextButton(
                enabled = if (usePassword) id.isNotBlank() && password.isNotEmpty() else code.isNotBlank(),
                onClick = { if (usePassword) onPassword(id, password) else onCode(code) },
            ) { Text("Restore") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel") } },
    )
}

@Composable
private fun PasswordDialog(
    hasPassword: Boolean,
    busy: Boolean,
    onSet: (String) -> Unit,
    onRemove: () -> Unit,
    onDismiss: () -> Unit,
) {
    var password by rememberSaveable { mutableStateOf("") }
    var again by rememberSaveable { mutableStateOf("") }
    val ok = password.length >= MIN_PASSWORD && password == again
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Password") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Text("Restores with your ID if the code is lost. At least $MIN_PASSWORD characters.")
                OutlinedTextField(
                    value = password, onValueChange = { password = it }, label = { Text("New password") },
                    singleLine = true, modifier = Modifier.fillMaxWidth(),
                    visualTransformation = PasswordVisualTransformation(),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                )
                OutlinedTextField(
                    value = again, onValueChange = { again = it }, label = { Text("Again") },
                    singleLine = true, modifier = Modifier.fillMaxWidth(),
                    visualTransformation = PasswordVisualTransformation(),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                )
                if (hasPassword) TextButton(onClick = onRemove) { Text("Remove password") }
            }
        },
        confirmButton = {
            if (busy) CircularProgressIndicator() else TextButton(enabled = ok, onClick = { onSet(password) }) { Text("Save") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel") } },
    )
}

/** Copies, marked sensitive so Android 13+ hides it from the clipboard preview. */
private fun copySensitive(context: Context, text: String) {
    val clip = ClipData.newPlainText("Recovery code", text)
    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
        clip.description.extras = PersistableBundle().apply { putBoolean("android.content.extra.IS_SENSITIVE", true) }
    }
    context.getSystemService(ClipboardManager::class.java).setPrimaryClip(clip)
}
