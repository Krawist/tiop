package com.tiop.core.ai

import com.tiop.core.data.translate.RecipeTranslator
import com.tiop.core.engine.model.Recipe
import com.tiop.core.engine.model.RecipeText
import javax.inject.Inject
import javax.inject.Singleton

internal const val TRANSLATE_INSTRUCTIONS =
    "You translate recipes for a cooking app used in Cameroon. Say the language the recipe is written in, then give " +
        "it in French and in English. Keep every quantity, unit and number as written, use decimal commas in French " +
        "(« 1,5 kg ») and the abbreviations « c. à soupe » and « c. à café ». Keep the local names of dishes and " +
        "foods, such as ndolé, eru or plantain. In French, speak to the cook with « tu ». Give exactly one line for " +
        "each ingredient line and one step for each step, in the same order."

/** Default implementation for [RecipeTranslator], through [ClaudeClient]. */
@Singleton
internal class ClaudeRecipeTranslator @Inject constructor(
    private val keys: AiKeyRepository,
    private val claude: ClaudeClient,
) : RecipeTranslator {
    override suspend fun translated(recipe: Recipe): Recipe = if (recipe.texts.isEmpty() && keys.claudeKey() != null) {
        claude.ask(
            instructions = TRANSLATE_INSTRUCTIONS,
            prompt = promptOf(recipe),
            answerType = TranslationAnswer::class.java,
        )
            ?.let { recipe.withAnswer(it) }
            ?: recipe
    } else {
        recipe
    }
}

/** Writes the [recipe] as Claude reads it: its name, its numbered lines, then its numbered steps. */
private fun promptOf(recipe: Recipe) = buildString {
    appendLine("Name: ${recipe.dish.name}")
    appendLine("Ingredient lines:")
    recipe.ingredients.forEachIndexed { index, line -> appendLine("${index + 1}. ${line.text}") }
    appendLine("Steps:")
    recipe.steps.forEachIndexed { index, step -> appendLine("${index + 1}. ${step.text}") }
}

/**
 * Returns this recipe with the texts of Claude's [answer] that are not in its own language, which it then knows; a text
 * with a line or a step more or less than the recipe is left out.
 */
private fun Recipe.withAnswer(answer: TranslationAnswer): Recipe {
    val own = dish.language ?: answer.language.trim().lowercase()
    val texts = listOf(
        RecipeText(language = FRENCH, name = answer.frenchName, lines = answer.frenchLines, steps = answer.frenchSteps),
        RecipeText(
            language = ENGLISH,
            name = answer.englishName,
            lines = answer.englishLines,
            steps = answer.englishSteps,
        ),
    ).filter { it.language != own && it.lines.size == ingredients.size && it.steps.size == steps.size }
    return copy(dish = dish.copy(language = own), texts = texts)
}

private const val FRENCH = "fr"
private const val ENGLISH = "en"
