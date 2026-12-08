package com.tiop.core.data.collection

import com.tiop.core.engine.model.RecipeCollection
import kotlinx.coroutines.flow.Flow

/** Keeps the collections of recipes the user named. */
interface CollectionRepository {
    /** The collections, by name, with their dishes, again after each change. */
    val collections: Flow<List<RecipeCollection>>

    /** Creates the collection [name], empty; returns its ID. */
    suspend fun create(name: String): String

    /** Renames the collection [id] [name]. */
    suspend fun rename(id: String, name: String)

    /** Deletes the collection [id]; its recipes stay in the catalogue. */
    suspend fun delete(id: String)

    /** Puts the dish [dishId] into the collections [collectionIds] and takes it out of the others. */
    suspend fun place(dishId: String, collectionIds: Set<String>)
}
