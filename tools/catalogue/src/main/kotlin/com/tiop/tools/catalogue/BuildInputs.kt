package com.tiop.tools.catalogue

import com.tiop.core.engine.model.Ingredient
import com.tiop.core.engine.model.RecipeText
import com.tiop.core.engine.normalize.AliasEntry

/**
 * What the build matches the recipes with.
 *
 * @property aliases The names recipes use for the foods.
 * @property ingredients The foods of the composition table.
 * @property picks Ingredient names no alias knows, with the ingredient ID chosen for them.
 * @property refused Pairs of dish IDs never to merge, from a past report.
 * @property dropped Dish IDs to leave out, such as a copy of a recipe written for Tiop.
 * @property areas The areas of the dishes to keep, such as « Cameroonian »; a dish of another or no area is left out.
 * @property photoNames Other names to search a photo of a dish by, such as its English name, by dish ID.
 * @property translations The recipes in the other language, French or English, by dish ID.
 */
internal data class BuildInputs(
    val aliases: Collection<AliasEntry>,
    val ingredients: Collection<Ingredient>,
    val picks: Map<String, String>,
    val refused: Collection<Set<String>>,
    val dropped: Set<String>,
    val areas: Set<String>,
    val photoNames: Map<String, List<String>>,
    val translations: Map<String, RecipeText> = emptyMap(),
)
