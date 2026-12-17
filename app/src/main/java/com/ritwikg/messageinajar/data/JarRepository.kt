package com.ritwikg.messageinajar.data

import com.ritwikg.messageinajar.time.JarCalendar
import java.time.LocalDate
import kotlinx.coroutines.flow.Flow

class JarRepository(db: AppDatabase) {
    private val jars = db.jarDao()
    private val entryDao = db.entryDao()

    /** Get-or-create the personal jar for [year]. Safe against concurrent callers via the unique (type, year) index. */
    suspend fun personalJar(year: Int): Jar {
        jars.personal(year)?.let { return it }
        jars.insert(
            Jar(
                type = JarType.PERSONAL,
                title = year.toString(),
                year = year,
                opensOn = JarCalendar.opensOn(year),
                createdAt = System.currentTimeMillis(),
            )
        )
        return checkNotNull(jars.personal(year))
    }

    suspend fun jar(id: Long): Jar? = jars.byId(id)

    /** Personal jars from years before [year], newest first. They have all opened and stay open. */
    fun pastJars(year: Int): Flow<List<PastJar>> = jars.pastPersonal(year)

    fun entries(jarId: Long): Flow<List<Entry>> = entryDao.entries(jarId)

    fun personalDays(): Flow<List<LocalDate>> = entryDao.personalDays()

    fun entryCount(jarId: Long): Flow<Int> = entryDao.count(jarId)

    /** Adds a note. Several a day are allowed. */
    suspend fun addNote(jarId: Long, day: LocalDate, text: String, mood: Mood? = null, writingMillis: Long = 0) {
        if (text.isBlank()) return
        val now = System.currentTimeMillis()
        entryDao.insert(
            Entry(jarId = jarId, day = day, text = text, mood = mood, createdAt = now, updatedAt = now, writingMillis = writingMillis)
        )
    }

    /**
     * Import (1.9 data, backups, restores): keeps the original timestamps and skips a note
     * already present at the same moment in the same jar, so it is safe to re-run.
     * Returns true if the note was added.
     */
    internal suspend fun importNote(
        jarId: Long,
        day: LocalDate,
        text: String,
        createdAt: Long,
        mood: Mood? = null,
        updatedAt: Long = createdAt,
        writingMillis: Long = 0,
    ): Boolean {
        if (text.isBlank() || entryDao.existsAt(jarId, createdAt)) return false
        entryDao.insert(
            Entry(jarId = jarId, day = day, text = text, mood = mood, createdAt = createdAt, updatedAt = updatedAt, writingMillis = writingMillis)
        )
        return true
    }

    /** Every personal note, oldest first. Used for backups. */
    suspend fun allPersonalNotes(): List<Entry> = entryDao.allPersonal()

    suspend fun hasEntryFor(day: LocalDate): Boolean = entryDao.hasPersonalEntry(day.year, day)
}
