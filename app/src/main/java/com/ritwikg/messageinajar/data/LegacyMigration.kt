package com.ritwikg.messageinajar.data

import android.content.Context
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import java.time.Instant
import java.time.ZoneId
import kotlinx.coroutines.flow.first
import kotlinx.serialization.Serializable
import kotlinx.serialization.decodeFromString
import kotlinx.serialization.json.Json

/** Moves v1.9 messages (a JSON list in the "settings" DataStore) into Room, then deletes the old key. */
object LegacyMigration {
    private val KEY = stringPreferencesKey("jar_messages")
    private val json = Json { ignoreUnknownKeys = true }

    @Serializable
    private data class LegacyMessage(
        val createdAt: Long,
        val tag: String = "",
        val content: String,
    )

    suspend fun run(context: Context, repo: JarRepository) {
        val store = context.legacyStore
        val raw = store.data.first()[KEY] ?: return

        val messages = try {
            json.decodeFromString<List<LegacyMessage>>(raw)
        } catch (e: IllegalArgumentException) {
            return // unreadable (SerializationException included): leave it in place rather than lose it
        }

        val zone = ZoneId.systemDefault()
        messages
            .filter { it.content.isNotBlank() }
            .groupBy { Instant.ofEpochMilli(it.createdAt).atZone(zone).toLocalDate() }
            .forEach { (day, sameDay) ->
                val latest = sameDay.maxBy { it.createdAt }
                val jar = repo.personalJar(day.year)
                repo.importDay(jar.id, day, latest.content, latest.createdAt)
            }

        store.edit { it.remove(KEY) }
    }
}
