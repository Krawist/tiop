package com.tiop.core.data.food

import kotlinx.serialization.Serializable

/**
 * The food composition table as the asset holds it, made by `tools/fao/convert_wafct.py`.
 *
 * @property version Version of the asset; a higher one is imported again over the ingredients in place.
 * @property source Name of the table it comes from.
 * @property foods Its foods.
 */
@Serializable
internal data class FoodTableFile(val version: Int, val source: String, val foods: List<FoodTableRow>)
