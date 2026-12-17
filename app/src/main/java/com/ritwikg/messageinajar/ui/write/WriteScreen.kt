package com.ritwikg.messageinajar.ui.write

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LifecycleEventEffect
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.ritwikg.messageinajar.Features
import com.ritwikg.messageinajar.data.Mood
import com.ritwikg.messageinajar.ui.moodLabel
import java.time.format.DateTimeFormatter
import java.time.format.FormatStyle

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun WriteScreen(
    snackbar: SnackbarHostState,
    onBack: () -> Unit,
    onSaved: () -> Unit,
    vm: WriteViewModel = viewModel(factory = WriteViewModel.Factory),
) {
    // Fresh note once per visit; survives rotation so unsaved typing isn't reset.
    var started by rememberSaveable { mutableStateOf(false) }
    LaunchedEffect(Unit) {
        if (!started) {
            vm.reset()
            started = true
        }
    }
    LifecycleEventEffect(Lifecycle.Event.ON_STOP) { vm.pauseWriting() }
    val state by vm.state.collectAsStateWithLifecycle()
    val prompt by vm.prompt.collectAsStateWithLifecycle()

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(state.day.format(DateTimeFormatter.ofLocalizedDate(FormatStyle.MEDIUM))) },
                navigationIcon = { TextButton(onClick = onBack) { Text("Back") } },
            )
        },
        snackbarHost = { SnackbarHost(snackbar) },
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .imePadding()
                .verticalScroll(rememberScrollState())
                .padding(24.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            prompt?.let { Text(it, style = MaterialTheme.typography.titleMedium) }
            OutlinedTextField(
                value = state.text,
                onValueChange = vm::setText,
                modifier = Modifier.fillMaxWidth().heightIn(min = 160.dp),
                supportingText = { Text("${state.text.length}/$MAX_NOTE_LENGTH") },
            )
            if (Features.MOODS) FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Mood.entries.forEach { mood ->
                    FilterChip(
                        selected = state.mood == mood,
                        onClick = { vm.setMood(if (state.mood == mood) null else mood) },
                        label = { Text(moodLabel(mood)) },
                    )
                }
            }
            Button(
                onClick = { vm.save(onSaved) },
                enabled = !state.saving && state.text.isNotBlank(),
            ) { Text("Seal") }
        }
    }
}
