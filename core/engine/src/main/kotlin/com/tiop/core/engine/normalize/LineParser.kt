package com.tiop.core.engine.normalize

import com.tiop.core.engine.model.Preparation

// The units recipes use, English and French. A cup is the US one; spoons are level spoons.
private val Units = listOf(
    MeasureUnit(listOf("g", "gr", "gram", "grams", "gramme", "grammes"), UnitKind.Mass, 1.0),
    MeasureUnit(
        listOf("kg", "kilo", "kilos", "kilogram", "kilograms", "kilogramme", "kilogrammes"),
        UnitKind.Mass,
        1_000.0,
    ),
    MeasureUnit(listOf("mg", "milligram", "milligrams"), UnitKind.Mass, 0.001),
    MeasureUnit(listOf("oz", "ounce", "ounces"), UnitKind.Mass, 28.35),
    MeasureUnit(listOf("lb", "lbs", "pound", "pounds"), UnitKind.Mass, 453.6),
    MeasureUnit(listOf("pinch", "pinches", "pincée", "pincées"), UnitKind.Mass, 0.5),
    MeasureUnit(listOf("handful", "handfuls", "poignée", "poignées"), UnitKind.Mass, 30.0),
    MeasureUnit(listOf("bunch", "bunches", "botte", "bottes"), UnitKind.Mass, 100.0),
    MeasureUnit(listOf("ml", "millilitre", "millilitres", "milliliter", "milliliters"), UnitKind.Volume, 1.0),
    MeasureUnit(listOf("cl", "centilitre", "centilitres"), UnitKind.Volume, 10.0),
    MeasureUnit(listOf("dl", "décilitre", "décilitres"), UnitKind.Volume, 100.0),
    MeasureUnit(listOf("l", "litre", "litres", "liter", "liters"), UnitKind.Volume, 1_000.0),
    MeasureUnit(listOf("cup", "cups", "tasse", "tasses", "verre", "verres"), UnitKind.Volume, 240.0),
    MeasureUnit(
        listOf(
            "tablespoon", "tablespoons", "tbsp", "tbs", "tbsps",
            "cuillère à soupe", "cuillères à soupe", "c. à soupe", "c. à s.", "càs", "cs",
        ),
        UnitKind.Volume,
        15.0,
    ),
    MeasureUnit(
        listOf(
            "teaspoon", "teaspoons", "tsp", "tsps",
            "cuillère à café", "cuillères à café", "c. à café", "c. à c.", "càc", "cc",
        ),
        UnitKind.Volume,
        5.0,
    ),
    MeasureUnit(listOf("dash", "dashes", "trait", "traits"), UnitKind.Volume, 0.6),
    MeasureUnit(
        listOf(
            "clove", "cloves", "gousse", "gousses", "piece", "pieces", "pièce", "pièces",
            "unit", "units", "head", "heads",
        ),
        UnitKind.Piece,
        1.0,
    ),
    MeasureUnit(listOf("can", "cans", "tin", "tins", "boîte", "boîtes", "boite", "boites"), UnitKind.Can, 1.0),
)

// Unit names, longest first, so that « cuillère à soupe » wins over « c ».
private val UnitNames = Units.flatMap { unit -> unit.names.map { it to unit } }.sortedByDescending { it.first.length }

private val Fractions = mapOf(
    '½' to "1/2",
    '⅓' to "1/3",
    '⅔' to "2/3",
    '¼' to "1/4",
    '¾' to "3/4",
    '⅛' to "1/8",
    '⅕' to "1/5",
)

// A number: « 1 1/2 », « 3/4 », « 1.5 », « 1,5 » or « 2 ». Fractions come first, or « 3/4 » would be read as 3.
private const val NUMBER = """(?:\d+\s+\d+/\d+|\d+/\d+|\d+(?:[.,]\d+)?)"""
private val Quantity = Regex("""^($NUMBER)(?:\s*(?:-|–|—|to|à|or|ou)\s*($NUMBER))?\s*""", RegexOption.IGNORE_CASE)
private val Linking = Regex("""^(?:of|de|du|des|d['’])\s*""", RegexOption.IGNORE_CASE)
private val Note = Regex("""\(([^)]*)\)""")
private val Optional = Regex("""\b(optional|facultatif|facultative|au goût|to taste)\b""", RegexOption.IGNORE_CASE)
private val Cooked =
    Regex(
        """\b(cooked|boiled|fried|roasted|grilled|steamed|cuit|cuite|bouilli|frit|frite|grillé|grillée)\b""",
        RegexOption.IGNORE_CASE,
    )
private val Raw = Regex("""\b(raw|cru|crue|crus|crues)\b""", RegexOption.IGNORE_CASE)

/**
 * Reads a recipe line, such as « 1 ½ cups rice, washed » or « 2–3 tomates (facultatif) », into its quantity, unit,
 * ingredient, preparation and whether it is optional. A range gives its middle.
 */
internal fun parseLine(text: String): ParsedLine {
    val notes = Note.findAll(text).joinToString(" ") { it.groupValues[1] }
    val withoutNotes = Note.replace(text, " ")
    val spelled = Fractions.entries.fold(withoutNotes) { line, (glyph, fraction) ->
        // « 1½ » becomes « 1 1/2 »: a space keeps the whole number apart.
        line.replace(Regex("""(\d)$glyph"""), "$1 $fraction").replace(glyph.toString(), fraction)
    }.trim()
    val quantityMatch = Quantity.find(spelled)
    val quantity = quantityMatch?.let { match ->
        val low = number(match.groupValues[1])
        val high = match.groupValues[2].takeIf { it.isNotEmpty() }?.let(::number)
        if (high == null) low else (low + high) / 2
    }
    val afterQuantity = quantityMatch?.let { spelled.substring(it.range.last + 1) } ?: spelled
    val unitMatch = UnitNames.firstOrNull { (name, _) -> startsWithWord(afterQuantity, name) }
    val afterUnit = unitMatch?.let { afterQuantity.substring(it.first.length) } ?: afterQuantity
    val ingredient = Linking.replace(afterUnit.trim(), "")
    val name = ingredient.substringBefore(',').trim()
    return ParsedLine(
        quantity = quantity,
        unit = unitMatch?.second?.takeIf { quantity != null },
        name = name.lowercase(),
        preparation = when {
            Raw.containsMatchIn(text) -> Preparation.Raw
            Cooked.containsMatchIn(text) -> Preparation.Cooked
            else -> null
        },
        optional = Optional.containsMatchIn(notes) || Optional.containsMatchIn(withoutNotes),
    )
}

/** Returns the value of a number as recipes write it: « 1,5 », « 3/4 » or « 1 1/2 ». */
private fun number(text: String): Double = text.trim().split(Regex("""\s+""")).sumOf { part ->
    if ('/' in part) {
        val (numerator, denominator) = part.split('/')
        numerator.toDouble() / denominator.toDouble()
    } else {
        part.replace(',', '.').toDouble()
    }
}

/** Returns whether [text] starts with the word or words [word], followed by a space, a dot or nothing. */
private fun startsWithWord(text: String, word: String): Boolean =
    text.startsWith(word, ignoreCase = true) && text.getOrNull(word.length)?.let { !it.isLetter() } != false
