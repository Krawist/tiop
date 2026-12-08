package com.tiop.core.engine.catalogue

import com.tiop.core.engine.model.DishIngredient
import com.tiop.core.engine.model.Exclusion
import javax.inject.Inject
import javax.inject.Singleton

/** Default implementation for [ExclusionRules]. Public so that the app's Hilt modules can bind it. */
@Singleton
class ExclusionRulesImpl @Inject constructor() : ExclusionRules {
    override fun brokenBy(ingredients: Collection<DishIngredient>, exclusions: Collection<Exclusion>): List<Exclusion> =
        exclusions.filter { exclusion ->
            ingredients.any { line ->
                // A preparation the recipe does not give is not taken for the excluded one: onion in a sauce is cooked.
                line.ingredientId == exclusion.ingredientId &&
                    (exclusion.preparation == null || line.preparation == exclusion.preparation)
            }
        }
}
