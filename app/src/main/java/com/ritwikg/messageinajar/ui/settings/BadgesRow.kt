package com.ritwikg.messageinajar.ui.settings

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ListItem
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.ritwikg.messageinajar.MessageInAJarApp
import com.ritwikg.messageinajar.time.Badge
import java.time.LocalDate

@Composable
fun BadgesRow() {
    val jars = (LocalContext.current.applicationContext as MessageInAJarApp).container.jars
    val earned by produceState(emptySet<Badge>()) {
        value = Badge.earned(jars.allPersonalNotes().map { it.day }, LocalDate.now())
    }
    var show by rememberSaveable { mutableStateOf(false) }

    ListItem(
        trailingContent = { Text("${earned.size}/${Badge.entries.size}") },
        modifier = Modifier.clickable { show = true },
    ) { Text("Badges") }

    if (show) AlertDialog(
        onDismissRequest = { show = false },
        title = { Text("Badges") },
        confirmButton = { TextButton(onClick = { show = false }) { Text("OK") } },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Badge.entries.forEach { badge ->
                    val has = badge in earned
                    Text(
                        (if (has) "\u2605  " else "\u2606  ") + badge.label,
                        color = if (has) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outline,
                    )
                }
            }
        },
    )
}
