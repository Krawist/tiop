package com.tiop.core.data.pantry

import com.tiop.core.data.database.LOCAL_USER_ID
import com.tiop.core.data.database.dao.PantryDao
import com.tiop.core.data.database.entity.PantryItemEntity
import com.tiop.core.engine.pantry.PantryItem
import javax.inject.Inject
import javax.inject.Singleton
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

/** Default implementation for [PantryRepository], on Room. */
@Singleton
internal class PantryRepositoryImpl @Inject constructor(private val dao: PantryDao) : PantryRepository {
    override val items: Flow<List<PantryItem>> = dao.observe(LOCAL_USER_ID).map { items ->
        items.map { PantryItem(ingredientId = it.ingredientId, label = it.label, present = it.present) }
    }

    override suspend fun save(items: Collection<PantryItem>) {
        dao.save(
            items.map {
                PantryItemEntity(
                    userId = LOCAL_USER_ID,
                    ingredientId = it.ingredientId,
                    label = it.label,
                    present = it.present,
                )
            },
        )
    }

    override suspend fun setPresent(ingredientIds: Collection<String>, present: Boolean) {
        dao.setPresent(userId = LOCAL_USER_ID, ingredientIds = ingredientIds.toList(), present = present)
    }

    override suspend fun useUp(dishId: String) {
        dao.useUp(userId = LOCAL_USER_ID, dishId = dishId)
    }
}
