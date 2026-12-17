package com.ritwikg.messageinajar.ui.home

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.LifecycleResumeEffect
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.ritwikg.messageinajar.Features
import com.ritwikg.messageinajar.data.Entry
import com.ritwikg.messageinajar.data.PastJar
import com.ritwikg.messageinajar.ui.memory.MemoryButton
import com.ritwikg.messageinajar.ui.moodLabel
import com.ritwikg.messageinajar.ui.reveal.Reveal
import com.ritwikg.messageinajar.ui.reveal.rememberReveal
import java.time.format.DateTimeFormatter
import java.time.format.FormatStyle

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(
    snackbar: SnackbarHostState,
    onWrite: () -> Unit,
    onSettings: () -> Unit,
    onOpenPast: (Long) -> Unit,
    vm: HomeViewModel = viewModel(factory = HomeViewModel.Factory),
) {
    val state by vm.state.collectAsStateWithLifecycle()

    LifecycleResumeEffect(Unit) {
        vm.refreshDate()
        onPauseOrDispose { }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(state?.year?.toString() ?: "") },
                actions = { if (Features.SETTINGS) TextButton(onClick = onSettings) { Text("Settings") } },
            )
        },
        snackbarHost = { SnackbarHost(snackbar) },
    ) { padding ->
        val s = state
        if (s == null) {
            Box(Modifier.fillMaxSize().padding(padding), contentAlignment = Alignment.Center) {
                CircularProgressIndicator()
            }
        } else if (s.isOpen) {
            OpenJar(s, onWrite, onOpenPast, Modifier.padding(padding))
        } else {
            SealedJar(s, onWrite, onOpenPast, Modifier.padding(padding))
        }
    }
}

@Composable
private fun SealedJar(s: HomeState, onWrite: () -> Unit, onOpenPast: (Long) -> Unit, modifier: Modifier) {
    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(24.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        item {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Text("Day ${s.dayOfYear}", style = MaterialTheme.typography.headlineMedium)
                Text(daysText(s.daysUntilOpen), style = MaterialTheme.typography.bodyLarge)
                Text(notesText(s.noteCount), style = MaterialTheme.typography.bodyLarge)
                if (s.streakWeeks > 0) Text("${s.streakWeeks}-week streak", style = MaterialTheme.typography.bodyLarge)
                s.prompt?.let {
                    Spacer(Modifier.height(12.dp))
                    Text(it, style = MaterialTheme.typography.titleMedium)
                }
                Spacer(Modifier.height(12.dp))
                Button(onClick = onWrite) { Text("Write") }
            }
        }
        pastJars(s.pastJars, onOpenPast)
    }
}

@Composable
private fun OpenJar(s: HomeState, onWrite: () -> Unit, onOpenPast: (Long) -> Unit, modifier: Modifier) {
    val (unopened, markOpened) = rememberReveal(s.year)
    val ritual = unopened && s.revealed.isNotEmpty()
    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(24.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        item {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Text("Open", style = MaterialTheme.typography.headlineMedium)
                Text(notesText(s.noteCount), style = MaterialTheme.typography.bodyLarge)
                if (s.streakWeeks > 0) Text("${s.streakWeeks}-week streak", style = MaterialTheme.typography.bodyLarge)
                s.prompt?.let { Text(it, style = MaterialTheme.typography.titleMedium) }
                Button(onClick = onWrite) { Text("Write") }
            }
        }
        if (ritual) {
            item { Reveal(s.revealed, markOpened) }
        } else {
            if (Features.SHAKE) item { MemoryButton(s.revealed) }
            items(s.revealed, key = { it.id }) { entry ->
                HorizontalDivider()
                EntryRow(entry)
            }
        }
        pastJars(s.pastJars, onOpenPast)
    }
}

private fun LazyListScope.pastJars(past: List<PastJar>, onOpen: (Long) -> Unit) {
    if (past.isEmpty()) return
    item { Spacer(Modifier.height(24.dp)) }
    items(past, key = { "past-${it.id}" }) { jar ->
        HorizontalDivider()
        Text(
            "${jar.year} · ${notesText(jar.noteCount)}",
            style = MaterialTheme.typography.titleMedium,
            modifier = Modifier.fillMaxWidth().clickable { onOpen(jar.id) }.padding(vertical = 16.dp),
        )
    }
}

private val dateFormat: DateTimeFormatter = DateTimeFormatter.ofLocalizedDate(FormatStyle.MEDIUM)

@Composable
internal fun EntryRow(entry: Entry) {
    Column(Modifier.fillMaxWidth().padding(top = 12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
        val mood = entry.mood?.let { " · ${moodLabel(it)}" } ?: ""
        Text(entry.day.format(dateFormat) + mood, style = MaterialTheme.typography.labelLarge)
        Text(entry.text, style = MaterialTheme.typography.bodyLarge)
    }
}

private fun daysText(days: Long): String = if (days == 1L) "Opens in 1 day" else "Opens in $days days"

internal fun notesText(count: Int): String = if (count == 1) "1 note" else "$count notes"
