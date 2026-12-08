package com.tiop.core.data.collection

import com.tiop.core.data.database.LOCAL_USER_ID
import com.tiop.core.data.database.dao.CollectionDao
import com.tiop.core.data.database.entity.CollectionDishEntity
import com.tiop.core.data.database.entity.CollectionEntity
import com.tiop.core.engine.model.RecipeCollection
import java.util.UUID
import javax.inject.Inject
import javax.inject.Singleton
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.first

/** Default implementation for [CollectionRepository]. */
@Singleton
internal class CollectionRepositoryImpl @Inject constructor(private val dao: CollectionDao) : CollectionRepository {
    override val collections: Flow<List<RecipeCollection>> =
        combine(dao.observeCollections(LOCAL_USER_ID), dao.observeDishes()) { collections, dishes ->
            val byCollection = dishes.groupBy({ it.collectionId }, { it.dishId })
            collections.map {
                RecipeCollection(id = it.id, name = it.name, dishIds = byCollection[it.id].orEmpty().toSet())
            }
        }

    override suspend fun create(name: String): String {
        val id = UUID.randomUUID().toString()
        dao.saveCollection(CollectionEntity(id = id, userId = LOCAL_USER_ID, name = name.trim()))
        return id
    }

    override suspend fun rename(id: String, name: String) {
        dao.saveCollection(CollectionEntity(id = id, userId = LOCAL_USER_ID, name = name.trim()))
    }

    override suspend fun delete(id: String) {
        dao.deleteCollection(id)
    }

    override suspend fun place(dishId: String, collectionIds: Set<String>) {
        collections.first().forEach { collection ->
            when {
                collection.id in collectionIds && dishId !in collection.dishIds ->
                    dao.addDish(CollectionDishEntity(collectionId = collection.id, dishId = dishId))
                collection.id !in collectionIds && dishId in collection.dishIds ->
                    dao.removeDish(collectionId = collection.id, dishId = dishId)
                else -> Unit
            }
        }
    }
}
