package com.tiop.core.sources.importing

import kotlinx.serialization.SerializationException
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonArray
import kotlinx.serialization.json.JsonElement
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.JsonPrimitive
import kotlinx.serialization.json.contentOrNull

// The readers of schema.org data in JSON-LD, which a recipe page gives.

/** Reads one JSON-LD block, [json], and returns the schema.org `Recipe` objects it holds, in a graph or a list. */
internal fun recipesIn(json: String): List<JsonObject> = try {
    objectsOf(Json.parseToJsonElement(json.trim())).filter { it.isRecipe() }
} catch (e: SerializationException) {
    // A site with broken JSON-LD is read by the model instead.
    System.err.println("A JSON-LD block cannot be read: ${e.message}")
    emptyList()
}

/** Returns every object of [element]: itself, the items of a list, and the objects of an `@graph`. */
internal fun objectsOf(element: JsonElement): List<JsonObject> = when (element) {
    is JsonArray -> element.flatMap(::objectsOf)
    is JsonObject -> listOf(element) + (element["@graph"]?.let(::objectsOf) ?: emptyList())
    else -> emptyList()
}

/** Returns whether this object is a recipe: its `@type` is « Recipe », alone or among others. */
internal fun JsonObject.isRecipe(): Boolean = when (val type = this["@type"]) {
    is JsonPrimitive -> type.contentOrNull == "Recipe"
    is JsonArray -> type.any { (it as? JsonPrimitive)?.contentOrNull == "Recipe" }
    else -> false
}

/** Returns the text of the property [key], read through lists; `null` when it has none. */
internal fun JsonObject.text(key: String): String? =
    this[key]?.let(::firstText)?.let(::plainText)?.takeIf { it.isNotEmpty() }

/** Returns the texts of the property [key], a list or a single text, without the empty ones. */
internal fun JsonObject.texts(key: String): List<String> = when (val value = this[key]) {
    is JsonArray -> value.mapNotNull { (it as? JsonPrimitive)?.contentOrNull?.let(::plainText) }
    is JsonPrimitive -> listOfNotNull(value.contentOrNull?.let(::plainText))
    else -> emptyList()
}.filter { it.isNotEmpty() }

/** Returns the first text of [element]: itself, or the first item of a list. */
internal fun firstText(element: JsonElement): String? = when (element) {
    is JsonPrimitive -> element.contentOrNull
    is JsonArray -> element.firstNotNullOfOrNull(::firstText)
    else -> null
}

/** Reads the steps of `recipeInstructions`: texts, `HowToStep`s, or `HowToSection`s of steps, in order. */
internal fun stepsOf(element: JsonElement?): List<String> = when (element) {
    is JsonPrimitive -> element.contentOrNull?.let(::plainText)?.split(Regex("""\n+|(?<=\.)\s+(?=\d+\.)"""))
        ?.map { it.trim() }?.filter { it.isNotEmpty() }.orEmpty()
    is JsonArray -> element.flatMap(::stepsOf)
    is JsonObject -> element["itemListElement"]?.let(::stepsOf)
        ?: listOfNotNull(element.text("text") ?: element.text("name"))
    else -> emptyList()
}

/** Returns the address of the picture of `image`: a text, a list, or an `ImageObject`. */
internal fun imageOf(element: JsonElement): String? = when (element) {
    is JsonPrimitive -> element.contentOrNull
    is JsonArray -> element.firstNotNullOfOrNull(::imageOf)
    is JsonObject -> element["url"]?.let(::firstText)
    else -> null
}

/** Returns the name of `author`: a text, a list, or a `Person` or `Organization`. */
internal fun authorOf(element: JsonElement): String? = when (element) {
    is JsonPrimitive -> element.contentOrNull
    is JsonArray -> element.firstNotNullOfOrNull(::authorOf)
    is JsonObject -> element.text("name")
    else -> null
}
