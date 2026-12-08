package com.tiop.core.data.catalogue

import com.tiop.core.engine.model.Exclusion
import com.tiop.core.engine.model.Preparation
import kotlinx.coroutines.flow.Flow

/** The foods the user never wants in a dish, from « Jamais dans mes plats ». */
interface ExclusionRepository {
    /** The exclusions, by the name of their ingredient, again after each change. */
    val exclusions: Flow<List<Exclusion>>

    /**
     * Excludes the ingredients [ingredientIds] under the food [group] the user chose, such as « Piment » for its
     * fresh, dried and ground variants; only in [preparation], or in every form when it is `null`.
     */
    suspend fun add(ingredientIds: Collection<String>, preparation: Preparation?, group: String)

    /** Lets the [exclusions] back into the dishes. */
    suspend fun remove(exclusions: Collection<Exclusion>)
}
