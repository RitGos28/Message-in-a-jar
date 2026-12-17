package com.ritwikg.messageinajar.backup

import com.ritwikg.messageinajar.data.Entry
import com.ritwikg.messageinajar.data.JarRepository
import com.ritwikg.messageinajar.data.Mood
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json
import java.io.ByteArrayOutputStream
import java.time.LocalDate
import java.util.zip.GZIPInputStream
import java.util.zip.GZIPOutputStream

/** What goes inside the encrypted backup: plain notes, gzipped JSON. */
@Serializable
data class BackupPayload(val v: Int = 1, val notes: List<Note>) {
    @Serializable
    data class Note(
        val day: String,
        val text: String,
        val mood: String? = null,
        val createdAt: Long,
        val updatedAt: Long = createdAt,
        val writingMillis: Long = 0,
    )

    fun toBytes(): ByteArray {
        val out = ByteArrayOutputStream()
        GZIPOutputStream(out).use { it.write(json.encodeToString(serializer(), this).toByteArray()) }
        return out.toByteArray()
    }

    companion object {
        private val json = Json { ignoreUnknownKeys = true; encodeDefaults = true }

        fun fromBytes(bytes: ByteArray): BackupPayload =
            json.decodeFromString(serializer(), GZIPInputStream(bytes.inputStream()).use { String(it.readBytes()) })

        fun of(entries: List<Entry>) = BackupPayload(
            notes = entries.map { Note(it.day.toString(), it.text, it.mood?.name, it.createdAt, it.updatedAt, it.writingMillis) },
        )
    }
}

/** Adds every note from [payload] that this phone doesn't have yet. Returns how many were added. */
suspend fun JarRepository.merge(payload: BackupPayload): Int {
    var added = 0
    for (n in payload.notes) {
        val day = runCatching { LocalDate.parse(n.day) }.getOrNull() ?: continue
        val mood = n.mood?.let { name -> Mood.entries.firstOrNull { it.name == name } }
        val jar = personalJar(day.year)
        if (importNote(jar.id, day, n.text, n.createdAt, mood, n.updatedAt, n.writingMillis)) added++
    }
    return added
}
