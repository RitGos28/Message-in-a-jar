package com.ritwikg.messageinajar.data

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey
import java.time.LocalDate

@Entity(tableName = "jars", indices = [Index(value = ["type", "year"], unique = true)])
data class Jar(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val type: JarType,
    val title: String,
    val year: Int?,
    val opensOn: LocalDate,
    /** Unused: jars stay open forever once opened. Kept so the schema doesn't change. */
    val locksOn: LocalDate? = null,
    val createdAt: Long,
)
