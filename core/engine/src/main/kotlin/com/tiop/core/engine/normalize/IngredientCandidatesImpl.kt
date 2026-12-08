package com.tiop.core.engine.normalize

import com.tiop.core.engine.model.Ingredient
import javax.inject.Inject
import javax.inject.Singleton

// Words that say nothing of the food, such as « fresh » in « fresh tomatoes ».
private val QuietWords = setOf(
    "a", "and", "au", "aux", "de", "des", "du", "en", "et", "for", "fresh", "frais", "fraiche", "la", "large", "le",
    "les", "medium", "of", "or", "small", "the", "to", "with",
)

/**
 * Default implementation for [IngredientCandidates]. Public so that the app's Hilt modules and the tools can use it.
 */
@Singleton
class IngredientCandidatesImpl @Inject constructor() : IngredientCandidates {
    override fun find(name: String, ingredients: Collection<Ingredient>, limit: Int): List<Ingredient> {
        val words = wordsOf(name)
        return ingredients
            .map { it to wordsOf(it.name).intersect(words).size }
            .filter { (_, shared) -> shared > 0 }
            .sortedWith(compareByDescending<Pair<Ingredient, Int>> { it.second }.thenBy { it.first.name.length })
            .take(limit)
            .map { it.first }
    }

    /** Returns the words of the food [name] that say what it is, each in its singular. */
    private fun wordsOf(name: String): Set<String> = nameKey(name)
        .split(' ', ',')
        .filter { it.length > 1 && it !in QuietWords }
        .map { word -> singularsOf(word).firstOrNull { it.length > 2 } ?: word }
        .toSet()
}
