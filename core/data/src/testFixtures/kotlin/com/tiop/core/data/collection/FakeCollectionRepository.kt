package com.tiop.core.data.collection

import com.tiop.core.engine.model.RecipeCollection
import kotlinx.coroutines.flow.MutableStateFlow

/** A [CollectionRepository] in memory, for the tests of other modules. */
class FakeCollectionRepository : CollectionRepository {
    override val collections = MutableStateFlow<List<RecipeCollection>>(emptyList())

    override suspend fun create(name: String): String {
        val id = "collection-${collections.value.size + 1}"
        collections.value += RecipeCollection(id = id, name = name, dishIds = emptySet())
        return id
    }

    override suspend fun rename(id: String, name: String) {
        collections.value = collections.value.map { if (it.id == id) it.copy(name = name) else it }
    }

    override suspend fun delete(id: String) {
        collections.value = collections.value.filterNot { it.id == id }
    }

    override suspend fun place(dishId: String, collectionIds: Set<String>) {
        collections.value = collections.value.map {
            it.copy(dishIds = if (it.id in collectionIds) it.dishIds + dishId else it.dishIds - dishId)
        }
    }
}
