package com.tiop.core.engine.normalize

import com.tiop.core.engine.model.Ingredient
import com.tiop.core.engine.source.RawRecipe

/** Turns a recipe of any source into Tiop's shape: ingredients of the composition table, in grams per portion. */
interface RecipeNormalizer {
    /**
     * Reads the [raw] recipe and creates its [NormalizedRecipe], matching its lines through the [aliases] to the
     * [ingredients], then through the [picks] the model made for the names no alias knows (ingredient name as
     * [ParsedLine.name] gives it, to ingredient ID). The lines still unmatched stay as text, for the model or a person.
     */
    fun normalize(
        raw: RawRecipe,
        aliases: Collection<AliasEntry>,
        ingredients: Map<String, Ingredient>,
        picks: Map<String, String> = emptyMap(),
    ): NormalizedRecipe

    /** Returns the ingredient name of each line of the [raw] recipe that no alias of [aliases] knows. */
    fun unmatchedNames(raw: RawRecipe, aliases: Collection<AliasEntry>): Set<String>
}
