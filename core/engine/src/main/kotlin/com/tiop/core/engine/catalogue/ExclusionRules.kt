package com.tiop.core.engine.catalogue

import com.tiop.core.engine.model.DishIngredient
import com.tiop.core.engine.model.Exclusion

/** Whether a recipe holds a food the user never wants: a hard filter of the suggestion and of « Pour toi ». */
interface ExclusionRules {
    /** Returns the [exclusions] that the [ingredients] of a dish break, in their order; empty when they break none. */
    fun brokenBy(ingredients: Collection<DishIngredient>, exclusions: Collection<Exclusion>): List<Exclusion>
}
