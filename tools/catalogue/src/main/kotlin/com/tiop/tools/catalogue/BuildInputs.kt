package com.tiop.tools.catalogue

import com.tiop.core.engine.model.Ingredient
import com.tiop.core.engine.normalize.AliasEntry

/**
 * What the build matches the recipes with.
 *
 * @property aliases The names recipes use for the foods.
 * @property ingredients The foods of the composition table.
 * @property picks Ingredient names no alias knows, with the ingredient ID chosen for them.
 * @property refused Pairs of dish IDs never to merge, from a past report.
 */
internal data class BuildInputs(
    val aliases: Collection<AliasEntry>,
    val ingredients: Collection<Ingredient>,
    val picks: Map<String, String>,
    val refused: Collection<Set<String>>,
)
