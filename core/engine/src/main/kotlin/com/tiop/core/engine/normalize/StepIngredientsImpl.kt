package com.tiop.core.engine.normalize

import javax.inject.Inject
import javax.inject.Singleton

// Shorter words, such as « oil » or « egg », are kept; words this short or less say too little: « of », « a ».
private const val MIN_WORD_LETTERS = 3

// Words of an ingredient name that do not tell the ingredient, such as « fresh » in « fresh tomatoes ».
private val QuietWords = setOf(
    "and", "fresh", "large", "small", "medium", "ground", "chopped", "sliced", "diced", "whole", "dried", "frais",
    "fraîche", "grand", "petit", "the", "with", "for",
)

/** Default implementation for [StepIngredients]. */
@Singleton
class StepIngredientsImpl @Inject constructor() : StepIngredients {
    override fun linesOf(step: String, lines: List<String>): List<Int> {
        val stepWords = wordsOf(step)
        return lines.indices.filter { index ->
            val name = parseLine(lines[index]).name
            wordsOf(name).any { it in stepWords }
        }
    }

    /** Returns the words of [text] that may name an ingredient, each also in its singular. */
    private fun wordsOf(text: String): Set<String> = nameKey(text)
        .split(' ')
        .filter { it.length >= MIN_WORD_LETTERS && it !in QuietWords }
        .flatMap { word -> listOf(word) + singularsOf(word) }
        .toSet()
}
