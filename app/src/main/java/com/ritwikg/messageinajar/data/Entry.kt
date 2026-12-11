package com.ritwikg.messageinajar.data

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
    indices = [Index(value = ["jarId", "day"], unique = true)],
)
data class Entry(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val jarId: Long,
    val day: LocalDate,
    val text: String,
    val mood: Mood?,
    val createdAt: Long,
    val updatedAt: Long,
)
