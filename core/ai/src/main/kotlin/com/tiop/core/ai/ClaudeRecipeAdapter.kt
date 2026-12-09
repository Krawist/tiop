package com.tiop.core.ai

import com.tiop.core.data.adapt.AdaptedRecipe
import com.tiop.core.data.adapt.RecipeAdapter
import com.tiop.core.engine.model.Recipe
import com.tiop.core.engine.source.RawIngredient
import com.tiop.core.engine.source.RawRecipe
import javax.inject.Inject
import javax.inject.Singleton

internal const val ADAPT_INSTRUCTIONS =
    "You adapt recipes for a cooking app used in Cameroon. Rewrite the recipe for the user's wish, such as « sans " +
        "piment », « en 20 minutes » or « avec ce que j'ai ». Never use a food the user keeps out. When the wish is " +
        "about what they have, use the foods of their fridge first. Keep the dish close to the original, change only " +
        "what the wish needs, and give every ingredient line with a quantity and a unit. Write in French. Say what " +
        "changed. Give no nutrition: the app computes it."

/** Default implementation for [RecipeAdapter], through [ClaudeClient]. */
@Singleton
internal class ClaudeRecipeAdapter @Inject constructor(
    private val keys: AiKeyRepository,
    private val claude: ClaudeClient,
) : RecipeAdapter {
    override suspend fun canAdapt(): Boolean = keys.claudeKey() != null

    override suspend fun adapt(
        recipe: Recipe,
        wish: String,
        keptOut: Collection<String>,
        fridge: Collection<String>,
        externalId: String,
    ): AdaptedRecipe? {
        val prompt = buildString {
            appendLine("Wish: $wish")
            appendLine("Kept out: ${keptOut.joinToString().ifEmpty { "nothing" }}")
            appendLine("Fridge: ${fridge.joinToString().ifEmpty { "unknown" }}")
            appendLine()
            appendLine("Recipe: ${recipe.dish.name}, for ${recipe.dish.servings} people")
            recipe.ingredients.forEach { appendLine("- ${it.text}") }
            recipe.steps.forEachIndexed { index, step -> appendLine("${index + 1}. ${step.text}") }
        }
        return claude.ask(instructions = ADAPT_INSTRUCTIONS, prompt = prompt, answerType = AdaptAnswer::class.java)
            ?.let { answer -> AdaptedRecipe(recipe = rawOf(answer, recipe, externalId), changes = answer.changes) }
    }
}

/** Reads Claude's [answer] for the [original] and creates the new [RawRecipe], as [externalId]. */
private fun rawOf(answer: AdaptAnswer, original: Recipe, externalId: String) = RawRecipe(
    source = "adapted",
    externalId = externalId,
    url = original.origins.firstOrNull()?.url.orEmpty(),
    name = answer.name,
    servings = answer.servings.takeIf { it > 0 } ?: original.dish.servings,
    totalMinutes = answer.totalMinutes.takeIf { it > 0 },
    ingredients = answer.ingredients.filter { it.isNotBlank() }
        .map { RawIngredient(text = it.trim(), name = null, measure = null) },
    steps = answer.steps.map { it.trim() }.filter { it.isNotEmpty() },
    area = original.dish.area,
    category = original.dish.category,
    tags = emptySet(),
    photoUrl = original.dish.photoUrl,
    videoUrl = original.dish.videoUrl,
    licence = null,
    attribution = original.dish.name,
    revision = null,
    // The instructions ask Claude to write in French.
    language = "fr",
)
