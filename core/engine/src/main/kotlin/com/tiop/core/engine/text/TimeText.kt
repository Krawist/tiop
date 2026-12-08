package com.tiop.core.engine.text

import java.time.LocalTime

private const val HOURS_PER_DAY = 24
private const val MINUTES_PER_HOUR = 60

// A time as people write it: « 7:45 », « 07h45 », « 13 h 30 », « 7.45 » or « 7h ».
private val TimeWords = Regex("""^(\d{1,2})\s*(?:[:hH.]\s*(\d{2})?)?$""")

/** Reads a time as people write it, such as « 13h30 » or « 7 h »; `null` when the [text] is not one. */
fun parseTime(text: String): LocalTime? = TimeWords.matchEntire(text.trim())?.let { match ->
    val hour = match.groupValues[1].toInt()
    val minute = match.groupValues[2].ifEmpty { "0" }.toInt()
    if (hour < HOURS_PER_DAY && minute < MINUTES_PER_HOUR) LocalTime.of(hour, minute) else null
}

// The two times of a range, such as « 7:00 - 22:00 », « 7h à 22h » or « 18:00 to 2:00 ».
private val RangeSeparator = Regex("""\s*(?:-|–|à|to)\s*""")
private const val RANGE_PARTS = 2

/** Reads a range of two times, such as « 14:00 - 17:00 »; `null` when the [text] is not one. */
fun parseTimeRange(text: String): Pair<LocalTime, LocalTime>? = text.trim().split(RangeSeparator)
    .takeIf { it.size == RANGE_PARTS }
    ?.map(::parseTime)
    ?.let { (from, to) -> if (from != null && to != null) from to to else null }
