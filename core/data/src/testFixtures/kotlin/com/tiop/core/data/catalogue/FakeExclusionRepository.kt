package com.tiop.core.data.catalogue

import com.tiop.core.engine.model.Exclusion
import com.tiop.core.engine.model.Preparation
import kotlinx.coroutines.flow.MutableStateFlow

/** An [ExclusionRepository] in memory, which names each ingredient after its identifier, for other modules' tests. */
class FakeExclusionRepository : ExclusionRepository {
    override val exclusions = MutableStateFlow<List<Exclusion>>(emptyList())

    override suspend fun add(ingredientIds: Collection<String>, preparation: Preparation?, group: String) {
        val added = ingredientIds.map {
            Exclusion(ingredientId = it, ingredientName = it, preparation = preparation, group = group)
        }
        exclusions.value = exclusions.value.filterNot { old ->
            added.any { it.ingredientId == old.ingredientId && it.preparation == old.preparation }
        } + added
    }

    override suspend fun remove(exclusions: Collection<Exclusion>) {
        this.exclusions.value -= exclusions.toSet()
    }
}
