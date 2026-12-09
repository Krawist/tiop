package com.tiop.core.engine.text

import com.tiop.core.engine.model.Recipe
import com.tiop.core.engine.model.RecipeText

/**
 * Returns this recipe written in the [language], such as « fr »: its name, lines and steps come from its text in that
 * language, and its own words become one of its [Recipe.texts], so that nothing is lost when it is saved again. The
 * recipe stays as it is when it is already in that language, when its own language is unknown (its words could not
 * be kept), or when it has no complete text in that language.
 */
fun Recipe.inLanguage(language: String): Recipe {
    val own = dish.language
    val text = texts.firstOrNull { it.language == language && it.fits(this) }
    return if (own != null && own != language && text != null) withText(text = text, ownLanguage = own) else this
}

/** Returns whether this text has one line for each line of the [recipe] and one step for each of its steps. */
private fun RecipeText.fits(recipe: Recipe) = lines.size == recipe.ingredients.size && steps.size == recipe.steps.size

/** Returns this recipe in the words of the [text], keeping its own words, written in [ownLanguage], as a text. */
private fun Recipe.withText(text: RecipeText, ownLanguage: String) = copy(
    dish = dish.copy(name = text.name, language = text.language),
    ingredients = ingredients.zip(text.lines) { line, words -> line.copy(text = words) },
    steps = steps.zip(text.steps) { step, words -> step.copy(text = words) },
    texts = texts - text + RecipeText(
        language = ownLanguage,
        name = dish.name,
        lines = ingredients.map { it.text },
        steps = steps.map { it.text },
    ),
)
