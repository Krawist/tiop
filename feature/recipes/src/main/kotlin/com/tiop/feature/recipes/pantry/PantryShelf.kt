package com.tiop.feature.recipes.pantry

import com.tiop.core.engine.pantry.PantryGroup
import com.tiop.core.engine.pantry.PantryItem

/**
 * One group of « Ton frigo ».
 *
 * @property group The group, such as « Protéines ».
 * @property items Its foods, by label.
 */
internal data class PantryShelf(val group: PantryGroup, val items: List<PantryItem>)
