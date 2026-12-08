package com.tiop.core.data.pantry

import com.tiop.core.engine.pantry.PantryItem
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.map

/** A [PantryRepository] in memory that remembers the dishes cooked, for the tests of other modules. */
class FakePantryRepository : PantryRepository {
    /** The dishes given to [useUp], in order. */
    val usedUp = mutableListOf<String>()

    /** The saved foods, by ingredient. */
    val saved = MutableStateFlow<Map<String, PantryItem>>(emptyMap())

    override val items: Flow<List<PantryItem>> = saved.map { it.values.sortedBy { item -> item.label } }

    override suspend fun save(items: Collection<PantryItem>) {
        saved.value += items.associateBy { it.ingredientId }
    }

    override suspend fun setPresent(ingredientIds: Collection<String>, present: Boolean) {
        saved.value =
            saved.value.mapValues { (id, item) -> if (id in ingredientIds) item.copy(present = present) else item }
    }

    override suspend fun useUp(dishId: String) {
        usedUp += dishId
    }
}
