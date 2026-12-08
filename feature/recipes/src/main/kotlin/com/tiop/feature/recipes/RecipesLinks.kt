package com.tiop.feature.recipes

import com.tiop.feature.recipes.importing.ImportRequest

/**
 * What « Recettes » opens.
 *
 * @property onOpenRecipe Opens the page of a dish.
 * @property onCook Starts cooking a dish.
 * @property onOpenPantry Opens « Ton frigo ».
 * @property onImport Opens « Importer une recette » for a link or a photo.
 */
internal data class RecipesLinks(
    val onOpenRecipe: (String) -> Unit,
    val onCook: (String) -> Unit,
    val onOpenPantry: () -> Unit,
    val onImport: (ImportRequest) -> Unit,
)
