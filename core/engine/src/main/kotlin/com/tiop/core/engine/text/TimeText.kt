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
