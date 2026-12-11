package com.ritwikg.messageinajar.data

import androidx.room.Dao
import androidx.room.Query
import androidx.room.Transaction
import androidx.room.Upsert
import java.time.LocalDate
import kotlinx.coroutines.flow.Flow

@Dao
abstract class EntryDao {
    @Query("SELECT * FROM entries WHERE jarId = :jarId ORDER BY day ASC")
    abstract fun entries(jarId: Long): Flow<List<Entry>>

    @Query("SELECT COUNT(*) FROM entries WHERE jarId = :jarId")
    abstract fun count(jarId: Long): Flow<Int>

    @Query("SELECT * FROM entries WHERE jarId = :jarId AND day = :day LIMIT 1")
    abstract fun observe(jarId: Long, day: LocalDate): Flow<Entry?>

    @Query("SELECT * FROM entries WHERE jarId = :jarId AND day = :day LIMIT 1")
    abstract suspend fun find(jarId: Long, day: LocalDate): Entry?

    @Query(
        "SELECT EXISTS(SELECT 1 FROM entries e JOIN jars j ON e.jarId = j.id " +
            "WHERE j.type = 'PERSONAL' AND j.year = :year AND e.day = :day)"
    )
    abstract suspend fun hasPersonalEntry(year: Int, day: LocalDate): Boolean

    @Upsert
    abstract suspend fun upsert(entry: Entry)

    /** One note per (jar, day): updates the existing row in place, keeping its id and createdAt. */
    @Transaction
    open suspend fun upsertDay(
        jarId: Long,
        day: LocalDate,
        text: String,
        mood: Mood?,
        createdAt: Long,
        updatedAt: Long,
    ) {
        val existing = find(jarId, day)
        upsert(
            existing?.copy(text = text, mood = mood, updatedAt = updatedAt)
                ?: Entry(
                    jarId = jarId,
                    day = day,
                    text = text,
                    mood = mood,
                    createdAt = createdAt,
                    updatedAt = updatedAt,
                )
        )
    }
}
