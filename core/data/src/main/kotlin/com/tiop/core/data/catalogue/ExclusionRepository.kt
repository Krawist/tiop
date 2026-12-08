package com.tiop.core.data.catalogue

import com.tiop.core.engine.model.Exclusion
import com.tiop.core.engine.model.Preparation
import kotlinx.coroutines.flow.Flow

/** The foods the user never wants in a dish, from « Jamais dans mes plats ». */
interface ExclusionRepository {
    /** The exclusions, by the name of their ingredient, again after each change. */
    val exclusions: Flow<List<Exclusion>>

    /** Excludes the ingredient [ingredientId], only in [preparation], or in every form when it is `null`. */
    suspend fun add(ingredientId: String, preparation: Preparation?)

    /** Removes the exclusion of [ingredientId] in [preparation]. */
    suspend fun remove(ingredientId: String, preparation: Preparation?)
}
