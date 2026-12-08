package com.tiop.core.engine.normalize

import com.tiop.core.engine.pantry.PantryFood
import javax.inject.Inject
import javax.inject.Singleton

// What separates the foods of a sentence: commas, « et », « and », « puis » and the end of a sentence.
private val Separators = Regex("""[,;.!?]|\s(?:et|and|puis|aussi|also)\s""", RegexOption.IGNORE_CASE)

// The words before a food that are not part of its name: « il y a des », « deux », « une boîte de ». Each is followed
// by a space, or ends with an apostrophe (« d'oignons »), so that « un » is not taken from « une ».
private val Filler = Regex(
    "^(?:(?:" + listOf(
        "il y a", "y a", "j'ai", "there is", "there are", "i have", "we have", "encore", "still", "some", "des",
        "du", "de la", "de l'", "d'", "les", "le", "la", "l'", "une", "un", "deux", "trois", "quatre", "cinq", "an",
        "a", "the", "two", "three", "four", "five", "\\d+", "boîtes?", "boites?", "paquets?", "sachets?", "cans?",
        "tins?", "packs?", "of", "de",
    ).joinToString("|") + ")(?:\\s+|(?<=')))+",
    RegexOption.IGNORE_CASE,
)

/** Default implementation for [PantryParser]. Public so that the app's Hilt modules can bind it. */
@Singleton
class PantryParserImpl @Inject constructor() : PantryParser {
    override fun foodsIn(text: String, aliases: Collection<AliasEntry>): List<PantryFood> {
        val index = AliasIndex(aliases)
        return text.split(Separators)
            .map { it.trim().replace(Filler, "").trim() }
            .filter { it.isNotEmpty() }
            .mapNotNull { piece ->
                index.find(piece)?.first?.ingredientId?.let {
                    PantryFood(ingredientId = it, label = piece.replaceFirstChar { char -> char.uppercase() })
                }
            }
            .distinctBy { it.ingredientId }
    }
}
