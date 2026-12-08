package com.tiop.core.data.database

import androidx.room.TypeConverter
import java.time.DayOfWeek
import java.time.Instant
import java.time.LocalDate

/** Column types Room does not store natively. */
internal class DatabaseConverters {
    // Days of the week, as their ISO numbers separated by commas (Monday is 1): « 1,3,5 ».
    @TypeConverter
    fun daysToText(days: Set<DayOfWeek>): String = days.sorted().joinToString(separator = ",") { it.value.toString() }

    @TypeConverter
    fun textToDays(text: String): Set<DayOfWeek> =
        if (text.isEmpty()) emptySet() else text.split(",").map { DayOfWeek.of(it.toInt()) }.toSet()

    // Tags, separated by the unit separator character, which no tag contains.
    @TypeConverter
    fun tagsToText(tags: Set<String>): String = tags.joinToString(separator = TAG_SEPARATOR)

    @TypeConverter
    fun textToTags(text: String): Set<String> = if (text.isEmpty()) emptySet() else text.split(TAG_SEPARATOR).toSet()

    // Moments, as milliseconds since 1970-01-01 UTC, so a range of time is a range of numbers.
    @TypeConverter
    fun instantToMillis(instant: Instant): Long = instant.toEpochMilli()

    @TypeConverter
    fun millisToInstant(millis: Long): Instant = Instant.ofEpochMilli(millis)

    // Days, as ISO text « 2026-12-08 », which sorts like the days.
    @TypeConverter
    fun dateToText(date: LocalDate): String = date.toString()

    @TypeConverter
    fun textToDate(text: String): LocalDate = LocalDate.parse(text)

    private companion object {
        const val TAG_SEPARATOR = "\u001F"
    }
}
