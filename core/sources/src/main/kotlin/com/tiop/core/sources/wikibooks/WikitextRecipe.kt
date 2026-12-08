package com.tiop.core.sources.wikibooks

/**
 * The parts of a Cookbook page that make a recipe, with the wiki markup taken out.
 *
 * @property servings Portions from the infobox, the first number of a range; `null` when it gives none.
 * @property totalMinutes Time from the infobox, in minutes; `null` when it gives none.
 * @property imageFile Name of the image of the infobox, such as « Ndole.jpg »; `null` for none.
 * @property ingredients The ingredient lines, in order.
 * @property steps The steps of the procedure, in order; only the first method when the page gives several.
 */
internal data class WikitextRecipe(
    val servings: Int?,
    val totalMinutes: Int?,
    val imageFile: String?,
    val ingredients: List<String>,
    val steps: List<String>,
)
