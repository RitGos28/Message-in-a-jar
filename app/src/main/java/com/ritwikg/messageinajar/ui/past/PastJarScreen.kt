package com.ritwikg.messageinajar.ui.past

import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.ritwikg.messageinajar.Features
import com.ritwikg.messageinajar.MessageInAJarApp
import com.ritwikg.messageinajar.data.Jar
import com.ritwikg.messageinajar.time.JarCalendar
import com.ritwikg.messageinajar.ui.home.EntryRow
import com.ritwikg.messageinajar.ui.memory.MemoryButton
import com.ritwikg.messageinajar.ui.reveal.Reveal
import com.ritwikg.messageinajar.ui.reveal.rememberReveal
import java.time.LocalDate
import kotlinx.coroutines.flow.emptyFlow

/** Reads one past jar. Notes are shown only if the jar has opened (past jars always have). */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PastJarScreen(jarId: Long, onBack: () -> Unit) {
    val repo = (LocalContext.current.applicationContext as MessageInAJarApp).container.jars
    var jar by remember(jarId) { mutableStateOf<Jar?>(null) }
    LaunchedEffect(jarId) { jar = repo.jar(jarId) }
    val open = jar?.let { JarCalendar.isOpen(it.opensOn, LocalDate.now()) } == true
    val entries by remember(jarId, open) { if (open) repo.entries(jarId) else emptyFlow() }
        .collectAsState(initial = emptyList())
    val (unopened, markOpened) = rememberReveal(jar?.year ?: 0)

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(jar?.title ?: "") },
                navigationIcon = { TextButton(onClick = onBack) { Text("Back") } },
            )
        },
    ) { padding ->
        LazyColumn(
            modifier = Modifier.fillMaxSize().padding(padding),
            contentPadding = PaddingValues(24.dp),
        ) {
            if (unopened && entries.isNotEmpty()) {
                item { Reveal(entries, markOpened) }
            } else {
                if (Features.SHAKE) item { MemoryButton(entries) }
                items(entries, key = { it.id }) { entry ->
                    HorizontalDivider()
                    EntryRow(entry)
                }
            }
        }
    }
}
