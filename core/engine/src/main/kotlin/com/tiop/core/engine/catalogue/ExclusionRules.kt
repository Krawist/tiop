package com.tiop.core.engine.catalogue

import com.tiop.core.engine.model.Exclusion
import com.tiop.core.engine.model.Recipe

/** Whether a recipe holds a food the user never wants: a hard filter of the suggestion and of « Pour toi ». */
interface ExclusionRules {
    /** Returns the [exclusions] the [recipe] breaks, in their order; empty when it breaks none. */
    fun brokenBy(recipe: Recipe, exclusions: Collection<Exclusion>): List<Exclusion>
}
