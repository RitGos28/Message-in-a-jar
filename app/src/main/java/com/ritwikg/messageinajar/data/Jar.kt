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
    val locksOn: LocalDate?,
    val createdAt: Long,
)
