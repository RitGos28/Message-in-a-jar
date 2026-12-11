package com.ritwikg.messageinajar.data

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

data class PastJar(val id: Long, val year: Int, val noteCount: Int)

@Dao
interface JarDao {
    @Query("SELECT * FROM jars WHERE type = 'PERSONAL' AND year = :year LIMIT 1")
    suspend fun personal(year: Int): Jar?

    @Query("SELECT * FROM jars WHERE id = :id")
    suspend fun byId(id: Long): Jar?

    /** Returns the new row id, or -1 if a jar with the same (type, year) already exists. */
    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insert(jar: Jar): Long

    @Query(
        "SELECT j.id AS id, j.year AS year, (SELECT COUNT(*) FROM entries e WHERE e.jarId = j.id) AS noteCount " +
            "FROM jars j WHERE j.type = 'PERSONAL' AND j.year < :year ORDER BY j.year DESC"
    )
    fun pastPersonal(year: Int): Flow<List<PastJar>>
}
