package com.tiop.core.sources.wikibooks

// Sections of a Cookbook page, by their level-2 heading.
private val IngredientsHeading = Regex("""^==\s*Ingredients\s*==\s*$""", RegexOption.IGNORE_CASE)
private val ProcedureHeading = Regex(
    """^==\s*(Procedure|Directions|Preparation|Method|Instructions)\s*==\s*$""",
    RegexOption.IGNORE_CASE,
)
private val SectionHeading = Regex("""^==[^=].*==\s*$""")
private val SubHeading = Regex("""^(={3,})\s*(.*?)\s*={3,}\s*$""")
private val MethodHeading = Regex("""^(method|variation|option)\b""", RegexOption.IGNORE_CASE)

// Fields of the infobox « Recipe summary ».
private val InfoboxField = Regex("""^\|\s*(\w+)\s*=\s*(.*)$""")
private val ImageFile = Regex("""\[\[(?:File|Image):([^|\]]+)""", RegexOption.IGNORE_CASE)
private val FirstNumber = Regex("""\d+""")
private val Hours = Regex("""(\d+(?:[.,]\d+)?)\s*(?:hours?|hrs?|h)\b""", RegexOption.IGNORE_CASE)
private val Minutes = Regex("""(\d+)\s*(?:minutes?|mins?)\b""", RegexOption.IGNORE_CASE)
private const val MINUTES_PER_HOUR = 60

/**
 * Reads the wikitext of a Cookbook page and creates its [WikitextRecipe]: the infobox, the ingredient list and the
 * procedure. Returns `null` when the ingredients or the procedure cannot be found: such a page is skipped, never
 * guessed. Parsing the ingredient lines themselves is the normalizer's job.
 */
internal fun parseWikitextRecipe(wikitext: String): WikitextRecipe? {
    val lines = wikitext.lines().map { it.trim() }
    val infobox = infobox(lines)
    val ingredientLines = section(lines, IngredientsHeading)
    val ingredients = ingredientLines.filter { it.startsWith("*") }.map { clean(it.trimStart('*')) } +
        tableIngredients(ingredientLines)
    val steps = procedure(section(lines, ProcedureHeading))
    return if (ingredients.isNotEmpty() && steps.isNotEmpty()) {
        WikitextRecipe(
            servings = infobox["servings"]?.let { FirstNumber.find(it)?.value?.toInt() },
            totalMinutes = infobox["time"]?.let(::minutes),
            imageFile = infobox["image"]?.let { ImageFile.find(it)?.groupValues?.get(1)?.trim() },
            ingredients = ingredients.filter { it.isNotEmpty() },
            steps = steps,
        )
    } else {
        null
    }
}

// Columns of an ingredient table, the most precise quantity first.
private val QuantityColumns = listOf("weight", "volume", "count", "quantity", "amount")
private val Dashes = setOf("", "-", "–", "—")

/**
 * Returns the ingredients of a table, such as « ! Ingredient !! Count !! Volume !! Weight », each written as its
 * quantity then its name: the weight when the row has one, else the volume, else the count.
 */
private fun tableIngredients(lines: List<String>): List<String> {
    val header = lines.firstOrNull { it.startsWith("!") }
        ?.trimStart('!')
        ?.split("!!")
        ?.map { clean(it).lowercase() }
        .orEmpty()
    val quantities = QuantityColumns.mapNotNull { name -> header.indexOf(name).takeIf { it >= 0 } }
    return lines
        .filter { it.startsWith("|") && !it.startsWith("|-") && !it.startsWith("|}") }
        .map { row -> row.trimStart('|').split("||").map(::clean) }
        .filter { it.isNotEmpty() && it[0].isNotEmpty() }
        .map { cells ->
            val quantity = quantities.firstNotNullOfOrNull { index ->
                cells.getOrNull(index)?.takeUnless { it in Dashes }
            }
            listOfNotNull(quantity, cells[0]).joinToString(" ")
        }
}

/** Returns the fields of the infobox « Recipe summary », by name in lower case. */
private fun infobox(lines: List<String>): Map<String, String> {
    val start = lines.indexOfFirst { it.contains("{{Recipe summary", ignoreCase = true) }
    return if (start < 0) {
        emptyMap()
    } else {
        lines.drop(start + 1)
            .takeWhile { !it.startsWith("}}") }
            .mapNotNull { InfoboxField.find(it) }
            .associate { it.groupValues[1].lowercase() to it.groupValues[2].trim() }
    }
}

/** Returns the lines of the section under the level-2 [heading], up to the next level-2 heading. */
private fun section(lines: List<String>, heading: Regex): List<String> {
    val start = lines.indexOfFirst { heading.matches(it) }
    return if (start < 0) emptyList() else lines.drop(start + 1).takeWhile { !SectionHeading.matches(it) }
}

/**
 * Returns the numbered steps of a procedure. When it gives several methods (« Method 1 », « Method 2 »), only the
 * first one is kept, with the parts that are not methods, such as « Water fufu ».
 */
private fun procedure(lines: List<String>): List<String> {
    var methodSeen = false
    var skipping = false
    val steps = mutableListOf<String>()
    lines.forEach { line ->
        val heading = SubHeading.find(line)?.groupValues?.get(2)
        when {
            heading != null && MethodHeading.containsMatchIn(heading) -> {
                skipping = methodSeen
                methodSeen = true
            }
            heading != null -> skipping = false
            !skipping && line.startsWith("#") -> steps += clean(line.trimStart('#', ':', '*'))
        }
    }
    return steps.filter { it.isNotEmpty() }
}

/** Returns the minutes of a time written in words, such as « 1 hour and 10 minutes »; `null` when it has none. */
private fun minutes(time: String): Int? {
    val hours = Hours.find(time)?.groupValues?.get(1)?.replace(',', '.')?.toDouble()
    val minutes = Minutes.find(time)?.groupValues?.get(1)?.toInt()
    return if (hours == null && minutes == null) {
        null
    } else {
        ((hours ?: 0.0) * MINUTES_PER_HOUR).toInt() + (minutes ?: 0)
    }
}

/**
 * Returns [text] without its wiki markup: links keep their label (`[[Cookbook:Beef|beef]]` gives « beef »), and
 * references, templates, bold, italics and HTML tags go.
 */
internal fun clean(text: String): String = text
    .replace(Regex("""<ref[^>]*/>"""), "")
    .replace(Regex("""<ref[^>]*>.*?</ref>"""), "")
    .replace(Regex("""\{\{[^{}]*\}\}"""), "")
    .replace(Regex("""\[\[https?://\S+\s([^\]]*)\]\]"""), "$1")
    .replace(Regex("""\[\[(?:[^|\]]*\|)?([^\]]*)\]\]"""), "$1")
    .replace(Regex("""\[https?://\S+\s([^\]]*)\]"""), "$1")
    .replace(Regex("""'{2,}"""), "")
    .replace(Regex("""<[^>]+>"""), "")
    .replace(Regex("""\s+"""), " ")
    .trim()
