package com.tiop.core.sources.food

import kotlinx.serialization.Serializable

/**
 * A food composition table as the asset holds it, made by `tools/fao/convert_wafct.py` or
 * `tools/usda/convert_sr_legacy.py`.
 *
 * @property version Version of the asset; a higher one is imported again over the ingredients in place.
 * @property id The table, « fao » or « usda »: the start of the IDs of its ingredients, such as « fao-04_057 ».
 * @property source Name of the table it comes from.
 * @property foods Its foods.
 */
@Serializable
internal data class FoodTableFile(val version: Int, val id: String, val source: String, val foods: List<FoodTableRow>)
