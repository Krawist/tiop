package com.tiop.core.engine.catalogue

import com.tiop.core.engine.model.Exclusion
import com.tiop.core.engine.model.Recipe
import javax.inject.Inject
import javax.inject.Singleton

/** Default implementation for [ExclusionRules]. Public so that the app's Hilt modules can bind it. */
@Singleton
class ExclusionRulesImpl @Inject constructor() : ExclusionRules {
    override fun brokenBy(recipe: Recipe, exclusions: Collection<Exclusion>): List<Exclusion> =
        exclusions.filter { exclusion ->
            recipe.ingredients.any { line ->
                // A preparation the recipe does not give is not taken for the excluded one: onion in a sauce is cooked.
                line.ingredientId == exclusion.ingredientId &&
                    (exclusion.preparation == null || line.preparation == exclusion.preparation)
            }
        }
}
