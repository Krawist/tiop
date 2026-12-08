package com.tiop.core.data.database

import androidx.room.TypeConverter
import java.time.DayOfWeek

/** Column types Room does not store natively. */
internal class DatabaseConverters {
    // Days of the week, as their ISO numbers separated by commas (Monday is 1): « 1,3,5 ».
    @TypeConverter
    fun daysToText(days: Set<DayOfWeek>): String = days.sorted().joinToString(separator = ",") { it.value.toString() }

    @TypeConverter
    fun textToDays(text: String): Set<DayOfWeek> =
        if (text.isEmpty()) emptySet() else text.split(",").map { DayOfWeek.of(it.toInt()) }.toSet()
}
