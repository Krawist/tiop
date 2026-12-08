package com.tiop.core.sources.importing

import java.time.Duration
import java.time.format.DateTimeParseException

private const val SECONDS_PER_MINUTE = 60
private val Tag = Regex("""<[^>]+>""")
private val Spaces = Regex("""\s+""")

/** Reads an ISO 8601 duration such as « PT1H30M » and returns its minutes; `null` when it is not one or is zero. */
internal fun minutesOf(duration: String): Int? = try {
    Duration.parse(duration).seconds.div(SECONDS_PER_MINUTE).toInt().takeIf { it > 0 }
} catch (e: DateTimeParseException) {
    System.err.println("Not a duration: $duration (${e.message})")
    null
}

/** Returns the [html] as plain text: no tags, the usual entities read, single spaces. */
internal fun plainText(html: String): String = html
    .replace(Tag, " ")
    .replace("&nbsp;", " ")
    .replace("&lt;", "<")
    .replace("&gt;", ">")
    .replace("&quot;", "\"")
    .replace("&#39;", "'")
    .replace("&#039;", "'")
    .replace("&apos;", "'")
    .replace("&amp;", "&")
    .replace(Spaces, " ")
    .trim()
