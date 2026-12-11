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
                locksOn = JarCalendar.locksOn(year),
                createdAt = System.currentTimeMillis(),
            )
        )
        return checkNotNull(jars.personal(year))
    }

    fun entries(jarId: Long): Flow<List<Entry>> = entryDao.entries(jarId)

    fun entryCount(jarId: Long): Flow<Int> = entryDao.count(jarId)

    fun entryFor(jarId: Long, day: LocalDate): Flow<Entry?> = entryDao.observe(jarId, day)

    suspend fun saveDay(jarId: Long, day: LocalDate, text: String, mood: Mood?) {
        if (text.isBlank()) return
        val now = System.currentTimeMillis()
        entryDao.upsertDay(jarId, day, text, mood, createdAt = now, updatedAt = now)
    }

    /** Legacy import: keeps the original timestamp. */
    internal suspend fun importDay(jarId: Long, day: LocalDate, text: String, createdAt: Long) {
        if (text.isBlank()) return
        entryDao.upsertDay(jarId, day, text, null, createdAt = createdAt, updatedAt = createdAt)
    }

    suspend fun purgeExpired(today: LocalDate): Int = jars.deleteLocked(today)

    suspend fun hasEntryFor(day: LocalDate): Boolean = entryDao.hasPersonalEntry(day.year, day)
}
