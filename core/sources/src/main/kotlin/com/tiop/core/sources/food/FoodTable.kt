package com.tiop.core.sources.food

import com.tiop.core.engine.model.Ingredient
import com.tiop.core.engine.model.IngredientAlias

/**
 * The food composition table, read into Tiop's shape.
 *
 * @property version Raised each time the table changes, so the app imports it again.
 * @property id The table, « fao » or « usda ».
 * @property source The table, such as « FAO/INFOODS WAFCT 2019 ».
 * @property ingredients One ingredient per food, its amounts per 100 g of edible part.
 * @property aliases The English name of each food.
 */
data class FoodTable(
    val version: Int,
    val id: String,
    val source: String,
    val ingredients: List<Ingredient>,
    val aliases: List<IngredientAlias>,
)
