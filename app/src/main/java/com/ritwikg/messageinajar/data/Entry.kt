package com.ritwikg.messageinajar.data

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey
import java.time.LocalDate

@Entity(
    tableName = "entries",
    foreignKeys = [
        ForeignKey(
            entity = Jar::class,
            parentColumns = ["id"],
            childColumns = ["jarId"],
            onDelete = ForeignKey.CASCADE,
        ),
    ],
    indices = [Index(value = ["jarId", "day"])],
)
data class Entry(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val jarId: Long,
    val day: LocalDate,
    val text: String,
    val mood: Mood?,
    val createdAt: Long,
    val updatedAt: Long,
    /** Time spent typing this note, for Wrapped. 0 for notes from before 1.16. */
    @ColumnInfo(defaultValue = "0") val writingMillis: Long = 0,
)
