package com.ritwikg.messageinajar.ui.reveal

import android.content.Context
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.Button
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.unit.dp
import com.ritwikg.messageinajar.Features
import com.ritwikg.messageinajar.data.Entry
import com.ritwikg.messageinajar.ui.home.EntryRow
import kotlin.random.Random

private const val PULLS = 5

/** Whether this year's jar still needs opening by hand, and how to mark it opened. */
@Composable
fun rememberReveal(year: Int): Pair<Boolean, () -> Unit> {
    val context = LocalContext.current
    val prefs = remember { context.getSharedPreferences("reveal", Context.MODE_PRIVATE) }
    var done by remember(year) { mutableStateOf(prefs.getBoolean("y$year", false)) }
    return (Features.REVEAL && !done) to {
        prefs.edit().putBoolean("y$year", true).apply()
        done = true
    }
}

/** Pull a few notes out one at a time, then tip out the rest. [entries] must be from an open jar. */
@Composable
fun Reveal(entries: List<Entry>, onDone: () -> Unit) {
    val haptics = LocalHapticFeedback.current
    val seed by rememberSaveable { mutableIntStateOf(Random.nextInt()) }
    var pulled by rememberSaveable { mutableIntStateOf(0) }
    val picks = remember(entries, seed) { entries.shuffled(Random(seed)).take(PULLS) }

    Column(
        Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        AnimatedContent(
            targetState = pulled,
            transitionSpec = { (slideInVertically { it } + fadeIn()) togetherWith fadeOut() },
            label = "pulled note",
        ) { n -> picks.getOrNull(n - 1)?.let { EntryRow(it) } }
        Button(onClick = {
            haptics.performHapticFeedback(HapticFeedbackType.LongPress)
            if (pulled < picks.size) pulled++ else onDone()
        }) {
            Text(
                when {
                    pulled == 0 -> "Pull a note"
                    pulled < picks.size -> "Pull another"
                    else -> "Tip it out"
                }
            )
        }
        TextButton(onClick = onDone) { Text("Skip") }
    }
}
