package com.ritwikg.messageinajar.data

import androidx.room.TypeConverter
import java.time.LocalDate

/** Dates are stored as ISO yyyy-MM-dd strings, so SQL string comparison matches date order. */
class Converters {
    @TypeConverter
    fun fromDate(date: LocalDate?): String? = date?.toString()

    @TypeConverter
    fun toDate(value: String?): LocalDate? = value?.let(LocalDate::parse)
}
