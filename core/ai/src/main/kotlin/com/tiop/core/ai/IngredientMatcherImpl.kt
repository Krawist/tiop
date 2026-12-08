package com.tiop.core.ai

import com.tiop.core.engine.model.Ingredient
import javax.inject.Inject
import javax.inject.Singleton

internal const val MATCH_INSTRUCTIONS =
    "You match one ingredient line of a recipe to a food of a food composition table. You get the line and numbered " +
        "foods. Answer the number of the food the line names, as it is bought and before cooking, or 0 when none " +
        "of them is that food. A close variety is fine; a different food is not."

/** Default implementation for [IngredientMatcher], through [ClaudeClient]. */
@Singleton
internal class IngredientMatcherImpl @Inject constructor(private val claude: ClaudeClient) : IngredientMatcher {
    override suspend fun pick(line: String, candidates: List<Ingredient>): String? = candidates
        .takeIf { it.isNotEmpty() }
        ?.let {
            val prompt = buildString {
                appendLine("Line: $line")
                appendLine("Foods:")
                candidates.forEachIndexed { index, candidate -> appendLine("${index + 1}. ${candidate.name}") }
            }
            claude.ask(instructions = MATCH_INSTRUCTIONS, prompt = prompt, answerType = IngredientPick::class.java)
        }
        // A number outside the list is read as « none »: the schema cannot restrict it to the candidates.
        ?.let { answer -> candidates.getOrNull(answer.number - 1)?.id }
}
