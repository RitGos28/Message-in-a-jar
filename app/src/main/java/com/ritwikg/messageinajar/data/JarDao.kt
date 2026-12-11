package com.ritwikg.messageinajar.data

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import java.time.LocalDate

@Dao
interface JarDao {
    @Query("SELECT * FROM jars WHERE type = 'PERSONAL' AND year = :year LIMIT 1")
    suspend fun personal(year: Int): Jar?

    /** Returns the new row id, or -1 if a jar with the same (type, year) already exists. */
    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insert(jar: Jar): Long

    @Query("DELETE FROM jars WHERE locksOn IS NOT NULL AND locksOn <= :today")
    suspend fun deleteLocked(today: LocalDate): Int
}
