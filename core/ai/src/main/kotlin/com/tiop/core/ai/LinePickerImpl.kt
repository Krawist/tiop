package com.tiop.core.ai

import com.tiop.core.data.catalogue.IngredientRepository
import com.tiop.core.data.discover.LinePicker
import com.tiop.core.engine.model.Ingredient
import com.tiop.core.engine.normalize.IngredientCandidates
import javax.inject.Inject
import javax.inject.Singleton

// The foods searched per word of a name, then those the model chooses among.
private const val FOODS_PER_WORD = 20
private const val CANDIDATES = 10

/** Default implementation for [LinePicker], through [IngredientMatcher] once a Claude key is saved. */
@Singleton
internal class LinePickerImpl @Inject constructor(
    private val keys: AiKeyRepository,
    private val ingredients: IngredientRepository,
    private val candidates: IngredientCandidates,
    private val matcher: IngredientMatcher,
) : LinePicker {
    override suspend fun picks(names: Collection<String>): Map<String, String> =
        if (names.isEmpty() || keys.claudeKey() == null) {
            emptyMap()
        } else {
            names.mapNotNull { name -> matcher.pick(line = name, candidates = candidatesOf(name))?.let { name to it } }
                .toMap()
        }

    /** Returns the foods whose names share the most words with the ingredient [name], at most [CANDIDATES]. */
    private suspend fun candidatesOf(name: String): List<Ingredient> {
        val found = name.split(' ').filter { it.length > 2 }
            .flatMap { ingredients.search(text = it, limit = FOODS_PER_WORD) }
            .distinctBy { it.id }
        return candidates.find(name = name, ingredients = found, limit = CANDIDATES)
    }
}
