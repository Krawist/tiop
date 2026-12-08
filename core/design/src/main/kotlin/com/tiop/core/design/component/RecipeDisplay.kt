package com.tiop.core.design.component

/**
 * What a [TiopRecipeCard] or a [TiopRecipeRow] shows of a dish.
 *
 * @property title The name of the dish.
 * @property photoUrl Its photo; `null` for none.
 * @property meta The line under the name, such as « 20 min · TheMealDB ».
 * @property cookDescription What the cooking button does, read by TalkBack, such as « Cuisiner Ndolé ».
 */
data class RecipeDisplay(val title: String, val photoUrl: String?, val meta: String, val cookDescription: String)
