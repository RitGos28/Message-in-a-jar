package com.ritwikg.messageinajar.data

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import java.time.LocalDate
import kotlinx.coroutines.flow.Flow

@Dao
interface EntryDao {
    @Query("SELECT * FROM entries WHERE jarId = :jarId ORDER BY day ASC, createdAt ASC")
    fun entries(jarId: Long): Flow<List<Entry>>

    /** Days with a note in any personal jar, so a streak carries over New Year. */
    @Query("SELECT DISTINCT e.day FROM entries e JOIN jars j ON e.jarId = j.id WHERE j.type = 'PERSONAL'")
    fun personalDays(): Flow<List<LocalDate>>

    @Query("SELECT COUNT(*) FROM entries WHERE jarId = :jarId")
    fun count(jarId: Long): Flow<Int>

    @Query(
        "SELECT EXISTS(SELECT 1 FROM entries e JOIN jars j ON e.jarId = j.id " +
            "WHERE j.type = 'PERSONAL' AND j.year = :year AND e.day = :day)"
    )
    suspend fun hasPersonalEntry(year: Int, day: LocalDate): Boolean

    @Query("SELECT EXISTS(SELECT 1 FROM entries WHERE jarId = :jarId AND createdAt = :createdAt)")
    suspend fun existsAt(jarId: Long, createdAt: Long): Boolean

    @Query(
        "SELECT e.* FROM entries e JOIN jars j ON e.jarId = j.id " +
            "WHERE j.type = 'PERSONAL' ORDER BY e.day ASC, e.createdAt ASC"
    )
    suspend fun allPersonal(): List<Entry>

    @Insert
    suspend fun insert(entry: Entry): Long
}
