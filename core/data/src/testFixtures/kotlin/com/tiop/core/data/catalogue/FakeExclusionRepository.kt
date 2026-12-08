package com.tiop.core.data.catalogue

import com.tiop.core.engine.model.Exclusion
import com.tiop.core.engine.model.Preparation
import kotlinx.coroutines.flow.MutableStateFlow

/** An [ExclusionRepository] in memory, which names each ingredient after its identifier, for other modules' tests. */
class FakeExclusionRepository : ExclusionRepository {
    override val exclusions = MutableStateFlow<List<Exclusion>>(emptyList())

    override suspend fun add(ingredientId: String, preparation: Preparation?) {
        val exclusion = Exclusion(ingredientId = ingredientId, ingredientName = ingredientId, preparation = preparation)
        if (exclusion !in exclusions.value) exclusions.value += exclusion
    }

    override suspend fun remove(ingredientId: String, preparation: Preparation?) {
        exclusions.value =
            exclusions.value.filterNot { it.ingredientId == ingredientId && it.preparation == preparation }
    }
}
