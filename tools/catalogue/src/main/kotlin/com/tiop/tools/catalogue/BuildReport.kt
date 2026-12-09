package com.tiop.tools.catalogue

import com.tiop.core.engine.merge.RecipeMerge
import com.tiop.core.engine.normalize.LineMatch

/**
 * What a build of the catalogue did, for a person to review.
 *
 * @property recipesBySource How many recipes each source gave, by source ID.
 * @property leftOut How many recipes were left out, of an area not kept or in the list of recipes to drop.
 * @property skippedPages Pages a source could not read, with why.
 * @property unmatched Lines no alias nor pick matched.
 * @property lowConfidence Lines matched through part of their name only.
 * @property servingsAssumed Dishes whose source gave no servings, so 4 were assumed.
 * @property merges What was merged into what.
 * @property completeIds Dishes whose every line has an ingredient and grams, so their nutrition is complete.
 * @property cameroonian The name of each Cameroonian dish of the catalogue, by dish ID.
 * @property photosFound How many recipes got a photo from Wikimedia Commons, their source having none.
 * @property withoutPhoto The recipes left out because no photo of them was found.
 * @property untranslated The recipes of the catalogue without their text in the other language, French or English.
 * @property total How many recipes the catalogue holds.
 */
internal data class BuildReport(
    val recipesBySource: Map<String, Int>,
    val leftOut: Int,
    val skippedPages: List<String>,
    val unmatched: List<LineMatch>,
    val lowConfidence: List<LineMatch>,
    val servingsAssumed: List<String>,
    val merges: List<RecipeMerge>,
    val completeIds: Set<String>,
    val cameroonian: Map<String, String>,
    val photosFound: Int,
    val withoutPhoto: List<NoPhotoRecipe>,
    val untranslated: List<NoPhotoRecipe> = emptyList(),
    val total: Int,
)
