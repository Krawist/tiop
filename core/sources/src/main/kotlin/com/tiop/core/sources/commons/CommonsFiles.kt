package com.tiop.core.sources.commons

import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.JsonPrimitive
import kotlinx.serialization.json.contentOrNull
import kotlinx.serialization.json.intOrNull
import kotlinx.serialization.json.jsonArray
import kotlinx.serialization.json.jsonObject

private val Tags = Regex("<[^>]*>")
private val Spaces = Regex("""\s+""")
private val Entities = mapOf(
    "&quot;" to "\"",
    "&#39;" to "'",
    "&lt;" to "<",
    "&gt;" to ">",
    "&nbsp;" to " ",
    // Last, so that « &amp;lt; » stays « &lt; ».
    "&amp;" to "&",
)

/**
 * Reads the answer of a search of Commons files with their image information, and creates one [CommonsFile] per file
 * that has an image; an answer without results gives none.
 */
internal fun commonsFilesOf(answer: String): List<CommonsFile> =
    (Json.parseToJsonElement(answer).jsonObject["query"] as? JsonObject)?.get("pages")?.jsonArray.orEmpty()
        .mapNotNull { page -> commonsFileOf(page.jsonObject) }

/** Reads one page of a search answer and creates its [CommonsFile]; `null` when it has no image. */
private fun commonsFileOf(page: JsonObject): CommonsFile? {
    val info = page["imageinfo"]?.jsonArray?.firstOrNull()?.jsonObject
    val metadata = info?.get("extmetadata") as? JsonObject
    val image = info?.text("thumburl") ?: info?.text("url")
    val pageUrl = info?.text("descriptionurl")
    return if (info != null && image != null && pageUrl != null) {
        CommonsFile(
            title = page.text("title").orEmpty(),
            description = metadata?.metadata("ImageDescription")?.let(::plainText).orEmpty(),
            mime = info.text("mime").orEmpty(),
            // Commons adds tracking words after the address, which the image does not need.
            imageUrl = image.substringBefore('?'),
            pageUrl = pageUrl,
            author = metadata?.metadata("Artist")?.let(::plainText)?.takeIf { it.isNotEmpty() },
            licence = metadata?.metadata("LicenseShortName")?.let(::plainText).orEmpty(),
            rank = (page["index"] as? JsonPrimitive)?.intOrNull ?: Int.MAX_VALUE,
        )
    } else {
        null
    }
}

/** Returns the text of the [field] of this object; `null` when it has none. */
private fun JsonObject.text(field: String): String? = (this[field] as? JsonPrimitive)?.contentOrNull

/** Returns the value of the metadata [name] of this file; `null` when it has none. */
private fun JsonObject.metadata(name: String): String? = (this[name] as? JsonObject)?.text("value")

/** Returns [html] as plain text: without tags, with its usual entities read, on one line. */
private fun plainText(html: String): String = Entities.entries
    .fold(html.replace(Tags, " ")) { text, (entity, character) -> text.replace(entity, character) }
    .replace(Spaces, " ")
    .trim()
